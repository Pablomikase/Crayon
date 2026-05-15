// Remove the Gemini-generated checker background from the crayons PNG.
//
// The checker (alternating ~#D6D6D6 / ~#FEFEFE squares) is baked into the
// RGB channels, with alpha=255 everywhere. We cannot use a global
// luminance threshold because the crayons themselves contain white regions
// (paper wraps) that we must keep.
//
// Strategy: flood-fill alpha=0 from each canvas corner through all pixels
// that match "checker color" (grayscale, value > 180). The crayons' black
// outlines act as walls and prevent the fill from leaking inside.

import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve, basename, extname, join } from 'node:path';
import puppeteer from 'puppeteer';

const args = process.argv.slice(2);
const inputArg = args.find((a) => !a.startsWith('--'));
const outArg = args.find((a) => a.startsWith('--out='))?.split('=')[1];

if (!inputArg) {
  console.error('Usage: node process-crayons.mjs <input.png> [--out=output.png]');
  process.exit(1);
}

const inputPath = resolve(process.cwd(), inputArg);
const outputPath = outArg
  ? resolve(process.cwd(), outArg)
  : join(dirname(inputPath), basename(inputPath, extname(inputPath)) + '_clean.png');

const buf = readFileSync(inputPath);
const url = `data:image/png;base64,${buf.toString('base64')}`;

const browser = await puppeteer.launch();
const page = await browser.newPage();
await page.setContent('<canvas id="c"></canvas>');

const result = await page.evaluate(async (u) => {
  const img = new Image();
  await new Promise((r, e) => { img.onload = r; img.onerror = e; img.src = u; });
  const w = img.naturalWidth, h = img.naturalHeight;
  const c = document.getElementById('c');
  c.width = w; c.height = h;
  const ctx = c.getContext('2d');
  ctx.drawImage(img, 0, 0);
  const imgData = ctx.getImageData(0, 0, w, h);
  const d = imgData.data;

  // Predicate: pixel is part of the checker background
  // (grayscale with R≈G≈B, value 160-255 — covers Gemini variants whose
  // darker checker tile can sit anywhere from ~175 to ~215)
  const isCheckerColor = (i) => {
    const r = d[i], g = d[i + 1], b = d[i + 2];
    const min = Math.min(r, g, b);
    const max = Math.max(r, g, b);
    if (max - min > 12) return false;
    return min >= 160;
  };

  // Flood fill from 4 corners via 4-connected neighbors. Set alpha=0
  // for every reached pixel. Use a typed array as the visited mask.
  const visited = new Uint8Array(w * h);
  const stack = [0, w - 1, (h - 1) * w, h * w - 1];

  while (stack.length) {
    const p = stack.pop();
    if (visited[p]) continue;
    const i = p * 4;
    if (!isCheckerColor(i)) continue;
    visited[p] = 1;
    d[i + 3] = 0; // alpha 0

    const x = p % w, y = (p / w) | 0;
    if (x > 0)     stack.push(p - 1);
    if (x < w - 1) stack.push(p + 1);
    if (y > 0)     stack.push(p - w);
    if (y < h - 1) stack.push(p + w);
  }

  // Soft edge pass: any opaque pixel that has a transparent neighbor and is
  // borderline-grayscale gets partial alpha for cleaner anti-aliasing.
  for (let y = 1; y < h - 1; y++) {
    for (let x = 1; x < w - 1; x++) {
      const p = y * w + x;
      if (visited[p]) continue;
      const i = p * 4;
      // Only consider pixels that look "halo-ish" (light gray)
      const r = d[i], g = d[i + 1], b = d[i + 2];
      const min = Math.min(r, g, b), max = Math.max(r, g, b);
      if (max - min > 15) continue;
      if (min < 140) continue;
      const neighbors = [p - 1, p + 1, p - w, p + w];
      let transparentNeighbors = 0;
      for (const np of neighbors) if (visited[np]) transparentNeighbors++;
      if (transparentNeighbors > 0) {
        // Scale alpha by darkness (closer to threshold edge → keep more)
        const t = (min - 160) / 95;
        d[i + 3] = Math.max(0, Math.round((1 - Math.min(1, t)) * 255));
      }
    }
  }

  ctx.putImageData(imgData, 0, 0);
  return c.toDataURL('image/png');
}, url);

const b64 = result.split(',')[1];
writeFileSync(outputPath, Buffer.from(b64, 'base64'));
console.log(`Wrote ${outputPath} (${(Buffer.from(b64, 'base64').length / 1024).toFixed(1)} KB)`);

await browser.close();

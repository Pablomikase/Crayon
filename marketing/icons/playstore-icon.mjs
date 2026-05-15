// Composite the cleaned crayon_foreground.png on a solid background at
// 512×512 — opaque PNG suitable for Play Console upload.
//
// Centering uses the alpha-weighted center of mass of the figure (optical
// center) rather than the geometric bbox center, so the result looks
// visually balanced regardless of asymmetric crayon strokes or residual
// chromakey noise.
//
// Usage: node playstore-icon.mjs [input.png] [--bg=#RRGGBB] [--ratio=0.78]

import { readFileSync, writeFileSync } from 'node:fs';
import { resolve, join, dirname } from 'node:path';
import puppeteer from 'puppeteer';

const args = process.argv.slice(2);
const inputArg = args.find((a) => !a.startsWith('--')) || 'crayon_foreground.png';
const bgArg = args.find((a) => a.startsWith('--bg='))?.split('=')[1] || '#FFFFFF';
const ratioArg = args.find((a) => a.startsWith('--ratio='))?.split('=')[1];
const ratio = ratioArg ? parseFloat(ratioArg) : 0.78;
const nudgeX = parseFloat(args.find((a) => a.startsWith('--nudge-x='))?.split('=')[1] || '0');
const nudgeY = parseFloat(args.find((a) => a.startsWith('--nudge-y='))?.split('=')[1] || '0');

const inputPath = resolve(process.cwd(), inputArg);
const outPath = join(dirname(inputPath), 'crayon_playstore_512.png');
const buf = readFileSync(inputPath);
const url = `data:image/png;base64,${buf.toString('base64')}`;

const browser = await puppeteer.launch();
const page = await browser.newPage();
await page.setContent('<canvas id="c" width="512" height="512"></canvas>');

const result = await page.evaluate(async ({ u, bg, ratio, nudgeX, nudgeY }) => {
  const img = new Image();
  await new Promise((r, e) => { img.onload = r; img.onerror = e; img.src = u; });
  const c = document.getElementById('c');
  const ctx = c.getContext('2d');

  // Solid background
  ctx.fillStyle = bg;
  ctx.fillRect(0, 0, 512, 512);

  // Read source pixels
  const tmp = document.createElement('canvas');
  tmp.width = img.naturalWidth; tmp.height = img.naturalHeight;
  const tctx = tmp.getContext('2d');
  tctx.drawImage(img, 0, 0);
  const w = tmp.width, h = tmp.height;
  const d = tctx.getImageData(0, 0, w, h).data;

  // 1) bbox at high alpha threshold — ignore chromakey noise.
  const bboxThreshold = 192;
  let minX = w, minY = h, maxX = -1, maxY = -1;
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    if (d[(y * w + x) * 4 + 3] >= bboxThreshold) {
      if (x < minX) minX = x; if (x > maxX) maxX = x;
      if (y < minY) minY = y; if (y > maxY) maxY = y;
    }
  }

  // 2) center of mass over bbox region, weighted by alpha — gives the
  // figure's optical center, which is the right anchor for visual centering.
  let sumX = 0, sumY = 0, sumA = 0;
  for (let y = minY; y <= maxY; y++) for (let x = minX; x <= maxX; x++) {
    const a = d[(y * w + x) * 4 + 3];
    if (a > 0) { sumX += x * a; sumY += y * a; sumA += a; }
  }
  const cmX = sumX / sumA, cmY = sumY / sumA;

  // 3) scale so the bbox's longest axis = ratio * 512.
  const bw = maxX - minX + 1, bh = maxY - minY + 1;
  const longest = Math.max(bw, bh);
  const target = 512 * ratio;
  const scale = target / longest;
  const drawW = bw * scale, drawH = bh * scale;

  // 4) place the figure so its center of mass lands at canvas center (256,256).
  const cmInDrawX = (cmX - minX) * scale;
  const cmInDrawY = (cmY - minY) * scale;
  const dx = 256 - cmInDrawX + nudgeX;
  const dy = 256 - cmInDrawY + nudgeY;

  ctx.imageSmoothingEnabled = true;
  ctx.imageSmoothingQuality = 'high';
  ctx.drawImage(img, minX, minY, bw, bh, dx, dy, drawW, drawH);

  return c.toDataURL('image/png');
}, { u: url, bg: bgArg, ratio, nudgeX, nudgeY });

const b64 = result.split(',')[1];
writeFileSync(outPath, Buffer.from(b64, 'base64'));
console.log(`Wrote ${outPath} (${(Buffer.from(b64, 'base64').length / 1024).toFixed(1)} KB)`);
await browser.close();

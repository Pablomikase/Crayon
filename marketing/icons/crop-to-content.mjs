// Crop a transparent PNG to the bounding box of its non-transparent
// content, with optional padding. Preserves the figure's natural
// aspect ratio.

import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve, basename, extname, join } from 'node:path';
import puppeteer from 'puppeteer';

const args = process.argv.slice(2);
const inputArg = args.find((a) => !a.startsWith('--'));
const padArg = args.find((a) => a.startsWith('--pad='))?.split('=')[1];
const outArg = args.find((a) => a.startsWith('--out='))?.split('=')[1];

if (!inputArg) {
  console.error('Usage: node crop-to-content.mjs <input.png> [--pad=20] [--out=cropped.png]');
  process.exit(1);
}

const inputPath = resolve(process.cwd(), inputArg);
const pad = padArg ? parseInt(padArg, 10) : 20;
const outputPath = outArg
  ? resolve(process.cwd(), outArg)
  : join(dirname(inputPath), basename(inputPath, extname(inputPath)) + '_cropped.png');

const buf = readFileSync(inputPath);
const url = `data:image/png;base64,${buf.toString('base64')}`;

const browser = await puppeteer.launch();
const page = await browser.newPage();
await page.setContent('<canvas id="c"></canvas>');

const result = await page.evaluate(async ({ u, pad }) => {
  const img = new Image();
  await new Promise((r, e) => { img.onload = r; img.onerror = e; img.src = u; });
  const w = img.naturalWidth, h = img.naturalHeight;
  const src = document.getElementById('c');
  src.width = w; src.height = h;
  const sctx = src.getContext('2d');
  sctx.drawImage(img, 0, 0);
  const d = sctx.getImageData(0, 0, w, h).data;

  // bbox at modest alpha threshold (ignore very faint anti-alias halos)
  let minX = w, minY = h, maxX = -1, maxY = -1;
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    if (d[(y * w + x) * 4 + 3] >= 64) {
      if (x < minX) minX = x; if (x > maxX) maxX = x;
      if (y < minY) minY = y; if (y > maxY) maxY = y;
    }
  }
  // Apply padding clamped to image bounds
  const cx = Math.max(0, minX - pad);
  const cy = Math.max(0, minY - pad);
  const cw = Math.min(w, maxX + pad + 1) - cx;
  const ch = Math.min(h, maxY + pad + 1) - cy;

  const out = document.createElement('canvas');
  out.width = cw; out.height = ch;
  const octx = out.getContext('2d');
  octx.drawImage(img, cx, cy, cw, ch, 0, 0, cw, ch);
  return { dataUrl: out.toDataURL('image/png'), size: `${cw}×${ch}`, original: `${w}×${h}`, bbox: { x: minX, y: minY, w: maxX - minX + 1, h: maxY - minY + 1 } };
}, { u: url, pad });

const b64 = result.dataUrl.split(',')[1];
writeFileSync(outputPath, Buffer.from(b64, 'base64'));
console.log(`Original ${result.original} → cropped ${result.size} (bbox ${result.bbox.w}×${result.bbox.h}, pad ${pad}px)`);
console.log(`Wrote ${outputPath}`);

await browser.close();

// Normalize a transparent-background PNG so the figure occupies a consistent
// ratio of the output canvas, then resize to a target dimension.
//
// Steps:
//   1. Detect bounding box of non-transparent pixels.
//   2. Crop input to that bbox.
//   3. Place into a square canvas at the requested output size, scaled so
//      the bbox occupies `figureRatio` of the canvas (default 0.75) on the
//      longest axis. Centered.
//
// Usage:
//   node normalize-and-resize.mjs <input.png> --size=432 [--ratio=0.75] [--out=name.png]
//   node normalize-and-resize.mjs <input.png> --sizes=108,162,216,324,432 --prefix=foreground

import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve, basename, extname, join } from 'node:path';
import puppeteer from 'puppeteer';

const args = process.argv.slice(2);
const inputArg = args.find((a) => !a.startsWith('--'));
const sizeArg = args.find((a) => a.startsWith('--size='))?.split('=')[1];
const sizesArg = args.find((a) => a.startsWith('--sizes='))?.split('=')[1];
const ratioArg = args.find((a) => a.startsWith('--ratio='))?.split('=')[1];
const outArg = args.find((a) => a.startsWith('--out='))?.split('=')[1];
const prefixArg = args.find((a) => a.startsWith('--prefix='))?.split('=')[1];

if (!inputArg || (!sizeArg && !sizesArg)) {
  console.error('Usage: node normalize-and-resize.mjs <input.png> --size=N [--ratio=0.75] [--out=path]');
  console.error('  or:  node normalize-and-resize.mjs <input.png> --sizes=N1,N2,... --prefix=basename');
  process.exit(1);
}

const inputPath = resolve(process.cwd(), inputArg);
const ratio = ratioArg ? parseFloat(ratioArg) : 0.75;
const sizes = sizesArg ? sizesArg.split(',').map(Number) : [parseInt(sizeArg)];
const buf = readFileSync(inputPath);
const dataUrl = `data:image/png;base64,${buf.toString('base64')}`;

const browser = await puppeteer.launch();
const page = await browser.newPage();

// Compute bounding box once.
await page.setViewport({ width: 2048, height: 2048, deviceScaleFactor: 1 });
await page.setContent(`<canvas id="c"></canvas>`);
// bbox at high alpha threshold (ignore chromakey noise) AND alpha-weighted
// center of mass (optical center). Centering by the optical center makes
// asymmetric figures (like a C) look visually balanced.
const placement = await page.evaluate(async (url) => {
  const img = new Image();
  await new Promise((res, rej) => { img.onload = res; img.onerror = rej; img.src = url; });
  const w = img.naturalWidth, h = img.naturalHeight;
  const canvas = document.getElementById('c');
  canvas.width = w; canvas.height = h;
  const ctx = canvas.getContext('2d');
  ctx.drawImage(img, 0, 0);
  const d = ctx.getImageData(0, 0, w, h).data;

  let minX = w, minY = h, maxX = -1, maxY = -1;
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    if (d[(y * w + x) * 4 + 3] >= 192) {
      if (x < minX) minX = x; if (x > maxX) maxX = x;
      if (y < minY) minY = y; if (y > maxY) maxY = y;
    }
  }

  let sumX = 0, sumY = 0, sumA = 0;
  for (let y = minY; y <= maxY; y++) for (let x = minX; x <= maxX; x++) {
    const a = d[(y * w + x) * 4 + 3];
    if (a > 0) { sumX += x * a; sumY += y * a; sumA += a; }
  }

  return {
    bbox: { x: minX, y: minY, w: maxX - minX + 1, h: maxY - minY + 1, srcW: w, srcH: h },
    cm: { x: sumX / sumA, y: sumY / sumA },
  };
}, dataUrl);

const { bbox, cm } = placement;
console.log(`Source: ${bbox.srcW}x${bbox.srcH}, bbox: ${bbox.w}x${bbox.h} at (${bbox.x},${bbox.y}), cm: (${cm.x.toFixed(0)},${cm.y.toFixed(0)})`);

for (const size of sizes) {
  const longest = Math.max(bbox.w, bbox.h);
  const targetFigure = size * ratio;
  const scale = targetFigure / longest;
  const drawW = bbox.w * scale;
  const drawH = bbox.h * scale;
  // Place so the alpha-weighted center of mass lands on canvas center.
  const cmInDrawX = (cm.x - bbox.x) * scale;
  const cmInDrawY = (cm.y - bbox.y) * scale;
  const dx = size / 2 - cmInDrawX;
  const dy = size / 2 - cmInDrawY;

  await page.setViewport({ width: size, height: size, deviceScaleFactor: 1 });
  await page.setContent(`<canvas id="c" width="${size}" height="${size}" style="display:block"></canvas>`);
  const outDataUrl = await page.evaluate(async ({ url, bbox, dx, dy, drawW, drawH, size }) => {
    const img = new Image();
    await new Promise((res, rej) => { img.onload = res; img.onerror = rej; img.src = url; });
    const canvas = document.getElementById('c');
    const ctx = canvas.getContext('2d');
    ctx.clearRect(0, 0, size, size);
    ctx.imageSmoothingEnabled = true;
    ctx.imageSmoothingQuality = 'high';
    ctx.drawImage(img, bbox.x, bbox.y, bbox.w, bbox.h, dx, dy, drawW, drawH);
    return canvas.toDataURL('image/png');
  }, { url: dataUrl, bbox, dx, dy, drawW, drawH, size });

  const b64 = outDataUrl.split(',')[1];
  const outPath = outArg
    ? resolve(process.cwd(), outArg)
    : prefixArg
      ? join(dirname(inputPath), `${prefixArg}_${size}.png`)
      : join(dirname(inputPath), basename(inputPath, extname(inputPath)) + `_${size}.png`);
  writeFileSync(outPath, Buffer.from(b64, 'base64'));
  console.log(`  → ${outPath} (${size}×${size})`);
}

await browser.close();

// Generate legacy launcher bitmaps (API 24-25) composited on solid white,
// at five density sizes. Output written directly into the project's
// mipmap-* folders.

import { readFileSync, writeFileSync } from 'node:fs';
import { resolve, join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';
import puppeteer from 'puppeteer';

const __dirname = dirname(fileURLToPath(import.meta.url));
const inputPath = resolve(__dirname, 'crayon_foreground.png');
const buf = readFileSync(inputPath);
const url = `data:image/png;base64,${buf.toString('base64')}`;

const PROJECT_RES = resolve(__dirname, '../../app/src/main/res');
const targets = [
  { density: 'mdpi',    size:  48 },
  { density: 'hdpi',    size:  72 },
  { density: 'xhdpi',   size:  96 },
  { density: 'xxhdpi',  size: 144 },
  { density: 'xxxhdpi', size: 192 },
];

const browser = await puppeteer.launch();
const page = await browser.newPage();

for (const { density, size } of targets) {
  await page.setViewport({ width: size, height: size, deviceScaleFactor: 1 });
  await page.setContent(`<canvas id="c" width="${size}" height="${size}"></canvas>`);

  const dataUrl = await page.evaluate(async ({ u, size, ratio }) => {
    const img = new Image();
    await new Promise((r, e) => { img.onload = r; img.onerror = e; img.src = u; });
    const c = document.getElementById('c');
    const ctx = c.getContext('2d');

    // White background
    ctx.fillStyle = '#FFFFFF';
    ctx.fillRect(0, 0, size, size);

    // Read source to find bbox (high threshold) + center of mass
    const tmp = document.createElement('canvas');
    tmp.width = img.naturalWidth; tmp.height = img.naturalHeight;
    const tctx = tmp.getContext('2d');
    tctx.drawImage(img, 0, 0);
    const w = tmp.width, h = tmp.height;
    const d = tctx.getImageData(0, 0, w, h).data;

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
    const cmX = sumX / sumA, cmY = sumY / sumA;

    const bw = maxX - minX + 1, bh = maxY - minY + 1;
    const scale = (size * ratio) / Math.max(bw, bh);
    const drawW = bw * scale, drawH = bh * scale;
    const cmInDrawX = (cmX - minX) * scale;
    const cmInDrawY = (cmY - minY) * scale;
    const dx = size / 2 - cmInDrawX;
    const dy = size / 2 - cmInDrawY;

    ctx.imageSmoothingEnabled = true;
    ctx.imageSmoothingQuality = 'high';
    ctx.drawImage(img, minX, minY, bw, bh, dx, dy, drawW, drawH);
    return c.toDataURL('image/png');
  }, { u: url, size, ratio: 0.75 });

  const b64 = dataUrl.split(',')[1];
  const outBase = join(PROJECT_RES, `mipmap-${density}`);
  const png = Buffer.from(b64, 'base64');
  writeFileSync(join(outBase, 'ic_launcher.png'), png);
  writeFileSync(join(outBase, 'ic_launcher_round.png'), png);
  console.log(`mipmap-${density}/ic_launcher{,_round}.png  (${size}×${size}, ${(png.length / 1024).toFixed(1)} KB)`);
}

await browser.close();

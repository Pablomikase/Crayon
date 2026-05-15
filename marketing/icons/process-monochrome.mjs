// Convert Gemini's fake "transparent" PNG (checker pattern baked into RGB)
// into a true single-color silhouette with alpha derived from luminance.
//
// Strategy: for each pixel, take its darkness (1 - luminance) as the alpha
// of a solid #1A1A1A output. This preserves the crayon texture of the
// strokes (darker = more opaque) while turning the white/gray checker
// completely transparent.

import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve, basename, extname, join } from 'node:path';
import puppeteer from 'puppeteer';

const args = process.argv.slice(2);
const inputArg = args.find((a) => !a.startsWith('--'));
const outArg = args.find((a) => a.startsWith('--out='))?.split('=')[1];

if (!inputArg) {
  console.error('Usage: node process-monochrome.mjs <input.png> [--out=output.png]');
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
  const img1 = ctx.getImageData(0, 0, w, h);
  const d = img1.data;

  // Watermark wipe — bottom-right ~14% (same as foreground).
  const wmX = Math.floor(w * 0.86);
  const wmY = Math.floor(h * 0.86);

  // Gemini's checker uses two values: white-ish (~254) and gray-ish (~204).
  // Anything ≥ ~180 we treat as background (alpha 0). The crayon strokes are
  // typically < 80. Smooth ramp between for anti-aliased edges.
  const fullyOpaqueMax = 80;   // luminance ≤ this → alpha 255
  const fullyTransparentMin = 180; // luminance ≥ this → alpha 0

  for (let i = 0; i < d.length; i += 4) {
    const px = i / 4;
    const x = px % w, y = Math.floor(px / w);

    if (x >= wmX && y >= wmY) {
      d[i] = 0x1A; d[i + 1] = 0x1A; d[i + 2] = 0x1A; d[i + 3] = 0;
      continue;
    }

    const r = d[i], g = d[i + 1], b = d[i + 2];
    // Rec.709 luminance
    const lum = 0.2126 * r + 0.7152 * g + 0.0722 * b;

    let alpha;
    if (lum <= fullyOpaqueMax) alpha = 255;
    else if (lum >= fullyTransparentMin) alpha = 0;
    else {
      const t = (fullyTransparentMin - lum) / (fullyTransparentMin - fullyOpaqueMax);
      alpha = Math.round(t * 255);
    }
    // Force RGB to canonical ink #1A1A1A
    d[i] = 0x1A;
    d[i + 1] = 0x1A;
    d[i + 2] = 0x1A;
    d[i + 3] = alpha;
  }

  ctx.putImageData(img1, 0, 0);
  return c.toDataURL('image/png');
}, url);

const b64 = result.split(',')[1];
writeFileSync(outputPath, Buffer.from(b64, 'base64'));
console.log(`Wrote ${outputPath} (${(Buffer.from(b64, 'base64').length / 1024).toFixed(1)} KB)`);

await browser.close();

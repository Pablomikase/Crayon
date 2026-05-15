// Render an SVG file to PNG at multiple sizes for preview / Play Store.
// Uses the puppeteer instance from ../play-screenshots/node_modules.
//
// Usage: node render.mjs <svg-path> [--sizes=512,192,48]

import { readFileSync, writeFileSync, mkdirSync } from 'node:fs';
import { dirname, basename, extname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import puppeteer from 'puppeteer';

const args = process.argv.slice(2);
const svgArg = args.find((a) => !a.startsWith('--'));
const sizesArg = args.find((a) => a.startsWith('--sizes='));

if (!svgArg) {
  console.error('Usage: node render.mjs <svg-path> [--sizes=512,192,48]');
  process.exit(1);
}

const svgPath = resolve(process.cwd(), svgArg);
const sizes = sizesArg
  ? sizesArg.split('=')[1].split(',').map((n) => Number(n))
  : [512, 192, 48];

const svg = readFileSync(svgPath, 'utf8');
const outDir = dirname(svgPath);
const baseName = basename(svgPath, extname(svgPath));

const browser = await puppeteer.launch();
const page = await browser.newPage();

for (const size of sizes) {
  const html = `<!doctype html><html><head><style>
    html, body { margin: 0; padding: 0; width: ${size}px; height: ${size}px; }
    svg { width: ${size}px; height: ${size}px; display: block; }
  </style></head><body>${svg}</body></html>`;

  await page.setViewport({ width: size, height: size, deviceScaleFactor: 1 });
  await page.setContent(html);
  const buffer = await page.screenshot({ omitBackground: false, type: 'png' });
  const outPath = join(outDir, `${baseName}@${size}.png`);
  writeFileSync(outPath, buffer);
  console.log(`Wrote ${outPath}`);
}

await browser.close();

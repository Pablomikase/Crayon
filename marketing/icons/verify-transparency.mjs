// Composite a transparent PNG over two backgrounds (cream + checker) and over
// a single foreground PNG at multiple sizes, to visually confirm that the
// chromakey/transparency processing worked and that the asset scales cleanly.

import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve, basename, extname, join } from 'node:path';
import puppeteer from 'puppeteer';

const args = process.argv.slice(2);
const inputArg = args.find((a) => !a.startsWith('--'));
if (!inputArg) {
  console.error('Usage: node verify-transparency.mjs <input.png>');
  process.exit(1);
}

const inputPath = resolve(process.cwd(), inputArg);
const buf = readFileSync(inputPath);
const dataUrl = `data:image/png;base64,${buf.toString('base64')}`;

const outPath = join(
  dirname(inputPath),
  basename(inputPath, extname(inputPath)) + '_verify.png'
);

const browser = await puppeteer.launch();
const page = await browser.newPage();

const W = 1200, H = 600;
await page.setViewport({ width: W, height: H, deviceScaleFactor: 1 });
await page.setContent(`<!doctype html><html><body style="margin:0">
  <div style="display:flex;width:${W}px;height:${H}px;">
    <div style="flex:1;background:#FFF6E5;display:flex;align-items:center;justify-content:center;">
      <img src="${dataUrl}" style="width:480px;height:480px;display:block;"/>
    </div>
    <div style="flex:1;background-image:
        linear-gradient(45deg,#ccc 25%,transparent 25%),
        linear-gradient(-45deg,#ccc 25%,transparent 25%),
        linear-gradient(45deg,transparent 75%,#ccc 75%),
        linear-gradient(-45deg,transparent 75%,#ccc 75%);
        background-size:32px 32px;
        background-position:0 0,0 16px,16px -16px,-16px 0;
        background-color:#fff;
        display:flex;align-items:center;justify-content:center;">
      <img src="${dataUrl}" style="width:480px;height:480px;display:block;"/>
    </div>
  </div>
</body></html>`);

const png = await page.screenshot({ type: 'png' });
writeFileSync(outPath, png);
console.log(`Wrote ${outPath}`);
await browser.close();

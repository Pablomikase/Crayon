// Cleans the Gemini-generated foreground PNG:
//   1. Replaces cream-colored background (#FFF6E5 ±tolerance) with transparent alpha.
//   2. Removes the Gemini "✦" watermark from the bottom-right corner.
//   3. Writes a transparent-background PNG ready for Android adaptive icon use.
//
// Uses headless Chrome (puppeteer) for canvas pixel manipulation since we
// already depend on it for screenshot rendering.

import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve, basename, extname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import puppeteer from 'puppeteer';

const __dirname = dirname(fileURLToPath(import.meta.url));
const args = process.argv.slice(2);
const inputArg = args.find((a) => !a.startsWith('--'));
const outputArg = args.find((a) => a.startsWith('--out='))?.split('=')[1];

if (!inputArg) {
  console.error('Usage: node process-foreground.mjs <input.png> [--out=output.png]');
  process.exit(1);
}

const inputPath = resolve(process.cwd(), inputArg);
const outputPath = outputArg
  ? resolve(process.cwd(), outputArg)
  : join(dirname(inputPath), basename(inputPath, extname(inputPath)) + '_clean.png');

const inputBuf = readFileSync(inputPath);
const inputDataUrl = `data:image/png;base64,${inputBuf.toString('base64')}`;

const browser = await puppeteer.launch();
const page = await browser.newPage();

const html = `<!doctype html><html><body><canvas id="c"></canvas><script>
  window.__processImage = async (dataUrl) => {
    const img = new Image();
    await new Promise((res, rej) => { img.onload = res; img.onerror = rej; img.src = dataUrl; });
    const w = img.naturalWidth, h = img.naturalHeight;
    const canvas = document.getElementById('c');
    canvas.width = w;
    canvas.height = h;
    const ctx = canvas.getContext('2d');
    ctx.drawImage(img, 0, 0);

    const imgData = ctx.getImageData(0, 0, w, h);
    const data = imgData.data;

    // Cream target: #FFF6E5 (255, 246, 229) + tolerance for Gemini's
    // baked-in paper texture (slight variations of cream/tan).
    const target = [255, 246, 229];
    const innerTol = 30;   // distance below which fully transparent
    const outerTol = 65;   // distance above which fully opaque

    // Watermark mask: kill bottom-right corner where Gemini stamps the ✦.
    // Mask a generous 14% of canvas in the BR corner.
    const wmX = Math.floor(w * 0.86);
    const wmY = Math.floor(h * 0.86);

    for (let i = 0; i < data.length; i += 4) {
      const px = (i / 4);
      const x = px % w, y = Math.floor(px / w);
      const r = data[i], g = data[i + 1], b = data[i + 2];

      // Wipe watermark region to fully transparent.
      if (x >= wmX && y >= wmY) {
        data[i + 3] = 0;
        continue;
      }

      // Euclidean distance from cream target.
      const dr = r - target[0], dg = g - target[1], db = b - target[2];
      const dist = Math.sqrt(dr * dr + dg * dg + db * db);

      if (dist <= innerTol) {
        data[i + 3] = 0;
      } else if (dist >= outerTol) {
        // leave alpha untouched (typically 255)
      } else {
        const t = (dist - innerTol) / (outerTol - innerTol);
        data[i + 3] = Math.round(t * 255);
      }
    }

    ctx.putImageData(imgData, 0, 0);
    return canvas.toDataURL('image/png');
  };
</script></body></html>`;

await page.setContent(html);
const resultDataUrl = await page.evaluate(async (url) => window.__processImage(url), inputDataUrl);
const b64 = resultDataUrl.split(',')[1];
writeFileSync(outputPath, Buffer.from(b64, 'base64'));
console.log(`Wrote ${outputPath} (${(Buffer.from(b64, 'base64').length / 1024).toFixed(1)} KB)`);

await browser.close();

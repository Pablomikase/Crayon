// Sample RGB on a 5×5 grid to characterize background color spread.
import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import puppeteer from 'puppeteer';

const file = process.argv[2];
const buf = readFileSync(resolve(process.cwd(), file));
const url = `data:image/png;base64,${buf.toString('base64')}`;
const browser = await puppeteer.launch();
const page = await browser.newPage();
await page.setContent('<canvas id="c"></canvas>');
const stats = await page.evaluate(async (u) => {
  const img = new Image();
  await new Promise((r, e) => { img.onload = r; img.onerror = e; img.src = u; });
  const c = document.getElementById('c');
  c.width = img.naturalWidth; c.height = img.naturalHeight;
  const ctx = c.getContext('2d');
  ctx.drawImage(img, 0, 0);
  const w = c.width, h = c.height;
  const d = ctx.getImageData(0, 0, w, h).data;
  const samples = [];
  // Sample a 5×5 grid in regions likely to be background (top half, sides)
  for (let yPct = 0.02; yPct <= 0.18; yPct += 0.04) {
    for (let xPct = 0.02; xPct <= 0.98; xPct += 0.06) {
      const x = Math.floor(xPct * w), y = Math.floor(yPct * h);
      const i = (y * w + x) * 4;
      samples.push({
        x, y,
        r: d[i], g: d[i + 1], b: d[i + 2], a: d[i + 3],
        spread: Math.max(d[i], d[i + 1], d[i + 2]) - Math.min(d[i], d[i + 1], d[i + 2])
      });
    }
  }
  // Aggregate spread stats
  const spreads = samples.map(s => s.spread).sort((a, b) => a - b);
  const mins = samples.map(s => Math.min(s.r, s.g, s.b)).sort((a, b) => a - b);
  return {
    dims: `${w}×${h}`,
    sampleCount: samples.length,
    spreadMedian: spreads[Math.floor(spreads.length / 2)],
    spreadMax: spreads[spreads.length - 1],
    spreadP90: spreads[Math.floor(spreads.length * 0.9)],
    minBrightMedian: mins[Math.floor(mins.length / 2)],
    minBrightMin: mins[0],
    examples: samples.slice(0, 8),
  };
}, url);
console.log(JSON.stringify(stats, null, 2));
await browser.close();

import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import puppeteer from 'puppeteer';

const file = process.argv[2];
const buf = readFileSync(resolve(process.cwd(), file));
const url = `data:image/png;base64,${buf.toString('base64')}`;
const browser = await puppeteer.launch();
const page = await browser.newPage();
await page.setContent('<canvas id="c"></canvas>');
const s = await page.evaluate(async (u) => {
  const img = new Image();
  await new Promise((r, e) => { img.onload = r; img.onerror = e; img.src = u; });
  const c = document.getElementById('c');
  c.width = img.naturalWidth; c.height = img.naturalHeight;
  const ctx = c.getContext('2d');
  ctx.drawImage(img, 0, 0);
  const w = c.width, h = c.height;
  const d = ctx.getImageData(0, 0, w, h).data;
  const at = (x, y) => {
    const i = (y * w + x) * 4;
    return { r: d[i], g: d[i + 1], b: d[i + 2], a: d[i + 3] };
  };
  return {
    tl: at(10, 10),
    tr: at(w - 11, 10),
    bl: at(10, h - 11),
    br: at(w - 11, h - 11),
    center: at(Math.floor(w / 2), Math.floor(h / 2)),
    midLeft: at(Math.floor(w * 0.05), Math.floor(h / 2)),
  };
}, url);
console.log(file, JSON.stringify(s, null, 2));
await browser.close();

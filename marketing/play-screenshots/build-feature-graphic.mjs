#!/usr/bin/env node
// Renderiza el Feature Graphic 1024×500 px (Play Store) por locale.
// Output: output/feature-graphic/{locale}/{theme}/1.png
import puppeteer from 'puppeteer';
import { readFile, writeFile, mkdir } from 'node:fs/promises';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';
import { parseArgs } from 'node:util';

const ROOT = dirname(fileURLToPath(import.meta.url));

const { values } = parseArgs({
  options: {
    theme: { type: 'string', default: 'default' },
    locale: { type: 'string', default: 'es-419' },
    debug: { type: 'boolean', default: false },
  },
});

const LANG_BY_LOCALE = { 'es-419': 'es', 'en-US': 'en' };
const WIDTH = 1024;
const HEIGHT = 500;

const kebab = (s) => s.replace(/[A-Z]/g, (c) => '-' + c.toLowerCase());
const escapeHtml = (s) => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

async function loadJson(path) {
  return JSON.parse(await readFile(path, 'utf8'));
}

async function loadTheme(name, seen = new Set()) {
  if (seen.has(name)) throw new Error(`Theme cycle detected: ${name}`);
  seen.add(name);
  const theme = await loadJson(join(ROOT, 'config/themes', `${name}.json`));
  if (!theme.extends) return theme;
  const parent = await loadTheme(theme.extends, seen);
  return {
    ...parent,
    ...theme,
    tokens: { ...parent.tokens, ...theme.tokens },
    decorations: { ...(parent.decorations || {}), ...(theme.decorations || {}) },
    decorationsLandscape: { ...(parent.decorationsLandscape || {}), ...(theme.decorationsLandscape || {}) },
    decorationsFeatureGraphic: { ...(parent.decorationsFeatureGraphic || {}), ...(theme.decorationsFeatureGraphic || {}) },
  };
}

async function main() {
  console.log(`\n→ feature-graphic  theme=${values.theme}  locale=${values.locale}\n`);

  const [theme, taglinesCfg, htmlTpl, cssTpl, crayonsPng, wordmarkPng] = await Promise.all([
    loadTheme(values.theme),
    loadJson(join(ROOT, 'config/feature-graphic.json')),
    readFile(join(ROOT, 'templates/feature-graphic.html'), 'utf8'),
    readFile(join(ROOT, 'templates/styles-feature-graphic.css'), 'utf8'),
    readFile(join(ROOT, 'templates/crayons_trio.png')),
    readFile(join(ROOT, 'templates/crayon_wordmark.png')),
  ]);
  const crayonsDataUrl = `data:image/png;base64,${crayonsPng.toString('base64')}`;
  const wordmarkDataUrl = `data:image/png;base64,${wordmarkPng.toString('base64')}`;

  const localeCfg = taglinesCfg[values.locale];
  if (!localeCfg) {
    throw new Error(`Locale "${values.locale}" no existe en feature-graphic.json. Disponibles: ${Object.keys(taglinesCfg).join(', ')}`);
  }

  // Decoraciones: usa override featureGraphic si existe; cae al "landscape"; o "phone" como último recurso.
  const decos = theme.decorationsFeatureGraphic && Object.keys(theme.decorationsFeatureGraphic).length > 0
    ? theme.decorationsFeatureGraphic
    : (theme.decorationsLandscape || theme.decorations || {});

  const cssVars = Object.entries(theme.tokens)
    .map(([k, v]) => `  --${kebab(k)}: ${v};`)
    .join('\n');

  const html = htmlTpl
    .replace('{{LANG}}', LANG_BY_LOCALE[values.locale] || 'es')
    .replace('/* THEME_VARS */', cssVars)
    .replace('/* INLINE_CSS */', cssTpl)
    .replace('{{TAGLINE}}', escapeHtml(localeCfg.tagline))
    .replace('{{DECORATION_TOP}}', decos.top || '')
    .replace('{{DECORATION_BOTTOM}}', decos.bottom || '')
    .replace('{{CRAYONS_IMG}}', crayonsDataUrl)
    .replace('{{WORDMARK_IMG}}', wordmarkDataUrl);

  const outDir = join(ROOT, 'output', 'feature-graphic', values.locale, theme.name);
  await mkdir(outDir, { recursive: true });
  const outPath = join(outDir, '1.png');

  if (values.debug) {
    await writeFile(outPath.replace(/\.png$/, '.html'), html, 'utf8');
  }

  const browser = await puppeteer.launch({ headless: true, args: ['--font-render-hinting=none'] });
  try {
    const page = await browser.newPage();
    await page.setViewport({ width: WIDTH, height: HEIGHT, deviceScaleFactor: 1 });
    await page.setContent(html, { waitUntil: 'networkidle0' });
    await page.evaluateHandle('document.fonts.ready');
    await page.screenshot({ path: outPath, type: 'png', captureBeyondViewport: false, clip: { x: 0, y: 0, width: WIDTH, height: HEIGHT } });
    await page.close();
  } finally {
    await browser.close();
  }

  console.log(`  ✓ feature-graphic/${values.locale}/${theme.name}/1.png\n`);
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});

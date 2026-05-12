#!/usr/bin/env node
// Renderiza screenshots de Play Store: HTML/CSS + Puppeteer → PNG
// format=phone  → 1080×1920  portrait, deploys to phone-screenshots
// format=tablet → 2880×1800  landscape, deploys to tablet + large-tablet
import puppeteer from 'puppeteer';
import { readFile, writeFile, mkdir, access } from 'node:fs/promises';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';
import { parseArgs } from 'node:util';

const ROOT = dirname(fileURLToPath(import.meta.url));

const { values } = parseArgs({
  options: {
    theme: { type: 'string', default: 'default' },
    locale: { type: 'string', default: 'es-419' },
    format: { type: 'string', default: 'phone' },
    only: { type: 'string' },
    debug: { type: 'boolean', default: false },
  },
});

const LANG_BY_LOCALE = { 'es-419': 'es', 'en-US': 'en' };

const FORMATS = {
  phone: {
    template: 'templates/screenshot.html',
    styles: 'templates/styles.css',
    screensFile: 'config/screens.json',
    width: 1080,
    height: 1920,
    decorationsKey: 'decorations',
  },
  tablet: {
    template: 'templates/screenshot-tablet.html',
    styles: 'templates/styles-tablet.css',
    screensFile: 'config/screens-tablet.json',
    width: 2880,
    height: 1800,
    decorationsKey: 'decorationsLandscape',
  },
};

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
  };
}

const kebab = (s) => s.replace(/[A-Z]/g, (c) => '-' + c.toLowerCase());
const escapeHtml = (s) => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

async function fileExists(path) {
  try { await access(path); return true; } catch { return false; }
}

async function imageToDataUri(path) {
  const buf = await readFile(path);
  const ext = path.toLowerCase().split('.').pop();
  const mime = ext === 'jpg' || ext === 'jpeg' ? 'image/jpeg' : 'image/png';
  return `data:${mime};base64,${buf.toString('base64')}`;
}

function resolveCaptions(captionsCfg, locale, format) {
  const base = captionsCfg[locale];
  if (!base) {
    throw new Error(`Locale "${locale}" no existe en captions.json. Disponibles: ${Object.keys(captionsCfg).filter((k) => k !== 'tablet').join(', ')}`);
  }
  if (format === 'tablet' && captionsCfg.tablet?.[locale]) {
    return { ...base, ...captionsCfg.tablet[locale] };
  }
  return base;
}

async function renderOne({ browser, screen, caption, theme, locale, fmt }) {
  const sourcePath = join(ROOT, 'sources', screen.source);
  if (!(await fileExists(sourcePath))) {
    console.warn(`  ⚠ Falta source: sources/${screen.source} — saltando #${screen.id}`);
    return false;
  }

  const [htmlTpl, cssTpl] = await Promise.all([
    readFile(join(ROOT, fmt.template), 'utf8'),
    readFile(join(ROOT, fmt.styles), 'utf8'),
  ]);

  const cssVars = Object.entries(theme.tokens)
    .map(([k, v]) => `  --${kebab(k)}: ${v};`)
    .join('\n');

  const sourceUri = await imageToDataUri(sourcePath);
  const decos = theme[fmt.decorationsKey] || {};

  const html = htmlTpl
    .replace('{{LANG}}', LANG_BY_LOCALE[locale] || 'es')
    .replace('/* THEME_VARS */', cssVars)
    .replace('/* INLINE_CSS */', cssTpl)
    .replace('{{CAPTION}}', escapeHtml(caption))
    .replace('{{SCREEN_SRC}}', sourceUri)
    .replace('{{DECORATION_TOP}}', decos.top || '')
    .replace('{{DECORATION_BOTTOM}}', decos.bottom || '');

  const outDir = join(ROOT, 'output', values.format, locale, theme.name);
  await mkdir(outDir, { recursive: true });
  const outPath = join(outDir, `${screen.id}.png`);

  if (values.debug) {
    await writeFile(outPath.replace(/\.png$/, '.html'), html, 'utf8');
  }

  const page = await browser.newPage();
  await page.setViewport({ width: fmt.width, height: fmt.height, deviceScaleFactor: 1 });
  await page.setContent(html, { waitUntil: 'networkidle0' });
  await page.evaluateHandle('document.fonts.ready');
  await page.screenshot({ path: outPath, type: 'png', captureBeyondViewport: false, clip: { x: 0, y: 0, width: fmt.width, height: fmt.height } });
  await page.close();

  console.log(`  ✓ ${values.format}/${locale}/${theme.name}/${screen.id}.png`);
  return true;
}

async function main() {
  const fmt = FORMATS[values.format];
  if (!fmt) {
    throw new Error(`Format "${values.format}" desconocido. Opciones: ${Object.keys(FORMATS).join(', ')}`);
  }

  console.log(`\n→ format=${values.format}  theme=${values.theme}  locale=${values.locale}\n`);

  const [theme, screensCfg, captionsCfg] = await Promise.all([
    loadTheme(values.theme),
    loadJson(join(ROOT, fmt.screensFile)),
    loadJson(join(ROOT, 'config/captions.json')),
  ]);

  const captions = resolveCaptions(captionsCfg, values.locale, values.format);

  const onlyIds = values.only ? new Set(values.only.split(',').map((s) => Number(s.trim()))) : null;
  const targets = screensCfg.screens.filter((s) => !onlyIds || onlyIds.has(s.id));

  if (targets.length === 0) {
    console.log('No hay screens que renderizar.');
    return;
  }

  const browser = await puppeteer.launch({ headless: true, args: ['--font-render-hinting=none'] });
  try {
    let rendered = 0;
    for (const screen of targets) {
      const caption = captions[String(screen.id)];
      if (!caption) {
        console.warn(`  ⚠ Falta caption para #${screen.id} en ${values.locale} — saltando`);
        continue;
      }
      const ok = await renderOne({ browser, screen, caption, theme, locale: values.locale, fmt });
      if (ok) rendered++;
    }
    console.log(`\n${rendered}/${targets.length} screenshots generados → output/${values.format}/${values.locale}/${theme.name}/\n`);
  } finally {
    await browser.close();
  }
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});

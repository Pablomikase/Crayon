#!/usr/bin/env node
// Copia los PNGs generados a app/src/main/play/listings/{locale}/graphics/
// format=phone  → phone-screenshots/
// format=tablet → tablet-screenshots/ + large-tablet-screenshots/  (mismo set en ambas)
import { copyFile, mkdir, readdir, access } from 'node:fs/promises';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';
import { parseArgs } from 'node:util';

const ROOT = dirname(fileURLToPath(import.meta.url));
const REPO = join(ROOT, '..', '..');

const { values } = parseArgs({
  options: {
    theme: { type: 'string', default: 'default' },
    locale: { type: 'string' },
    format: { type: 'string', default: 'phone' },
  },
});

const LOCALES = values.locale ? [values.locale] : ['es-419', 'en-US'];

const TARGETS_BY_FORMAT = {
  phone: ['phone-screenshots'],
  tablet: ['tablet-screenshots', 'large-tablet-screenshots'],
};

async function fileExists(path) {
  try { await access(path); return true; } catch { return false; }
}

async function deployLocale(locale) {
  const src = join(ROOT, 'output', values.format, locale, values.theme);
  const targets = TARGETS_BY_FORMAT[values.format];
  if (!targets) {
    throw new Error(`Format "${values.format}" desconocido. Opciones: ${Object.keys(TARGETS_BY_FORMAT).join(', ')}`);
  }

  if (!(await fileExists(src))) {
    const hint = values.format === 'tablet'
      ? `npm run build:tablet:${locale === 'es-419' ? 'es' : 'en'}`
      : `npm run build:${locale === 'es-419' ? 'es' : 'en'}`;
    console.warn(`⚠ ${locale}: no hay output (corre '${hint}' antes)`);
    return 0;
  }

  const files = (await readdir(src)).filter((f) => f.endsWith('.png')).sort();

  let copied = 0;
  for (const target of targets) {
    const dst = join(REPO, 'app/src/main/play/listings', locale, 'graphics', target);
    await mkdir(dst, { recursive: true });
    for (const f of files) {
      await copyFile(join(src, f), join(dst, f));
      console.log(`  ✓ ${locale}/${target}/${f}`);
      copied++;
    }
  }
  return copied;
}

async function main() {
  console.log(`\n→ Deploy format=${values.format}  theme=${values.theme}  locales=${LOCALES.join(', ')}\n`);
  let total = 0;
  for (const locale of LOCALES) {
    total += await deployLocale(locale);
  }
  console.log(`\n${total} archivos copiados a app/src/main/play/listings/\n`);
  console.log('Siguiente paso: revisar git diff y publicar con /release o ./gradlew :app:publishReleaseListing');
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});

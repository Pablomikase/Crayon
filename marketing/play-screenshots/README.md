# Crayon — Generador de Screenshots para Play Store

Sistema reproducible para generar los 6 phone-screenshots del listing de Google Play
combinando capturas reales del emulador con un layout HTML/CSS temable.

> **Por qué existe**: la copy del listing va en un tono filosófico y cálido
> (process-over-result, sin streaks, lenguaje al padre). Los screenshots crudos no
> transmiten eso solos — necesitan un wrapper de marketing con caption grande,
> fondo cálido y decoraciones sutiles. Este proyecto produce ese wrapper de forma
> versionable y soporta variantes temáticas (Navidad, Reyes, Primavera…).

---

## Estructura

```
marketing/play-screenshots/
├── build.mjs                  # render HTML → PNG con Puppeteer
├── deploy.mjs                 # copia output → app/src/main/play/listings/
├── package.json
├── config/
│   ├── screens.json           # mapeo slot → archivo fuente
│   ├── captions.json          # captions por locale (es-419, en-US)
│   └── themes/
│       ├── default.json       # base — beige cálido + verde oliva
│       ├── christmas.json     # nieve + abetos + rojo navideño
│       ├── three-kings.json   # estrella + coronas en morado/oro
│       └── spring.json        # flores + verde claro + rosa pastel
├── templates/
│   ├── screenshot.html        # layout 1080×1920
│   └── styles.css             # CSS con variables del tema
├── sources/                   # capturas crudas del emulador (input)
│   └── 1.png … 6.png          # tu drop de screenshots reales
└── output/                    # PNGs generados (gitignored)
    └── {locale}/{theme}/N.png
```

---

## Uso rápido

### 1. Instalar dependencias (una sola vez)

```bash
cd marketing/play-screenshots
npm install
```

Puppeteer descargará Chromium (~170 MB) la primera vez.

### 2. Dejar las capturas crudas

Copiar las capturas del emulador a `sources/` con nombres `1.png` … `6.png`.
El orden corresponde al definido en `docs/PLAY_LISTING_PROGRESS.md`:

| Slot | Pantalla |
|------|----------|
| 1 | Biblioteca de animales (variedad) |
| 2 | Pintura a medio terminar (acción) |
| 3 | Paleta de colores |
| 4 | Galería personal |
| 5 | Slider de grosor |
| 6 | Outline limpio |

> Si quieres usar otros nombres de archivo, edita `config/screens.json`.

### 3. Generar

```bash
npm run build:all                       # ES + EN, tema default
npm run build -- --theme=christmas      # solo navidad
npm run build -- --locale=es-419 --only=1,2   # solo screenshots 1 y 2
```

Salida: `output/{locale}/{theme}/{1..6}.png`

### 4. Desplegar al listing de GPP

```bash
npm run deploy                              # default a ambos locales
npm run deploy -- --theme=christmas         # tema navideño
npm run deploy -- --theme=spring --locale=en-US
```

Esto copia los PNGs a `app/src/main/play/listings/{locale}/graphics/phone-screenshots/`.
Después: revisar `git diff`, commit, y publicar con `/release` o `./gradlew :app:publishReleaseListing`.

---

## Añadir un tema nuevo

1. Crear `config/themes/<nombre>.json` extendiendo `default`:

   ```json
   {
     "name": "halloween",
     "extends": "default",
     "tokens": {
       "background": "#1A0F2E",
       "captionBg": "#FF7518",
       "captionColor": "#FFFFFF"
     },
     "decorations": {
       "top": "<svg ...>...</svg>",
       "bottom": "<svg ...>...</svg>"
     }
   }
   ```

2. Tokens disponibles (con sus defaults):

   | Token | Default | Uso |
   |-------|---------|-----|
   | `background` | `#F5EFE4` | fondo principal |
   | `backgroundAccent` | `#EBE2D1` | gradientes radiales |
   | `captionBg` | `#7A8B5C` | fondo del bocadillo de caption |
   | `captionColor` | `#FFFFFF` | texto del caption |
   | `captionFontSize` | `62px` | ajustar si traduces y se sale |
   | `captionTilt` | `-1.2deg` | rotación del bocadillo |
   | `phoneRadius` | `44px` | radio de las esquinas del screenshot |
   | `phoneShadow` | sombra cálida | sombra del phone-frame |

3. `decorations.top` y `decorations.bottom` son **SVG inline** (string) que se inyectan
   en zonas de 1080×280 (top) y 1080×220 (bottom). Diseña ahí las flores/copos/coronas.

4. Probar:

   ```bash
   npm run build -- --theme=halloween --only=1
   ```

5. Si convence, deploy con `--theme=halloween`.

---

## Editar captions

`config/captions.json` tiene las dos locales actuales. Cambiar el texto y volver a buildear.
Si añades una locale nueva, mete el bloque y recuerda crear también
`app/src/main/play/listings/<locale>/` antes del deploy.

---

## Cambiar las capturas fuente

Si las pantallas reales evolucionaron (por ejemplo, ahora hay Hero Play Mode picker, Lienzo
Libre, Modo Espejo) y quieres una composición distinta:

1. Refilmar capturas del emulador.
2. Reemplazar archivos en `sources/` (mismo nombre).
3. Actualizar `config/captions.json` para que el texto coincida con lo que se ve.
4. Re-buildear.

---

## Debug

`--debug` guarda también el HTML intermedio junto a cada PNG para inspeccionar el render
en el navegador:

```bash
npm run build -- --debug --only=1
open output/es-419/default/1.html
```

---

## Decisiones de diseño (por qué este layout)

- **1080×1920**: máximo común divisor que cumple los requisitos de Play sin perder
  resolución. Si más adelante quieres 1080×2400 (taller), basta cambiar el viewport y
  el grid en `styles.css`.
- **Caption arriba con tilt**: el bocadillo ligeramente rotado evita la estética
  "tech-flat" genérica y conecta con la audiencia infantil. El borde dasheado interno
  es un guiño a recortes de papel.
- **Phone-frame minimalista**: solo bordes redondeados + sombra blanda. Sin marco de
  iPhone — Crayon es Android-first y un mockup de iPhone confundiría.
- **Decoraciones SVG inline**: sin assets externos, sin red en el render → builds
  reproducibles y rápidos. Cada tema lleva su SVG dentro del JSON.
- **Output por tema**: `output/{locale}/{theme}/` permite tener varias variantes
  generadas a la vez (p. ej. mantener `default` mientras pruebas `christmas` antes
  del 1 de diciembre).

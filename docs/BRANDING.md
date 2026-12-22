# Branding de Crayon

> Documento canónico de marca. Consolida la filosofía del producto, la
> identidad visual y la voz/tono. Toda decisión de marketing, UI, copy o
> assets se valida contra este documento.
>
> **Última actualización**: 2026-05-14

---

## 1. Quiénes somos

**Crayon** es un **refugio creativo** para niños no-lectores (3–7 años).
Una app de dibujo y pintura sin anuncios, sin compras, sin streaks, sin
comparación social. El niño dibuja a su ritmo, sobre plantillas SVG o
lienzo libre, y sus creaciones viven privadas en su dispositivo.

**Audiencia primaria**: niños pre-lectores → la app debe funcionar sin
texto.

**Audiencia secundaria**: padres → reciben copy cálido, sin culpabilizar,
con control real (sin teatro).

---

## 2. Promesa de marca

Una sola frase para alinear cualquier decisión:

> **"Un espacio de calma donde el niño crea a su ritmo, sin nadie
> mirándolo competir."**

Si una feature, copy o asset no encaja en esta frase, no entra.

---

## 3. Filosofía (los 7 principios)

Heredados directamente de [docs/ROADMAP.md](ROADMAP.md#filosofía-como-brújula).
Se repiten aquí porque son **el filtro de marca**, no solo de producto.

1. **Audiencia no-lectora** — la comunicación es visual, animada, sonora.
   El texto es para padres.
2. **Sin ranking ni comparación social** — ningún niño debe sentir que
   "va perdiendo".
3. **Sin gamification tóxico** — nada de streaks que castigan, FOMO o
   notificaciones culpabilizadoras.
4. **Process over result** — celebramos el cómo dibuja, no qué tan "bien"
   queda.
5. **Refuerzo positivo emergente** — la recompensa aparece como un detalle
   vivo (mariposa Lottie), no como un trofeo acumulable.
6. **Mental health first** — la app promueve flujo, no ansiedad.
7. **Parental control real** — los límites de tiempo y la privacidad del
   niño son sagrados.

---

## 4. Voz y tono

### Para el niño

- **Visual primero**: dibujo, icono, animación. El texto es el último
  recurso.
- **Una sola señal por concepto**: cada cosa se comunica una vez, con la señal
  más fuerte (un dibujo del catálogo, un nombre corto o un icono de acción).
  Nunca se apila un emoji o adorno sobre una etiqueta que ya nombra el
  concepto.
- **Sin emoji como interfaz**: ni en títulos, botones, estados vacíos o de
  error, ni en notificaciones. Se ven distinto según el fabricante y no son
  nuestros.
- **Nombres, no frases**: "Dibujos nuevos", no "✨ Sugeridos para ti". Se evitan
  saludos y preguntas de relleno.
- Cuando inevitable usar palabra: **una sola palabra, gigante, redondeada**
  ("Oops", "Listo").

### Para el padre (copy de Play Store, onboarding, Parent Zone)

- **Cálido, no comercial**. Hablamos de "su peque", no de "el usuario".
- **Filosófico, no funcional**. Vendemos calma, no features.
- **Honesto sobre lo que NO hacemos**: "sin anuncios, sin compras, sin
  prisa". Es diferenciador.
- **Sin culpa**: nunca "no te pierdas", "última oportunidad",
  "tu peque te necesita".
- **Texto normal, no emoji**: las superficies dirigidas al padre (Parent
  Zone, resumen de actividad, notificaciones, ajustes) son para adultos
  lectores. Se prioriza texto legible; el emoji decorativo se evita o se
  reduce a un icono funcional puntual. Nunca se sobrecarga de emoji ni se usa
  emoji como señal principal. Precedentes: las notificaciones del teléfono y
  la sección de padres tuvieron que corregirse hacia texto plano.

### Ejemplos canónicos

| ✅ Correcto | ❌ Evitar |
|------------|----------|
| "A su ritmo, sin prisa" | "Practica todos los días" |
| "Una galería solo suya" | "Comparte tus mejores dibujos" |
| "Refugio creativo" | "La mejor app de dibujo para niños" |
| "Su lienzo, su decisión" | "100+ plantillas profesionales" |
| "Muchos amigos esperando color" | "Desbloquea más contenido" |

Catálogo completo de captions y descripciones en
[docs/PLAY_LISTING_PROGRESS.md](PLAY_LISTING_PROGRESS.md).

### Idioma

- **Documentación y copy de marketing**: español (es-419) y inglés (en-US).
- **Código y comentarios**: inglés. **Nunca mezclar** (ver
  [CLAUDE.md](../CLAUDE.md#common-pitfalls)).

---

## 5. Identidad visual

### 5.1 Paleta de marca

La paleta canónica vive en
[feature/common/.../theme/Color.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Color.kt).
Cualquier asset de marketing o expresión de marca debe usar **estos
hex**, no aproximaciones. Tabla técnica completa de tokens (todos los
slots Material + custom) en
[DESIGN_TOKENS.md](DESIGN_TOKENS.md#2-color-tokens).

#### Paleta canónica "Caja de Crayolas" (2026-05)

Derivada del icono C-Stroke. **Fuente única de verdad** para identidad
de marca. Cualquier color de marketing, accent expresivo, o feature
nueva que necesite "sentirse Crayon" se construye con estos cinco hex.

| Token (Color.kt) | Hex | Rol de marca |
|------------------|-----|--------------|
| `crayon_blue` | `#4F86D2` | Color ancla — primer trazo del icono, primary aspiracional. |
| `crayon_red` | `#F46570` | Acento expresivo cálido — momentos celebratorios. |
| `crayon_yellow` | `#F4C842` | Alegría, llamadas a la acción suaves. |
| `crayon_green` | `#5BA869` | Naturaleza, refresco, contenido vivo. |
| `crayon_ink` | `#1A1A1A` | Outlines, texto fuerte sobre fondos claros. |

**Fondo de marca**: blanco puro `#FFFFFF`. No hay color cálido secundario
en el set canónico — el contraste y la calidez vienen exclusivamente de
los cuatro trazos + el ink.

> Por qué cinco: son los colores presentes en el icono de marca
> (cuatro trazos del crayón + outline). Cream y naranja deliberadamente
> fuera del set — el icono no los usa, así que no son canónicos.

#### Tema Material 3 en runtime (Light — único activo)

Los tokens M3 que la app usa están **alineados a la paleta canónica**
tras la cascada de mayo 2026.

| Rol | Hex | Uso de marca |
|-----|-----|--------------|
| **Primary** | `#4F86D2` | `crayon_blue`. Acción principal, selección. Color ancla. |
| **Primary Container** | `#DCE9F8` | Fondos suaves derivados de primary. |
| **Secondary** | `#F4C842` | `crayon_yellow`. Acentos juguetones, CTAs alternativos. |
| **Secondary Container** | `#FFF4D1` | Highlights cálidos. |
| **Tertiary** | `#F46570` | `crayon_red`. Acento expresivo, momentos celebratorios. |
| **Tertiary Container** | `#FFE3E6` | Soft pink para overlays delicados. |
| **Error** | `#DC2626` | Solo errores reales. |
| **Background / Surface** | `#FCFCFF` | Fondo limpio. |
| **On Surface** | `#1A1A1A` | `crayon_ink`. Texto primario. |
| **Seed** | `#4F86D2` | Coincide con primary. |

#### Custom colors

| Rol | Hex | Uso |
|-----|-----|-----|
| `CustomColor1` | `#5BA869` | `crayon_green`. Categoría naturaleza. |
| `CustomColor2` | `#F46570` | `crayon_red`. Categoría vehículos (reemplazó al púrpura off-brand). |

#### Paleta de marketing (Play Store, screenshots)

Tras la cascada de Fase 3, el tema `default` en
`marketing/play-screenshots/` **usa la paleta canónica**:

- **Fondo**: blanco puro `#FFFFFF` (sin cream ni beige).
- **Captions**: fondo en `crayon_blue` `#4F86D2`, texto blanco.
- **Decoraciones**: trazos crayón en `crayon_green` (arriba) y
  `crayon_red` (abajo), con dots en los 4 colores de marca.
- **Feature graphic 1024×500**: wordmark "Crayón" hand-drawn (PNG
  generado por Gemini) + trío de crayones con textura de pigmento.

#### Temas estacionales (marketing)

`marketing/play-screenshots/` soporta variantes temáticas que rotan en
campañas:

- `default` — beige + verde oliva
- `christmas` — rojos cálidos + verdes oscuros
- `three-kings` — dorados + púrpuras
- `spring` — pasteles + verdes claros

Cada tema **respeta la promesa de marca** (no hay "Black Friday" ni
banners de descuento). Solo decoración estacional cálida.

### 5.2 Tipografía

Fuentes canónicas:

- **Fredoka** (Medium, SemiBold, Bold) — displays, headlines, títulos de
  componente y labels (botones, chips). Redondeada y lúdica: es la voz del
  niño.
- **Nunito** (Regular, Medium, Bold, ExtraBold) — solo texto de lectura
  (body, 12–18sp), p. ej. la zona de padres.

Sistema completo y escala M3 Expressive en
[docs/UI_DESIGN_SYSTEM.md](UI_DESIGN_SYSTEM.md#typography-system).

### 5.3 Formas

Sistema redondeado y orgánico (`CrayonShapes`). Nada cuadrado o cortante.
Detalle en [docs/UI_DESIGN_SYSTEM.md](UI_DESIGN_SYSTEM.md#shape-system).

### 5.4 Motion

- **Spring physics**, no tween.
- **Damping medio-bouncy** para feedback.
- Auto-dismiss en overlays (2–3s). **Nunca** botón de cerrar manual en
  feedback positivo.

Patrones detallados en
[docs/UI_DESIGN_SYSTEM.md](UI_DESIGN_SYSTEM.md#use-expressive-animations).

### 5.5 Iconografía y assets

| Asset | Estado | Ruta |
|-------|--------|------|
| App icon (mipmap, legacy) | ✅ **C-Stroke** (May 2026) | `app/src/main/res/mipmap-*/ic_launcher{,_round}.png` |
| Adaptive icon (foreground + monochrome) | ✅ Bg blanco, foreground C de 4 colores | `app/src/main/res/mipmap-anydpi-v26/ic_launcher{,_round}.xml` + `mipmap-*/ic_launcher_{foreground,monochrome}.png` |
| Play Store 512×512 | ✅ | `marketing/icons/crayon_playstore_512.png` |
| Pipeline de regeneración | ✅ | `marketing/icons/*.mjs` + `sources/` |
| Icono lápices | ✅ | `app/src/main/res/drawable/ic_pencils.xml` |
| Mascota Lottie | ⚠️ Infrautilizada — no hay personaje canónico aún | `app/src/main/res/raw/` |

**Backlog de marca**:

- Definir y desplegar **mascota Lottie** como personaje de marca recurrente
  (referencia en ROADMAP feature #14).
- Rediseñar feature graphic 1024×500 con la nueva paleta canónica
  (cascada de marketing, ver §8).

---

## 6. Lo que NO somos (anti-patrones de marca)

Lista deliberada para frenar tentaciones comerciales:

- ❌ **Sin streaks visibles al niño**. Ni "llevas 7 días dibujando".
- ❌ **Sin ranking entre usuarios**. Ni "top dibujantes de la semana".
- ❌ **Sin sharing social desde el niño**. El padre puede exportar; el
  niño nunca ve "compartir en redes".
- ❌ **Sin notificaciones culpabilizadoras**. Ni "te perdiste el dibujo
  de hoy".
- ❌ **Sin paywall, sin ads (incluso rewarded), sin compras in-app**.
- ❌ **Sin Play Games, sin sign-in, sin cloud sync, sin cuenta**.
- ❌ **Sin colores neón saturados como decisión por defecto**. La paleta
  base es cálida, no estridente. Saturado se reserva para celebración
  puntual.
- ❌ **Sin texto extenso en UI del niño**. Si necesita más de una palabra,
  no es para él.
- ❌ **Sin emoji como interfaz**, ni en la UI del niño ni en la del padre,
  ni en captions de marketing. En Parent Zone, resumen de actividad,
  notificaciones y ajustes se usa texto normal; como mucho, un icono
  funcional puntual.

Origen: `docs/ROADMAP.md` § "Lo que explícitamente NO entra".

---

## 7. Aplicación práctica de la marca

### 7.1 Al escribir copy nuevo

1. ¿Es para un niño no-lector? → un dibujo o icono y animación, sin palabra
   (o una sola palabra corta). Nunca emoji.
2. ¿Es para padre? → cálido, filosófico, sin culpa. **Texto normal, sin
   emoji** (Parent Zone, notificaciones, ajustes).
3. ¿Promete algo que la app no entrega? → reescribir.
4. ¿Mide al niño contra alguien? → reescribir.

### 7.2 Al añadir colores en código

1. Usar siempre `MaterialTheme.colorScheme.*` cuando exista un rol
   Material que aplique.
2. Si el color no encaja en un rol Material (ej: gradiente de marca,
   contraste especial), **agrégalo a `CrayonColors`** con nombre
   semántico. Nunca hardcodees `Color(0xFF...)` inline.
3. Excepción tolerada: paletas de dibujo del niño
   (`feature/paintingcanvas/colorPalete/ColorPalette.kt`) — son contenido,
   no chrome.

### 7.3 Al diseñar assets de marketing

1. Tomar hex desde [DESIGN_TOKENS.md](DESIGN_TOKENS.md#2-color-tokens)
   (referencia técnica) o desde la paleta de marketing
   (`marketing/play-screenshots/`).
2. Usar Fredoka/Nunito, no fuentes genéricas.
3. Captions: bold ~48-60pt, fondo `crayon_blue` con texto blanco,
   sin emoji, barra superior 120-150px, dejar 50px libres abajo (ver
   [PLAY_LISTING_PROGRESS.md](PLAY_LISTING_PROGRESS.md)).

### 7.4 Al añadir una feature nueva

Filtro filosófico antes de empezar
([ROADMAP.md](ROADMAP.md#principios-operacionales)):

- ¿Respeta los 7 principios?
- ¿El niño puede usarla sin leer?
- ¿Hay un evento de Firebase Analytics planeado?
  (ver [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md#firebase-analytics))

---

## 8. Brechas conocidas (backlog de marca)

| Prioridad | Item | Origen |
|-----------|------|--------|
| 🔴 Alta | Definir mascota canónica (Lottie) | ROADMAP feature #14 |
| 🟡 Media | Alinear gradientes de `CrayonColors.PlayMode` con la paleta canónica (siguen siendo púrpura/cian/naranja off-brand pese a estar abstraídos) | Phase 4 fallout, May 2026 |
| 🟢 Baja | Tema dark | UI_DESIGN_SYSTEM (no implementado) |
| 🟢 Baja | Exportar design tokens (JSON) para sincronizar Figma↔código | DESIGN_TOKENS § 9 |

---

## 9. Referencias cruzadas

- **Filosofía operativa del producto**: [docs/ROADMAP.md](ROADMAP.md)
- **Tokens visuales (referencia técnica canónica)**: [docs/DESIGN_TOKENS.md](DESIGN_TOKENS.md)
- **Sistema de diseño técnico**: [docs/UI_DESIGN_SYSTEM.md](UI_DESIGN_SYSTEM.md)
- **Marketing y Play Store**: [docs/PLAY_LISTING_PROGRESS.md](PLAY_LISTING_PROGRESS.md)
- **Implementación del tema**: [feature/common/README.md](../feature/common/README.md)
- **Paleta canónica (código)**: [feature/common/.../theme/Color.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Color.kt)
- **Audiencia y reglas globales**: [CLAUDE.md](../CLAUDE.md)

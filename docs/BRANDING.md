# Branding de Crayon

> Documento canónico de marca. Consolida la filosofía del producto, la
> identidad visual y la voz/tono. Toda decisión de marketing, UI, copy o
> assets se valida contra este documento.
>
> **Última actualización**: 2026-05-09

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

- **Visual primero**: emoji, icono, animación, sonido. El texto es el
  último recurso.
- Cuando inevitable usar palabra: **una sola palabra, gigante, redondeada**
  ("¡Sí!", "Oops", "Listo").

### Para el padre (copy de Play Store, onboarding, Parent Zone)

- **Cálido, no comercial**. Hablamos de "su peque", no de "el usuario".
- **Filosófico, no funcional**. Vendemos calma, no features.
- **Honesto sobre lo que NO hacemos**: "sin anuncios, sin compras, sin
  prisa". Es diferenciador.
- **Sin culpa**: nunca "no te pierdas", "última oportunidad",
  "tu peque te necesita".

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
Cualquier asset de marketing debe usar **estos hex**, no aproximaciones.
Tabla técnica completa de tokens (todos los slots Material + custom) en
[DESIGN_TOKENS.md](DESIGN_TOKENS.md#2-color-tokens).

#### Colores principales (Light theme — único activo)

| Rol | Hex | Uso de marca |
|-----|-----|--------------|
| **Primary** | `#0077C2` | Acción principal, selección. Color "ancla" de Crayon. |
| **Primary Container** | `#C2E7FF` | Fondos suaves, badges. |
| **Secondary** | `#F59E0B` | Acentos juguetones, CTAs alternativos. |
| **Secondary Container** | `#FFEFCC` | Surfaces cálidas, highlights. |
| **Tertiary** | `#E91E63` | Acento expresivo, momentos celebratorios. |
| **Tertiary Container** | `#FFD9E2` | Soft pink para overlays delicados. |
| **Error** | `#DC2626` | Solo errores reales. |
| **Background / Surface** | `#FCFCFF` | Fondo limpio. |
| **On Surface** | `#1A1C1E` | Texto primario. |
| **Seed** | `#1982C4` | Base para Material You / dynamic color. |

#### Custom colors

| Rol | Hex | Uso |
|-----|-----|-----|
| `CustomColor1` | `#8AC926` | Verde brillante (acento naturaleza). |
| `CustomColor2` | `#6A4C93` | Púrpura (acento creatividad). |

#### Paleta de marketing (Play Store, screenshots)

Documentada en `marketing/play-screenshots/`. **Tema "default"**:

- **Beige cálido** (fondo de captions): coherente con `surface`.
- **Verde-oliva** (texto de captions): no mapea 1:1 con la paleta de la
  app — es **paleta de marketing exclusiva**, evocando crayolas y papel
  artesano.

> ⚠️ Esta divergencia entre paleta in-app y paleta de marketing es
> intencional pero **frágil**. Si se rediseña, mantener coherencia
> emocional (cálido, terroso, no-comercial).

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

- **Fredoka** (SemiBold, Bold) — displays y headlines (44–72sp). Redondeada,
  amigable, lectura fácil para padres.
- **Nunito** (Regular, Medium, Bold) — body y labels (11–18sp).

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
| App icon (mipmap) | ⚠️ **Genérico, pendiente rediseño** | `app/src/main/res/mipmap-*/ic_launcher*.webp` |
| Adaptive icon | ⚠️ Fondo `#3DDC84` (verde Android genérico) | `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` |
| Icono de UI (crayolas) | ✅ | `app/src/main/res/drawable/main_icon.xml` |
| Icono lápices | ✅ | `app/src/main/res/drawable/ic_pencils.xml` |
| Mascota Lottie | ⚠️ Infrautilizada — no hay personaje canónico aún | `app/src/main/res/raw/` |

**Backlog de marca** (de [PLAY_LISTING_PROGRESS.md](PLAY_LISTING_PROGRESS.md)):

- Rediseñar app icon con identidad propia (no caja de crayolas genérica).
- Definir y desplegar **mascota Lottie** como personaje de marca recurrente
  (referencia en ROADMAP feature #14).
- Rediseñar feature graphic 1024×500 sin grid genérico.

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
- ❌ **Sin emoji en captions de marketing**. El emoji vive en la UI del
  niño, no en la voz hacia el padre.

Origen: `docs/ROADMAP.md` § "Lo que explícitamente NO entra".

---

## 7. Aplicación práctica de la marca

### 7.1 Al escribir copy nuevo

1. ¿Es para un niño no-lector? → emoji + animación, sin palabra.
2. ¿Es para padre? → cálido, filosófico, sin culpa, sin emoji.
3. ¿Promete algo que la app no entrega? → reescribir.
4. ¿Mide al niño contra alguien? → reescribir.

### 7.2 Al añadir colores en código

1. Usar siempre `MaterialTheme.colorScheme.*`.
2. Si necesitas un color que no existe, **agrégalo a `Color.kt`** con
   nombre semántico, no lo hardcodees inline.
3. Excepción tolerada: paletas de dibujo del niño
   (`feature/paintingcanvas/colorPalete/ColorPalette.kt`) — son contenido,
   no chrome.

### 7.3 Al diseñar assets de marketing

1. Tomar hex desde [DESIGN_TOKENS.md](DESIGN_TOKENS.md#2-color-tokens)
   (referencia técnica) o desde la paleta de marketing
   (`marketing/play-screenshots/`).
2. Usar Fredoka/Nunito, no fuentes genéricas.
3. Captions: bold ~48-60pt, color verde-oliva o beige, sin emoji,
   barra superior 120-150px, dejar 50px libres abajo (ver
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
| 🔴 Alta | Rediseñar app icon | PLAY_LISTING_PROGRESS § Baja prioridad / aquí elevado |
| 🔴 Alta | Definir mascota canónica (Lottie) | ROADMAP feature #14 |
| 🟡 Media | Refactor de hardcoded colors en `feature/home/.../PlayMode.kt` (gradientes púrpura/cian/naranja) | Auditoría 2026-05-09 |
| 🟡 Media | Feature graphic 1024×500 sin grid genérico | PLAY_LISTING_PROGRESS |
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

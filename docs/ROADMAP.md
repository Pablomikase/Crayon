# Roadmap de Crayon

> Plan de evolución de la app fiel a su filosofía: **un refugio creativo para niños no-lectores, sin texto, sin presión, sin comparación**.

**Última actualización**: Abril 2026

---

## Filosofía como Brújula

Toda decisión en este roadmap se valida contra estos principios. Si una feature no los cumple, no entra — sin importar su atractivo comercial.

1. **Audiencia no-lectora** — en la UI del niño la comunicación es visual, animada y sonora; el texto, cuando es inevitable, es para padres. Las superficies dirigidas a padres/adultos (Parent Zone, notificaciones, ajustes) son la excepción: usan **texto normal y legible**, sin sobrecarga de emoji.
2. **Sin ranking ni comparación social** — ningún niño debe sentir que "va perdiendo".
3. **Sin gamification tóxico** — nada de streaks que castigan al fallar, nada de FOMO, nada de notificaciones culpabilizadoras.
4. **Process over result** — celebramos el cómo dibuja, no qué tan "bien" queda.
5. **Refuerzo positivo emergente** — la recompensa aparece como un detalle vivo en el mundo del niño, no como un trofeo acumulable.
6. **Mental health first** — la app es un espacio de calma. Promueve el flujo, no la ansiedad.
7. **Parental control real, no teatro** — los límites de tiempo y la privacidad de los datos del niño son sagrados.

> **Lo que explícitamente NO entra en este roadmap**: Play Games / Level Up, achievements externos, sign-in con cuentas, cloud sync, monetización con paywall, ads (incluso rewarded), streaks que castigan al fallar, sharing social que invite a comparar.

---

## Estado Actual

### Fortalezas
- Clean Architecture multi-módulo
- Material 3 Expressive con feedback visual rico
- Localización (EN, ES)
- Pipeline de SVG remoto funcional
- Sistema de notificaciones implementado
- Sistema de preferencias de usuario implementado
- Lottie integrado (assets: astronauta, fantasma, etc.)

### Brechas vs. la Filosofía
- Canvas dependiente de plantillas — el niño no puede crear desde cero
- Toolbar limitado — sin bucket fill, sin pinceles, sin sellos
- Sin parental controls — los padres no tienen agencia
- Sin daily loop — no hay razón para abrir la app cada día
- Sin recuperación si la app muere a mitad de un dibujo (riesgo emocional alto en niños)
- Mascota Lottie infrautilizada — no hay identidad de marca con personaje

---

## Pre-requisito: Estabilidad

No se construye sobre cimientos rotos. Estos bugs amplifican el daño con cada feature nueva.

- [ ] Fix memory leak en screenshot (`EditorViewModel.kt`)
- [ ] Migraciones explícitas de Room DB (eliminar `fallbackToDestructiveMigration`)
- [ ] Auto-save del canvas — perder un dibujo en progreso no es "molestia técnica", es romperle el corazón a un niño
- [ ] Test coverage > 60% en módulos de canvas y persistencia

---

## Análisis de Funcionalidades

Priorización por **valor / esfuerzo**, valorando especialmente:
- Reutilización de infraestructura existente (SVG remoto, notificaciones, Lottie)
- Alineación con la filosofía
- Impacto en mental health de la audiencia

### Las 18 Funcionalidades Propuestas

| # | Funcionalidad | Valor | Esfuerzo | Ratio | Fase |
|---|---------------|-------|----------|-------|------|
| 11 | Más categorías de plantillas | 8 | 1 | **8.0** | 1 |
| 10 | Colores recientes | 5 | 1 | **5.0** | 1 |
| 1  | Modo Lienzo Libre | 9 | 2 | **4.5** | 1 |
| 17 | Modo Sin Distracciones | 6 | 1 | **6.0** | 1 |
| 9  | Sonidos de feedback | 7 | 2 | **3.5** | 1 |
| 7  | Fondos / Escenas | 8 | 3 | **2.7** | 2 |
| 13 | Favoritos en galería | 5 | 2 | **2.5** | 1 |
| 14 | Mascota reactiva | 8 | 3 | **2.7** | 1 |
| 6  | Reto visual diario | 8 | 4 | **2.0** | 2 |
| 3  | Sellos / Stickers | 8 | 4 | **2.0** | 2 |
| 2  | Bucket Fill | 9 | 5 | **1.8** | 2 |
| 15 | Marco decorativo al guardar | 5 | 3 | **1.7** | 2 |
| 12 | Insignias visuales (local) | 6 | 4 | **1.5** | 2 |
| 5  | Parent Zone (PIN visual) | 9 | 6 | **1.5** | 3 |
| 18 | Temas estacionales UI | 5 | 4 | **1.25** | 4 |
| 16 | Widget de Android | 6 | 5 | **1.2** | 4 |
| 4  | Estilos de pincel | 7 | 7 | **1.0** | 4 |
| 8  | Modo guiado | 7 | 9 | **0.78** | 4 |

### Sugerencias Adicionales Alineadas con la Filosofía

| # | Funcionalidad | Valor | Esfuerzo | Por qué encaja |
|---|---------------|-------|----------|----------------|
| A | **Auto-save / recuperación** | 9 | 2 | Perder un dibujo es trauma, no fricción técnica |
| B | **Onboarding Lottie sin texto** | 7 | 2 | Audiencia no-lectora; misión crítica |
| C | **Print intent** | 6 | 2 | Reconecta lo digital con lo físico — los padres aman colgar dibujos |
| D | **Color mixing** (arrastrar colores) | 7 | 4 | Descubrimiento educativo, no instrucción |
| E | **Simetría / espejo** | 7 | 4 | Wow factor con esfuerzo medio; resultados que sorprenden al niño |
| F | **Time-lapse del dibujo** | 8 | 6 | Celebra el proceso, no el resultado |
| G | **Shape stamps** (círculo, estrella) | 6 | 3 | Accesibilidad para los más pequeños que aún no dibujan formas |
| H | **Sonidos ambientales de fondo** | 7 | 2 | Lluvia, océano, bosque. Flow state. Mental health directo. |
| I | **Modo "antes de dormir"** | 7 | 3 | Paleta cálida, mascota bostezando, fondo oscuro suave. Calma activa. |
| J | **Pantalla de respiración** | 6 | 2 | Animación corta inflar/desinflar antes del canvas. Pausa consciente. |
| K | **Recompensas vivas emergentes** | 8 | 5 | Mariposas Lottie aparecen sobre el dibujo si usa muchos colores. Recompensa **no acumulable**, no comparable. |
| L | **Modo Cuento Visual** | 7 | 6 | Varias páginas como libro animado. Narrativa sin texto. |
| M | **Cápsula del tiempo visual** | 6 | 3 | "Mira lo que dibujaste hace 3 meses" — reflexión sin presión, sin streaks. |
| N | **Modo Co-creación multi-touch** | 7 | 7 | Dos niños dibujan juntos en la misma tablet. Cooperativo, no competitivo. |
| O | **Diario visual del ánimo** | 7 | 5 | El niño elige una carita antes de dibujar. El padre ve tendencias en Parent Zone. Insight emocional consentido. |

---

## Roadmap por Fases

### FASE 1 — Quick Wins (3-4 semanas)

Features de alto ratio que reutilizan infraestructura. Bajo riesgo, beneficio inmediato.

- [ ] **#11** Más categorías de plantillas (vehículos, dinosaurios, comida, espacio, cuentos) — solo content delivery
- [ ] **#10** Colores recientes (últimos 8 colores)
- [ ] **#1** Modo Lienzo Libre — entry point al canvas sin SVG inicial
- [ ] **#17** Modo Sin Distracciones — DnD activo durante el canvas
- [ ] **#9** Sonidos de feedback (trazo, color pop, save chime)
- [ ] **#13** Favoritos en galería (corazón animado)
- [ ] **#14** Mascota reactiva — usa los Lottie existentes en triggers clave
- [ ] **#A** Auto-save (movido desde estabilidad si no se hizo allí)
- [ ] **#B** Onboarding Lottie sin texto

**Foco filosófico de la fase**: ampliar la libertad creativa (lienzo libre), respetar los gustos del niño (favoritos, colores recientes), y dar identidad de marca con la mascota.

---

### FASE 2 — El Corazón Creativo (6-8 semanas)

Las features que el niño percibe como "magia". Reutilizan SVG remoto y notificaciones.

- [ ] **#2** Bucket Fill (flood fill con tolerancia de color para SVG anti-aliased)
- [ ] **#3** Sellos / Stickers (biblioteca remota: animales, comida, vehículos, dinosaurios, espacio)
- [ ] **#7** Fondos / Escenas (selector pre-canvas: cielo nocturno, océano, selva)
- [ ] **#6** Reto Visual Diario — notificación + Lottie + plantilla del día. **Sin penalización por no aceptar**.
- [ ] **#15** Marco decorativo al guardar
- [ ] **#12** Insignias visuales locales — primer dibujo, todos los colores, X dibujos guardados. **Solas en el dispositivo, sin comparación**.
- [ ] **#G** Shape stamps
- [ ] **#H** Sonidos ambientales de fondo

**Foco filosófico**: el niño tiene más herramientas para expresarse, recibe invitaciones (no obligaciones), y se le celebra de forma local sin compararlo con nadie.

---

### FASE 3 — Parent Zone & Bienestar (5-6 semanas)

La fase del adulto en la sombra. Los padres son los guardianes; merecen agencia real.

- [ ] **#5 Parent Zone** (gate por PIN **visual**, no texto)
  - [ ] Exportar dibujo a galería del dispositivo
  - [ ] Compartir creación (Share sheet nativo)
  - [ ] **#C** Print intent
  - [ ] Estadísticas de tiempo de uso
  - [ ] Configurar límite de tiempo de pantalla (con respeto real, no avisos ignorables)
  - [ ] Activar/desactivar notificaciones por categoría
  - [ ] Acceso al **#O** Diario visual del ánimo del niño (con consentimiento explícito en setup)
- [ ] **#I** Modo "antes de dormir" (activación manual + opcional automática por hora)
- [ ] **#J** Pantalla de respiración (opcional, una vez al día como apertura calmada)

**Foco filosófico**: el padre tiene control sin invadir; el niño tiene rituales que lo calman. Mental health es producto, no lema.

---

### FASE 4 — Riqueza Creativa Profunda (8-12 semanas)

Inversión más alta, payoff a largo plazo. Diferenciadores reales frente a apps similares.

- [ ] **#4** Estilos de pincel (crayón texturizado, marcador, acuarela, spray)
- [ ] **#D** Color mixing (arrastrar un color sobre otro)
- [ ] **#E** Simetría / espejo
- [ ] **#F** Time-lapse del dibujo
- [ ] **#K** Recompensas vivas emergentes (mariposas, peces, estrellas que aparecen sobre el dibujo según comportamiento — **nunca acumulables, nunca comparables**)
- [ ] **#16** Widget de Android (último dibujo en home screen — orgullo del niño visible para los padres)
- [ ] **#18** Temas estacionales UI
- [ ] **#L** Modo Cuento Visual
- [ ] **#M** Cápsula del tiempo visual
- [ ] **#N** Modo Co-creación multi-touch
- [ ] **#8** Modo Guiado (paso a paso animado, **process over result**)

**Foco filosófico**: profundidad creativa sin perder la calma. Cada herramienta abre un nuevo mundo, ninguna empuja a competir.

---

## Métricas de Éxito (alineadas con la filosofía)

No medimos "más es mejor". Medimos "saludable es mejor".

### Engagement Saludable
- Sesión promedio entre **8 y 30 min** (rango sano para audiencia infantil)
- % sesiones que activan **Modo Sin Distracciones** > 30%
- % sesiones que terminan con dibujo guardado > 50% (señal de cierre satisfactorio)

### Audiencia y Recomendación
- Activación de **Parent Zone** > 40% (señal de adultos involucrados)
- Reviews positivas que mencionan "sin presión", "tranquilo", "creativo" > 30%
- Rating en Play Store > 4.5

### Mental Health
- % sesiones largas (>45 min) con activación de **Pantalla de respiración** o **Modo antes de dormir** > 20%
- Sin streaks visibles al niño que generen ansiedad
- Tasa de aceptación de Reto Diario sin penalización por ignorarlo

### Lo que NO medimos
- DAU/MAU como métrica de éxito (queremos uso intencional, no compulsivo)
- ARPU / conversión (no hay paywall)
- Streaks ni días consecutivos
- Comparación entre usuarios

---

## Principios Operacionales

1. **Cada feature pasa por el filtro filosófico** antes de entrar al backlog. Si no se alinea, se descarta — aunque sea técnicamente trivial.
2. **El texto es el último recurso**. Antes hay icono, animación, sonido.
3. **Las notificaciones invitan, nunca presionan**. Sin "¡Te perdiste el dibujo de hoy!".
4. **Los logros viven en el dispositivo del niño**. No hay servidor, no hay cuenta, no hay sincronización con identidad.
5. **Los datos del niño son privados**. Lo que ve el padre en Parent Zone es agregado y respetuoso.
6. **El refuerzo positivo es emergente**, no acumulable. Mariposas que aparecen y se van, no medallas que se cuentan.

---

## Recursos Útiles

- [Designing for Children (Android)](https://developer.android.com/docs/quality-guidelines/build-for-billions/device-capacity)
- [Material 3 Expressive](https://m3.material.io/)
- [Glance API (Widgets)](https://developer.android.com/jetpack/androidx/releases/glance)
- [Lottie for Android](https://airbnb.io/lottie/)

---

## Historial de Cambios

| Fecha | Cambio |
|-------|--------|
| Enero 2026 | Documento inicial |
| Abril 2026 | Reescritura completa: alineamiento estricto con la filosofía de Crayon. Eliminadas secciones de Level Up, monetización y métricas comerciales. Integradas las 18 funcionalidades propuestas + 15 sugerencias adicionales (A-O) seleccionadas por encaje filosófico. |

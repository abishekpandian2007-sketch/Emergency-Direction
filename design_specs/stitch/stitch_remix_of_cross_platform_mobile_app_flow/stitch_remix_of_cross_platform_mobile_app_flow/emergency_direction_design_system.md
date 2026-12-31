---
name: "Emergency Direction"
description: "High-clarity campus emergency evacuation and safety system for Android (Material 3) and iOS (SwiftUI)."
---

## Overview

Emergency Direction is a school and campus safety platform built for high-stress moments—floods, earthquakes, cyclones, and landslides—where every second counts. The interface prioritizes instant legibility outdoors, unambiguous status hierarchy, and calm, decisive wayfinding across both Android (Material 3) and iOS (SwiftUI).

The visual style is **Corporate / Modern (Dark Mode)** with high-contrast functional clarity: deep slate-navy surfaces (`#0F131F` / `#181B27`) that reduce glare in low-light emergencies, crisp light typography, luminous emergency coral-red for critical alerts and SOS actions, verified mint-emerald for safe assembly points and headcount confirmation, and luminous cobalt blue for active navigation routes.

## Colors

Colors carry strict semantic meaning so students, teachers, and administrators can read danger, safety, and navigation state at a glance in dark mode.

- **Primary (Cobalt Blue):** Active navigation, primary actions, and live weather/route status.
- **Secondary (Safety Emerald):** Verified CORS/RTK assembly points, safe student status, and clear routes.
- **Tertiary / Error (Critical Red):** Active emergency banners, blocked corridors, and SOS triggers.
- **Warning (Advisory Amber):** Cyclone advisories, preparedness checklists, and unverified GPS notices.
- **Navy (Command Ink):** Crisp light slate-blue (`#DCE4F7`) for high-authority headings on dark surfaces.

```yaml
colors:
  primary: "#8AA8FF"
  on-primary: "#00184A"
  primary-container: "#2757C3"
  on-primary-container: "#FFFFFF"
  primary-soft: "#1A2B56"
  on-primary-soft: "#DBE1FF"
  secondary: "#82D7B7"
  on-secondary: "#002117"
  secondary-container: "#006C52"
  on-secondary-container: "#FFFFFF"
  secondary-soft: "#092D24"
  on-secondary-soft: "#9DF4D2"
  tertiary: "#FF8A79"
  on-tertiary: "#410000"
  tertiary-container: "#B91E14"
  on-tertiary-container: "#FFFFFF"
  tertiary-soft: "#3E1012"
  on-tertiary-soft: "#FFDAD5"
  error: "#FFB4AB"
  on-error: "#690004"
  error-container: "#930009"
  on-error-container: "#FFDAD5"
  warning: "#FBBF24"
  on-warning: "#291800"
  warning-container: "#451A03"
  on-warning-container: "#FEF3C7"
  navy: "#DCE4F7"
  on-navy: "#0F131F"
  background: "#0F131F"
  on-background: "#DFE1F3"
  surface: "#0F131F"
  surface-container-lowest: "#0A0E19"
  surface-container-low: "#181B27"
  surface-container: "#1C1F2B"
  surface-container-high: "#262A36"
  surface-container-highest: "#313441"
  on-surface: "#DFE1F3"
  on-surface-variant: "#C3C6D5"
  outline: "#8D909F"
  outline-variant: "#434653"
```

## Typography

The type system pairs **Alatsi** for crisp, authoritative screen titles and alert headlines with **Instrument Sans** for highly legible UI labels, student lists, and instructions. **Red Hat Mono** is used for coordinates, distances, timestamps, and RTK precision readouts with `tabular-nums`.

```yaml
typography:
  display-lg:
    fontFamily: "Alatsi"
    fontSize: 36px
    fontWeight: 400
    lineHeight: 42px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Alatsi"
    fontSize: 28px
    fontWeight: 400
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Alatsi"
    fontSize: 24px
    fontWeight: 400
    lineHeight: 30px
    letterSpacing: -0.2px
  headline-md:
    fontFamily: "Instrument Sans"
    fontSize: 20px
    fontWeight: 700
    lineHeight: 26px
    letterSpacing: -0.1px
  title-lg:
    fontFamily: "Instrument Sans"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Instrument Sans"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 22px
    letterSpacing: 0px
  body-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.3px
  mono-md:
    fontFamily: "Red Hat Mono"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
    letterSpacing: 0px
  mono-sm:
    fontFamily: "Red Hat Mono"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 14px
    letterSpacing: 0px
```

## Layout & Spacing

Mobile screens target a `390px` viewport with a **Fluid Grid** and `16px` horizontal page margins. A strict `4px` base grid governs all padding, gaps, and touch targets (`44px` minimum on iOS, `48px` minimum on Android).

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 24px
  page-margin: 16px
```

## Elevation & Depth

Hierarchy is built through **tonal surface layering** (`surface` → `surface-container-lowest` white cards) paired with subtle `1px` `outline-variant` hairlines and soft ambient elevation (`shadow-sm`) on primary interactive cards. Avoid heavy drop shadows or translucent glass blurs so text remains crisp in bright daylight.

## Shapes

Cards and alert banners use generous `16px` (`lg`) corners on Android Material 3 and `14px`–`16px` (`lg`) grouped containers on iOS SwiftUI. Filter chips, status badges, and bottom navigation active indicators use `full` pill radii.

```yaml
rounded:
  sm: 6px
  DEFAULT: 10px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Transitions are immediate and purposeful. Interactive presses and tab switches complete within `120ms`, while alert banners and route sheets enter with a crisp `220ms` decelerating curve. Nothing loops or pulses unless indicating an active live SOS hold.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

Copy is **calm, direct, and imperative**. Under emergency conditions, every label names a concrete action or status (`Move to Assembly Area A`, `View safe route`, `Call 112`, `Submit report`) rather than vague reassurance.

- **Capitalisation:** Sentence case for all alerts, descriptions, and button labels; uppercase only for short 1–2 word status tags (`CRITICAL ALERT`, `LIVE WEATHER`, `SAFE`, `MISSING`, `INJURED`).
- **Numbers & Units:** Use metric units (`240 m • 3 min walk`, `28°C`, `18 / 20 safe`) with `tabular-nums` for instant scanning.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`

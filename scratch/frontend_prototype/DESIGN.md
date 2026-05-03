---
name: Linear Minimalism
colors:
  surface: '#121315'
  surface-dim: '#121315'
  surface-bright: '#38393a'
  surface-container-lowest: '#0d0e0f'
  surface-container-low: '#1b1c1d'
  surface-container: '#1f2021'
  surface-container-high: '#292a2b'
  surface-container-highest: '#343536'
  on-surface: '#e3e2e3'
  on-surface-variant: '#c4c7c8'
  inverse-surface: '#e3e2e3'
  inverse-on-surface: '#303032'
  outline: '#8e9192'
  outline-variant: '#444748'
  surface-tint: '#c6c6c7'
  primary: '#ffffff'
  on-primary: '#2f3131'
  primary-container: '#e2e2e2'
  on-primary-container: '#636565'
  inverse-primary: '#5d5f5f'
  secondary: '#a7caf3'
  on-secondary: '#063254'
  secondary-container: '#274b6e'
  on-secondary-container: '#99bbe4'
  tertiary: '#ffffff'
  on-tertiary: '#2f3300'
  tertiary-container: '#dfed1a'
  on-tertiary-container: '#636900'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#e2e2e2'
  primary-fixed-dim: '#c6c6c7'
  on-primary-fixed: '#1a1c1c'
  on-primary-fixed-variant: '#454747'
  secondary-fixed: '#d0e4ff'
  secondary-fixed-dim: '#a7caf3'
  on-secondary-fixed: '#001d35'
  on-secondary-fixed-variant: '#25496c'
  tertiary-fixed: '#dfed1a'
  tertiary-fixed-dim: '#c3d000'
  on-tertiary-fixed: '#1b1d00'
  on-tertiary-fixed-variant: '#454a00'
  background: '#121315'
  on-background: '#e3e2e3'
  surface-variant: '#343536'
typography:
  headline-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '600'
    lineHeight: '1.2'
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: '1.3'
    letterSpacing: -0.01em
  body-base:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: '1.6'
    letterSpacing: '0'
  body-sm:
    fontFamily: Inter
    fontSize: 13px
    fontWeight: '400'
    lineHeight: '1.5'
    letterSpacing: '0'
  label-mono:
    fontFamily: Space Grotesk
    fontSize: 12px
    fontWeight: '500'
    lineHeight: '1'
    letterSpacing: 0.05em
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  unit: 4px
  gutter: 24px
  margin: 32px
  container-max: 1200px
---

## Brand & Style

This design system is built on the principles of precision, speed, and high-fidelity utility. It targets developer-centric and high-performance productivity tools where the interface serves as a silent partner to the user's workflow. 

The aesthetic is a fusion of **Minimalism** and **Glassmorphism**, characterized by deep obsidian surfaces, razor-thin borders, and purposeful monochromatic depth. It prioritizes clarity over decoration, using subtle glowing accents to signify activity and focus. The emotional response is one of calm control, professional reliability, and cutting-edge technical sophistication.

## Colors

The color palette is anchored in a custom dark scale to maximize contrast and reduce eye strain. The primary background utilizes `zinc-950` to create a "void" effect, allowing content to float on elevated planes.

- **Primary (White):** Used for high-priority actions and essential text.
- **Secondary (Crisp Blue):** Reserved for selection states, subtle highlights, and brand reinforcement.
- **Tertiary (Neon Lime):** Used sparingly as a "utility accent" for success states or specialized features.
- **Neutrals:** A tight range of Zinc grays defines the structural hierarchy.

## Typography

The typography system relies on **Inter** for its systematic, utilitarian qualities. It is tuned with tight tracking and specific line heights to maintain a compact, "pro" feel. **Space Grotesk** is introduced as a secondary label font to provide a technical, geometric edge to metadata, status badges, and code-adjacent elements, mirroring the precision of a monospaced font while remaining highly legible.

## Layout & Spacing

This design system employs a **Fixed Grid** model for main content areas to ensure consistency across large displays, while internal components utilize a contextual **4px base unit**. 

Layouts should favor high-density information architecture with generous outer margins to focus the user's eye. Use an 8-column or 12-column grid for dashboard views, ensuring that gutters remain narrow (16-24px) to maintain a sense of structural tightness.

## Elevation & Depth

Hierarchy is established through **Tonal Layering** and **Subtle Outlines** rather than heavy shadows.

1.  **Level 0 (Base):** `zinc-950` — The main canvas.
2.  **Level 1 (Surface):** `zinc-900` — Used for sidebars and background grouping.
3.  **Level 2 (Cards/Menus):** `zinc-900` with a 1px `zinc-800` border.
4.  **Active Focus:** A 1px border of `zinc-700` or a primary blue glow.

Shadows should be "ambient" — very large blur radius (32px+), low opacity (20-40%), and purely black to simulate a soft lift off the surface.

## Shapes

The shape language is **Soft (0.25rem/4px)**. This creates a disciplined, architectural look that feels modern but avoids the playfulness of larger border radii. Buttons and inputs should strictly follow the 4px radius, while larger containers like cards may scale to 8px (rounded-lg) to soften the overall composition.

## Components

### Buttons
- **Primary:** Solid white background with black text. No shadow, 1px inset border.
- **Secondary:** Transparent background, `zinc-800` border, white text.
- **Active State:** A "glowing pulse" effect using a box-shadow with the primary blue color at 0.4 opacity, concentrated within a 4px spread.

### Cards
- Use `zinc-900/50` with a backdrop-filter blur of 10px.
- 1px border using `zinc-800`.
- On hover, the border should transition to `zinc-700`.

### Inputs & Selects
- Background: `zinc-950`.
- Border: `zinc-800`.
- Focus: Border color shifts to `white` or `blue-400` with a subtle outer glow.

### Active State Indicators
- Use a small (6px) pulse dot for "live" or "active" statuses. 
- The pulse animation should be a soft scale-out effect with the primary blue color.

### Lists & Navigation
- Hover states should use a subtle `zinc-900` background fill with no border.
- Active navigation items receive a vertical 2px line on the far left or right.
/* ============================================================================
   DESIGN TOKENS — Smart Institutional Timetable Generator V2
   ============================================================================
   Visual identity: a "ledger / academic register" aesthetic rather than a
   generic admin-dashboard template. Timetables are fundamentally tabular,
   grid-based documents — so the design leans into that with visible grid
   lines, a monospace data face for the schedule itself, and a warm
   "rubber-stamp amber" accent instead of the default SaaS blue/purple.

   Both a light ("paper") and dark ("chalkboard") theme are defined as CSS
   variables on :root / [data-theme="dark"] — Module 1 requires a working
   dark/light toggle, and doing it via variables means every component
   just works in both themes automatically, no per-component overrides.
   ============================================================================ */

:root {
  /* ---- Light theme ("Paper") ---- */
  --color-bg: #F7F5F0;
  --color-surface: #FFFFFF;
  --color-surface-raised: #FFFFFF;
  --color-border: #D8D3C7;
  --color-border-strong: #1B2430;

  --color-text-primary: #1B2430;
  --color-text-secondary: #5B5648;
  --color-text-muted: #8C8775;

  --color-accent: #C8791F;        /* warm amber/rubber-stamp accent */
  --color-accent-hover: #A8631A;
  --color-accent-soft: #F3E3CC;

  --color-success: #4D7C58;
  --color-success-soft: #E1ECE3;
  --color-danger: #B3473F;
  --color-danger-soft: #F5DEDC;
  --color-warning: #B8862E;
  --color-warning-soft: #F2E7CF;

  --color-lab-block: #5B6F9E;
  --color-lab-block-soft: #E3E7F2;
  --color-lunch-block: #8C8775;
  --color-lunch-block-soft: #ECEAE3;

  --font-display: 'Source Serif 4', 'Georgia', serif;
  --font-body: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  --font-mono: 'JetBrains Mono', 'IBM Plex Mono', 'Courier New', monospace;

  --radius-sm: 3px;
  --radius-md: 5px;
  --radius-lg: 8px;

  --shadow-sm: 0 1px 2px rgba(27, 36, 48, 0.08);
  --shadow-md: 0 2px 8px rgba(27, 36, 48, 0.10);
  --shadow-lg: 0 8px 24px rgba(27, 36, 48, 0.14);

  --transition-fast: 120ms ease;
  --transition-base: 200ms ease;
}

[data-theme="dark"] {
  /* ---- Dark theme ("Chalkboard") ---- */
  --color-bg: #14181F;
  --color-surface: #1B2128;
  --color-surface-raised: #20272F;
  --color-border: #2E3640;
  --color-border-strong: #4A5560;

  --color-text-primary: #EDEAE2;
  --color-text-secondary: #ABA89D;
  --color-text-muted: #767468;

  --color-accent: #E0A84A;
  --color-accent-hover: #EFC07A;
  --color-accent-soft: #3A2F1C;

  --color-success: #7FAE8C;
  --color-success-soft: #1E2D22;
  --color-danger: #D17870;
  --color-danger-soft: #322020;
  --color-warning: #D6AC5E;
  --color-warning-soft: #332A18;

  --color-lab-block: #8C9CC9;
  --color-lab-block-soft: #232A3D;
  --color-lunch-block: #767468;
  --color-lunch-block-soft: #23211B;

  --shadow-sm: 0 1px 2px rgba(0, 0, 0, 0.3);
  --shadow-md: 0 2px 8px rgba(0, 0, 0, 0.35);
  --shadow-lg: 0 8px 24px rgba(0, 0, 0, 0.45);
}

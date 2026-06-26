/* ============================================================================
   ANALYTICS — Module 6 specific styles.

   Charts are hand-rolled CSS bar charts, not a charting library — the data
   here (workload counts, subject distribution) is simple enough that pulling
   in Chart.js/D3 for a handful of horizontal bars would be exactly the kind
   of "unnecessary library" the brief asks to avoid. Real chart libraries
   make sense for genuinely complex visualizations; this isn't one.
   ============================================================================ */

.bar-chart {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.bar-chart-row {
  display: grid;
  grid-template-columns: 130px 1fr 50px;
  align-items: center;
  gap: 10px;
}

.bar-chart-row__label {
  font-size: 0.8rem;
  color: var(--color-text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.bar-chart-row__track {
  display: block;
  height: 14px;
  background: var(--color-border);
  border-radius: 999px;
  overflow: hidden;
}

.bar-chart-row__fill {
  display: block;
  height: 100%;
  background: var(--color-accent);
  border-radius: 999px;
  transition: width var(--transition-base);
}

.bar-chart-row__value {
  font-family: var(--font-mono);
  font-size: 0.78rem;
  text-align: right;
  color: var(--color-text-primary);
}

.conflict-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid var(--color-border);
  font-size: 0.84rem;
}
.conflict-row:last-child { border-bottom: none; }

/* ============================================================================
   DASHBOARD — Module 1: stat cards, timetable preview.
   ============================================================================ */

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
  gap: 14px;
  margin-bottom: 28px;
}

.stat-card {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  padding: 16px 18px;
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0; left: 0;
  width: 3px;
  height: 100%;
  background: var(--color-accent);
}

.stat-card__label {
  font-family: var(--font-mono);
  font-size: 0.68rem;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  color: var(--color-text-muted);
  margin-bottom: 6px;
}

.stat-card__value {
  font-family: var(--font-display);
  font-size: 1.8rem;
  font-weight: 600;
  color: var(--color-text-primary);
  line-height: 1;
}

.stat-card__sub {
  font-size: 0.78rem;
  color: var(--color-text-secondary);
  margin-top: 4px;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 18px;
}

@media (max-width: 980px) {
  .dashboard-grid { grid-template-columns: 1fr; }
}

.quality-score-ring {
  display: flex;
  align-items: center;
  gap: 18px;
}

.quality-score-ring svg {
  flex-shrink: 0;
}

.quality-score-ring__value {
  font-family: var(--font-display);
  font-size: 2rem;
  font-weight: 700;
}

.quality-score-ring__label {
  font-size: 0.8rem;
  color: var(--color-text-secondary);
}

/* ---- Timetable grid (shared between Dashboard preview + full Timetable page) ---- */

.timetable-grid-wrapper {
  overflow-x: auto;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
}

.timetable-grid {
  width: 100%;
  border-collapse: collapse;
  font-family: var(--font-mono);
  font-size: 0.78rem;
  min-width: 640px;
}

.timetable-grid th, .timetable-grid td {
  border: 1px solid var(--color-border);
  padding: 8px 10px;
  text-align: left;
  vertical-align: top;
}

.timetable-grid thead th {
  background: var(--color-surface-raised);
  font-weight: 600;
  font-size: 0.7rem;
  text-transform: uppercase;
  letter-spacing: 0.04em;
  color: var(--color-text-secondary);
  position: sticky;
  top: 0;
}

.timetable-grid tbody th {
  background: var(--color-surface-raised);
  font-weight: 600;
  white-space: nowrap;
}

.timetable-cell {
  min-width: 110px;
}

.timetable-cell__subject {
  font-weight: 600;
  color: var(--color-text-primary);
  display: block;
}

.timetable-cell__faculty {
  color: var(--color-text-muted);
  font-size: 0.7rem;
  display: block;
  margin-top: 2px;
}

.timetable-cell--lunch {
  background: var(--color-lunch-block-soft);
  color: var(--color-lunch-block);
  text-align: center;
  font-style: italic;
}

.timetable-cell--lab {
  background: var(--color-lab-block-soft);
}
.timetable-cell--lab .timetable-cell__subject {
  color: var(--color-lab-block);
}

.timetable-cell--empty {
  color: var(--color-text-muted);
  text-align: center;
}

.timetable-cell--fixed {
  background: var(--color-accent-soft);
}

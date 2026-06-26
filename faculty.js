/* ============================================================================
   CALENDAR — Module 5 specific styles: month grid for the class-days view.
   ============================================================================ */

.calendar-month-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
  margin-top: 10px;
}

.calendar-day-cell {
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-mono);
  font-size: 0.72rem;
  border-radius: var(--radius-sm);
  border: 1px solid var(--color-border);
  color: var(--color-text-muted);
}

.calendar-day-cell--class-day {
  background: var(--color-success-soft);
  color: var(--color-success);
  border-color: var(--color-success);
  font-weight: 600;
}

.calendar-month-label {
  font-family: var(--font-mono);
  font-size: 0.72rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: var(--color-text-secondary);
  margin: 16px 0 4px 0;
}

.calendar-month-label:first-child { margin-top: 0; }

.exception-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid var(--color-border);
  font-size: 0.84rem;
}
.exception-row:last-child { border-bottom: none; }

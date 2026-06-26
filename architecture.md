/* ============================================================================
   TIMETABLE ENGINE — Module 2 specific styles.
   ============================================================================ */

.generation-controls {
  display: flex;
  align-items: flex-end;
  gap: 16px;
  flex-wrap: wrap;
}

.generation-status {
  margin: 12px 0 0 0;
  font-size: 0.82rem;
  color: var(--color-text-secondary);
  min-height: 1.2em;
}

.subject-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  max-height: 80px;
  overflow-y: auto;
  padding: 6px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
}

#unplaced-warning {
  margin-top: 14px;
  padding: 12px 14px;
  background: var(--color-warning-soft);
  color: var(--color-warning);
  border-radius: var(--radius-sm);
  font-size: 0.82rem;
}
#unplaced-warning ul { margin: 6px 0 0 18px; padding: 0; }

.score-breakdown-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid var(--color-border);
  font-size: 0.85rem;
}
.score-breakdown-row:last-child { border-bottom: none; }

@media print {
  .generation-controls, .page-header, #quality-breakdown { display: none !important; }
  .dashboard-grid { grid-template-columns: 1fr !important; }
}

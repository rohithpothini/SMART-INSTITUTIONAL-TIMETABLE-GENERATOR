/* ============================================================================
   HISTORY — Module 7 specific styles.
   ============================================================================ */

.history-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 6px;
  border-bottom: 1px solid var(--color-border);
  gap: 10px;
  cursor: pointer;
  border-radius: var(--radius-sm);
  transition: background var(--transition-fast);
}
.history-row:hover { background: var(--color-accent-soft); }
.history-row:last-child { border-bottom: none; }

.history-row.is-selected {
  background: var(--color-accent-soft);
  border-left: 3px solid var(--color-accent);
}

.history-row__main {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.history-row__name {
  font-weight: 600;
  font-size: 0.88rem;
}

.history-row__meta {
  font-size: 0.74rem;
  color: var(--color-text-secondary);
}

.history-row__score {
  font-family: var(--font-mono);
  font-weight: 700;
  font-size: 0.95rem;
}

.history-row__actions {
  display: flex;
  gap: 6px;
}

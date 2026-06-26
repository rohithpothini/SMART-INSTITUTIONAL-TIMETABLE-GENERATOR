/* ============================================================================
   SIDEBAR — left navigation, present on every page.
   ============================================================================ */

.sidebar {
  background: var(--color-surface-raised);
  border-right: 1px solid var(--color-border);
  padding: 22px 16px;
  display: flex;
  flex-direction: column;
}

.sidebar__brand {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 28px;
  padding: 0 6px;
}

.sidebar__brand-mark {
  font-family: var(--font-mono);
  font-weight: 700;
  font-size: 0.95rem;
  color: var(--color-accent);
  letter-spacing: -0.02em;
}

.sidebar__brand-name {
  font-family: var(--font-display);
  font-weight: 600;
  font-size: 0.92rem;
  line-height: 1.2;
  color: var(--color-text-primary);
}

.sidebar__nav {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex: 1;
}

.sidebar__link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 10px;
  border-radius: var(--radius-sm);
  color: var(--color-text-secondary);
  font-size: 0.86rem;
  font-weight: 500;
  text-decoration: none;
  transition: background var(--transition-fast), color var(--transition-fast);
}

.sidebar__link:hover {
  background: var(--color-accent-soft);
  color: var(--color-text-primary);
  text-decoration: none;
}

.sidebar__link.is-active {
  background: var(--color-accent);
  color: #FFFFFF;
}

.sidebar__link-icon {
  font-family: var(--font-mono);
  font-size: 0.72rem;
  width: 18px;
  text-align: center;
  opacity: 0.85;
}

.sidebar__footer {
  border-top: 1px solid var(--color-border);
  padding-top: 14px;
  margin-top: 14px;
}

.theme-toggle {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  padding: 8px 10px;
  border-radius: var(--radius-sm);
  background: transparent;
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
  font-size: 0.8rem;
  cursor: pointer;
}
.theme-toggle:hover { border-color: var(--color-accent); }

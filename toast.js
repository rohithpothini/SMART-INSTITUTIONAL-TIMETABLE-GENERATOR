<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Calendar — Smart Institutional Timetable Generator</title>
  <link rel="stylesheet" href="css/tokens.css" />
  <link rel="stylesheet" href="css/base.css" />
  <link rel="stylesheet" href="css/sidebar.css" />
  <link rel="stylesheet" href="css/dashboard.css" />
  <link rel="stylesheet" href="css/faculty.css" />
  <link rel="stylesheet" href="css/academic-rules.css" />
  <link rel="stylesheet" href="css/calendar.css" />
</head>
<body>
  <script src="js/utils/themeManager.js"></script>

  <div class="app-shell">
    <div id="sidebar-root"></div>

    <main class="main-content">
      <div class="page-header">
        <div>
          <span class="page-header__eyebrow">Module 5</span>
          <h1>Calendar System</h1>
        </div>
      </div>

      <div class="dashboard-grid">
        <div class="card card--raised">
          <h3>Add Academic Term</h3>
          <form id="term-form">
            <div class="field">
              <label for="term-name-input">Term name</label>
              <input class="input" id="term-name-input" placeholder="e.g. Semester 1, 2026" required />
            </div>
            <div style="display:grid; grid-template-columns: 1fr 1fr; gap: 14px;">
              <div class="field">
                <label for="term-start-input">Start date</label>
                <input class="input" id="term-start-input" type="date" required />
              </div>
              <div class="field">
                <label for="term-end-input">End date</label>
                <input class="input" id="term-end-input" type="date" required />
              </div>
            </div>
            <div class="field">
              <label>Working days</label>
              <div style="display:flex; gap:8px; flex-wrap:wrap;">
                <label class="checkbox-pill"><input type="checkbox" value="0" checked /> Mon</label>
                <label class="checkbox-pill"><input type="checkbox" value="1" checked /> Tue</label>
                <label class="checkbox-pill"><input type="checkbox" value="2" checked /> Wed</label>
                <label class="checkbox-pill"><input type="checkbox" value="3" checked /> Thu</label>
                <label class="checkbox-pill"><input type="checkbox" value="4" checked /> Fri</label>
                <label class="checkbox-pill"><input type="checkbox" value="5" /> Sat</label>
                <label class="checkbox-pill"><input type="checkbox" value="6" /> Sun</label>
              </div>
            </div>
            <button type="submit" class="btn btn--primary">Add Term</button>
          </form>
        </div>

        <div class="card card--raised">
          <h3>All Terms</h3>
          <div id="terms-list"><div class="empty-state">Loading...</div></div>
        </div>
      </div>

      <div class="card card--raised" style="margin-top:18px;">
        <div style="display:flex; justify-content:space-between; align-items:baseline; flex-wrap:wrap; gap:12px;">
          <h3 style="margin:0;">Holidays &amp; Special Class Dates</h3>
          <select class="select" id="exception-term-select" style="max-width:260px;"></select>
        </div>

        <form id="exception-form" style="margin-top:16px; display:flex; gap:12px; align-items:flex-end; flex-wrap:wrap;">
          <div class="field" style="margin:0;">
            <label for="exception-date-input">Date</label>
            <input class="input" id="exception-date-input" type="date" required />
          </div>
          <div class="field" style="margin:0;">
            <label for="exception-type-select">Type</label>
            <select class="select" id="exception-type-select">
              <option value="HOLIDAY">Holiday (excludes this date)</option>
              <option value="SPECIAL_CLASS">Special class (includes this date)</option>
            </select>
          </div>
          <div class="field" style="margin:0; flex:1; min-width:180px;">
            <label for="exception-note-input">Note</label>
            <input class="input" id="exception-note-input" placeholder="e.g. Independence Day" />
          </div>
          <button type="submit" class="btn btn--primary">Add</button>
        </form>

        <div id="exceptions-list" style="margin-top:16px;"><div class="empty-state">Select a term above.</div></div>
      </div>

      <div class="card card--raised" style="margin-top:18px;">
        <h3>Academic Calendar View</h3>
        <p style="font-size:0.82rem; color:var(--color-text-secondary);">Computed class days for the selected term &mdash; combines working days, holidays, and special class dates.</p>
        <div id="class-days-view"><div class="empty-state">Select a term above.</div></div>
      </div>
    </main>
  </div>

  <script src="js/api/apiClient.js"></script>
  <script src="js/utils/toast.js"></script>
  <script src="js/components/sidebar.js"></script>
  <script src="js/pages/calendar.js"></script>
</body>
</html>

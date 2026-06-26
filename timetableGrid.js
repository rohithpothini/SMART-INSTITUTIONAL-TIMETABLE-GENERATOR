<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Timetable Engine — Smart Institutional Timetable Generator</title>
  <link rel="stylesheet" href="css/tokens.css" />
  <link rel="stylesheet" href="css/base.css" />
  <link rel="stylesheet" href="css/sidebar.css" />
  <link rel="stylesheet" href="css/dashboard.css" />
  <link rel="stylesheet" href="css/timetable-engine.css" />
</head>
<body>
  <script src="js/utils/themeManager.js"></script>

  <div class="app-shell">
    <div id="sidebar-root"></div>

    <main class="main-content">
      <div class="page-header">
        <div>
          <span class="page-header__eyebrow">Module 2</span>
          <h1>Timetable Engine</h1>
        </div>
      </div>

      <div class="card card--raised no-print" style="margin-bottom:20px;">
        <div class="generation-controls">
          <div class="field" style="margin:0; min-width:220px;">
            <label for="gen-section-select">Section</label>
            <select class="select" id="gen-section-select"></select>
          </div>

          <div class="field" style="margin:0; min-width:200px;">
            <label for="gen-term-select">Academic term</label>
            <select class="select" id="gen-term-select"></select>
          </div>

          <div class="field" style="margin:0; min-width:180px;">
            <label for="gen-mode-select">Mode</label>
            <select class="select" id="gen-mode-select">
              <option value="full">Full (all subjects)</option>
              <option value="subjectOnly">Subject-only</option>
              <option value="teacherOnly">Teacher-only</option>
            </select>
          </div>

          <div class="field" id="subject-picker-field" style="margin:0; min-width:240px; display:none;">
            <label>Select subjects</label>
            <div id="subject-picker-checkboxes" class="subject-picker"></div>
          </div>

          <button class="btn btn--primary" id="generate-btn">&#9881; Generate Timetable</button>
        </div>
        <p id="generation-status" class="generation-status"></p>
      </div>

      <div class="dashboard-grid">
        <div class="card card--raised">
          <div style="display:flex; justify-content:space-between; align-items:baseline; margin-bottom: 12px;">
            <h3 style="margin:0;">Generated Timetable</h3>
            <div style="display:flex; gap:8px;" class="no-print">
              <button class="btn btn--sm" id="regenerate-btn" disabled>&#8635; Regenerate</button>
              <button class="btn btn--sm" id="export-pdf-btn" disabled>Export PDF</button>
              <button class="btn btn--sm" id="export-excel-btn" disabled>Export Excel</button>
              <button class="btn btn--sm" id="export-json-btn" disabled>Export JSON</button>
              <button class="btn btn--sm" id="print-btn" disabled>Print</button>
            </div>
          </div>
          <div id="generated-grid-container">
            <div class="empty-state">No timetable generated for this section yet. Choose a section + term above and click "Generate Timetable".</div>
          </div>
          <div id="unplaced-warning" style="display:none;"></div>
        </div>

        <div class="card card--raised">
          <h3>Quality Breakdown</h3>
          <div id="quality-breakdown">
            <div class="empty-state">Generate a timetable to see its score.</div>
          </div>
        </div>
      </div>
    </main>
  </div>

  <script src="js/api/apiClient.js"></script>
  <script src="js/utils/toast.js"></script>
  <script src="js/components/sidebar.js"></script>
  <script src="js/components/timetableGrid.js"></script>
  <script src="js/utils/printHelper.js"></script>
  <script src="js/pages/timetable-engine.js"></script>
</body>
</html>

<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Analytics — Smart Institutional Timetable Generator</title>
  <link rel="stylesheet" href="css/tokens.css" />
  <link rel="stylesheet" href="css/base.css" />
  <link rel="stylesheet" href="css/sidebar.css" />
  <link rel="stylesheet" href="css/dashboard.css" />
  <link rel="stylesheet" href="css/timetable-engine.css" />
  <link rel="stylesheet" href="css/analytics.css" />
</head>
<body>
  <script src="js/utils/themeManager.js"></script>

  <div class="app-shell">
    <div id="sidebar-root"></div>

    <main class="main-content">
      <div class="page-header">
        <div>
          <span class="page-header__eyebrow">Module 6</span>
          <h1>Analytics</h1>
        </div>
        <div style="display:flex; gap:10px;">
          <select class="select" id="analytics-section-select" style="min-width:200px;"></select>
          <button class="btn btn--sm" id="export-analytics-btn">Export Analytics (JSON)</button>
        </div>
      </div>

      <section class="stat-grid" id="analytics-stat-grid"></section>

      <div class="dashboard-grid">
        <div class="card card--raised">
          <h3>Teacher Workload Distribution</h3>
          <div id="faculty-chart"><div class="empty-state">No data yet.</div></div>
        </div>
        <div class="card card--raised">
          <h3>Subject Distribution</h3>
          <div id="subject-chart"><div class="empty-state">No data yet.</div></div>
        </div>
      </div>

      <div class="card card--raised" style="margin-top:18px;">
        <h3>Conflict Report</h3>
        <div id="conflicts-container"><div class="empty-state">No conflicts to report.</div></div>
      </div>
    </main>
  </div>

  <script src="js/api/apiClient.js"></script>
  <script src="js/utils/toast.js"></script>
  <script src="js/components/sidebar.js"></script>
  <script src="js/pages/analytics.js"></script>
</body>
</html>

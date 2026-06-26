<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Dashboard — Smart Institutional Timetable Generator</title>
  <link rel="stylesheet" href="css/tokens.css" />
  <link rel="stylesheet" href="css/base.css" />
  <link rel="stylesheet" href="css/sidebar.css" />
  <link rel="stylesheet" href="css/dashboard.css" />
</head>
<body>
  <script src="js/utils/themeManager.js"></script>

  <div class="app-shell">
    <div id="sidebar-root"></div>

    <main class="main-content">
      <div class="page-header">
        <div>
          <span class="page-header__eyebrow">Overview</span>
          <h1>Dashboard</h1>
        </div>
        <div>
          <select class="select" id="section-selector" style="min-width: 220px;"></select>
        </div>
      </div>

      <section class="stat-grid" id="stat-grid">
        <!-- Stat cards are injected by dashboard.js -->
      </section>

      <section class="dashboard-grid">
        <div class="card card--raised">
          <h3>Current Timetable Preview</h3>
          <div id="timetable-preview">
            <div class="empty-state">No timetable generated yet for this section.</div>
          </div>
        </div>

        <div class="card card--raised">
          <h3>Schedule Quality</h3>
          <div id="quality-score-container">
            <div class="empty-state">Generate a timetable to see its quality score.</div>
          </div>
        </div>
      </section>
    </main>
  </div>

  <script src="js/api/apiClient.js"></script>
  <script src="js/utils/toast.js"></script>
  <script src="js/components/sidebar.js"></script>
  <script src="js/components/timetableGrid.js"></script>
  <script src="js/pages/dashboard.js"></script>
</body>
</html>

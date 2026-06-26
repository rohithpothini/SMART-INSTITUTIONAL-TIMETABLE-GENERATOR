<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Academic Rules — Smart Institutional Timetable Generator</title>
  <link rel="stylesheet" href="css/tokens.css" />
  <link rel="stylesheet" href="css/base.css" />
  <link rel="stylesheet" href="css/sidebar.css" />
  <link rel="stylesheet" href="css/dashboard.css" />
  <link rel="stylesheet" href="css/faculty.css" />
  <link rel="stylesheet" href="css/academic-rules.css" />
</head>
<body>
  <script src="js/utils/themeManager.js"></script>

  <div class="app-shell">
    <div id="sidebar-root"></div>

    <main class="main-content">
      <div class="page-header">
        <div>
          <span class="page-header__eyebrow">Module 4</span>
          <h1>Academic Rules</h1>
        </div>
      </div>

      <div class="tabs no-print">
        <button class="tab-btn is-active" data-tab="classes">Classes &amp; Sections</button>
        <button class="tab-btn" data-tab="subjects">Subjects</button>
        <button class="tab-btn" data-tab="fixed">Fixed Periods</button>
      </div>

      <!-- TAB: Classes & Sections -->
      <section data-tab-panel="classes" class="dashboard-grid">
        <div class="card card--raised">
          <h3>Add Class</h3>
          <form id="class-form">
            <div class="field">
              <label for="class-name-input">Class name</label>
              <input class="input" id="class-name-input" placeholder="e.g. CSE 2nd Year" required />
            </div>
            <button type="submit" class="btn btn--primary">Add Class</button>
          </form>

          <h3 style="margin-top:24px;">Add Section</h3>
          <form id="section-form">
            <div class="field">
              <label for="section-class-select">Class</label>
              <select class="select" id="section-class-select" required></select>
            </div>
            <div style="display:grid; grid-template-columns: 1fr 1fr; gap: 14px;">
              <div class="field">
                <label for="section-name-input">Section name</label>
                <input class="input" id="section-name-input" placeholder="A" required />
              </div>
              <div class="field">
                <label for="section-students-input">Student count</label>
                <input class="input" id="section-students-input" type="number" min="0" value="60" />
              </div>
            </div>
            <button type="submit" class="btn btn--primary">Add Section</button>
          </form>
        </div>

        <div class="card card--raised">
          <h3>All Sections</h3>
          <div id="sections-list"><div class="empty-state">Loading...</div></div>
        </div>
      </section>

      <!-- TAB: Subjects -->
      <section data-tab-panel="subjects" class="dashboard-grid" style="display:none;">
        <div class="card card--raised">
          <h3>Add Subject</h3>
          <form id="subject-form">
            <div class="field">
              <label for="subject-name-input">Subject name</label>
              <input class="input" id="subject-name-input" placeholder="e.g. Data Structures" required />
            </div>
            <div class="field">
              <label for="subject-code-input">Subject code</label>
              <input class="input" id="subject-code-input" placeholder="CS201" />
            </div>
            <div style="display:grid; grid-template-columns: 1fr 1fr; gap: 14px;">
              <div class="field">
                <label for="subject-weekly-input">Weekly periods</label>
                <input class="input" id="subject-weekly-input" type="number" min="1" value="3" />
              </div>
              <div class="field">
                <label for="subject-priority-input">Priority (0&ndash;10)</label>
                <input class="input" id="subject-priority-input" type="number" min="0" max="10" value="0" />
              </div>
            </div>
            <label class="checkbox-pill" style="margin-bottom:14px; width:fit-content;">
              <input type="checkbox" id="subject-islab-input" />
              This is a lab (occupies 2 consecutive periods)
            </label>
            <button type="submit" class="btn btn--primary">Add Subject</button>
          </form>
        </div>

        <div class="card card--raised">
          <h3>All Subjects</h3>
          <div id="subjects-list"><div class="empty-state">Loading...</div></div>
        </div>
      </section>

      <!-- TAB: Fixed Periods -->
      <section data-tab-panel="fixed" class="dashboard-grid" style="display:none;">
        <div class="card card--raised">
          <h3>Add Fixed Period</h3>
          <p style="font-size:0.82rem; color:var(--color-text-secondary);">Lock a slot so the engine never touches it &mdash; e.g. a Monday morning Assembly.</p>
          <form id="fixed-period-form">
            <div class="field">
              <label for="fixed-section-select">Section</label>
              <select class="select" id="fixed-section-select" required></select>
            </div>
            <div style="display:grid; grid-template-columns: 1fr 1fr; gap: 14px;">
              <div class="field">
                <label for="fixed-day-select">Day</label>
                <select class="select" id="fixed-day-select">
                  <option value="0">Monday</option>
                  <option value="1">Tuesday</option>
                  <option value="2">Wednesday</option>
                  <option value="3">Thursday</option>
                  <option value="4">Friday</option>
                </select>
              </div>
              <div class="field">
                <label for="fixed-period-select">Period</label>
                <select class="select" id="fixed-period-select">
                  <option value="0">Period 1</option>
                  <option value="1">Period 2</option>
                  <option value="2">Period 3</option>
                  <option value="3">Period 4</option>
                  <option value="5">Period 6</option>
                  <option value="6">Period 7</option>
                </select>
              </div>
            </div>
            <div class="field">
              <label for="fixed-label-input">Label</label>
              <input class="input" id="fixed-label-input" placeholder="e.g. Assembly" required />
            </div>
            <button type="submit" class="btn btn--primary">Add Fixed Period</button>
          </form>
        </div>

        <div class="card card--raised">
          <h3>Fixed Periods for Selected Section</h3>
          <div id="fixed-periods-list"><div class="empty-state">Select a section above.</div></div>
        </div>
      </section>
    </main>
  </div>

  <script src="js/api/apiClient.js"></script>
  <script src="js/utils/toast.js"></script>
  <script src="js/components/sidebar.js"></script>
  <script src="js/pages/academic-rules.js"></script>
</body>
</html>

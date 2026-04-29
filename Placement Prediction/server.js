/**
 * Placement Predictor API — matches POST /api/students from placement-predictor.html
 * Table: students (SQLite file: placement.db next to this script)
 */
const path = require('path');
const express = require('express');
const cors = require('cors');
const Database = require('better-sqlite3');

const PORT = Number(process.env.PORT) || 8080;
const app = express();

app.use(cors());
app.use(express.json({ limit: '32kb' }));

const dbPath = path.join(__dirname, 'placement.db');
const db = new Database(dbPath);

db.exec(`
  CREATE TABLE IF NOT EXISTS students (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cgpa REAL NOT NULL,
    internships INTEGER NOT NULL,
    projects INTEGER NOT NULL,
    branch TEXT NOT NULL,
    has_backlogs INTEGER NOT NULL DEFAULT 0,
    coding_test_score INTEGER,
    english_test_score INTEGER,
    probability REAL NOT NULL,
    created_at TEXT DEFAULT (datetime('now'))
  );
`);

const insertStmt = db.prepare(`
  INSERT INTO students (
    cgpa, internships, projects, branch, has_backlogs,
    coding_test_score, english_test_score, probability
  ) VALUES (
    @cgpa, @internships, @projects, @branch, @has_backlogs,
    @coding_test_score, @english_test_score, @probability
  )
`);

function validatePayload(body) {
  const cgpa = Number(body.cgpa);
  const internships = Number(body.internships);
  const projects = Number(body.projects);
  const branch = body.branch;
  const probability = Number(body.probability);
  if (
    Number.isNaN(cgpa) || cgpa < 0 || cgpa > 10 ||
    Number.isNaN(internships) || internships < 0 ||
    Number.isNaN(projects) || projects < 0 ||
    typeof branch !== 'string' || !branch.length ||
    Number.isNaN(probability)
  ) {
    return { error: 'Invalid or missing fields' };
  }
  const hasBacklogs = Boolean(body.hasBacklogs);
  let coding = body.codingTestScore;
  let english = body.englishTestScore;
  if (coding != null) coding = Number(coding);
  if (english != null) english = Number(english);
  if (coding != null && (Number.isNaN(coding) || coding < 0 || coding > 10)) {
    return { error: 'Invalid codingTestScore' };
  }
  if (english != null && (Number.isNaN(english) || english < 0 || english > 5)) {
    return { error: 'Invalid englishTestScore' };
  }
  return {
    row: {
      cgpa,
      internships: Math.trunc(internships),
      projects: Math.trunc(projects),
      branch,
      has_backlogs: hasBacklogs ? 1 : 0,
      coding_test_score: coding == null ? null : Math.trunc(coding),
      english_test_score: english == null ? null : Math.trunc(english),
      probability
    }
  };
}

app.post('/api/students', (req, res) => {
  const v = validatePayload(req.body);
  if (v.error) {
    res.status(400).json({ ok: false, error: v.error });
    return;
  }
  try {
    const info = insertStmt.run(v.row);
    res.status(201).json({ ok: true, id: Number(info.lastInsertRowid) });
  } catch (e) {
    console.error(e);
    res.status(500).json({ ok: false, error: 'Database error' });
  }
});

/** Optional: list rows (newest first) — useful for checking data */
app.get('/api/students', (req, res) => {
  try {
    const rows = db.prepare(
      'SELECT id, cgpa, internships, projects, branch, has_backlogs, coding_test_score, english_test_score, probability, created_at FROM students ORDER BY id DESC LIMIT 500'
    ).all();
    res.json({ ok: true, students: rows });
  } catch (e) {
    console.error(e);
    res.status(500).json({ ok: false, error: 'Database error' });
  }
});

/** Frontend (placement UI) — open http://localhost:PORT/ after npm start */
const publicDir = path.join(__dirname, 'public');
app.use(express.static(publicDir));

app.listen(PORT, () => {
  console.log(`Open the app: http://localhost:${PORT}/`);
  console.log(`API: POST/GET /api/students  |  SQLite: ${dbPath}`);
});

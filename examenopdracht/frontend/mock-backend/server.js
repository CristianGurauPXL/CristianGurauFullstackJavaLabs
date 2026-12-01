/**
 * Mock backend for the maaltijdbox frontend.
 * Based on the teacher's fake_backend/version1a: the user and role come from request headers.
 *
 *   GET  /api/health     is the server running?                    (public)
 *   GET  /api/recipes    the recipes of this week's menu (US1)     (needs X-USER + X-ROLE)
 *
 * Start:  npm install && npm start   ->  http://localhost:3000
 *
 * Headers (required for protected routes):
 *   X-USER:  <username>                         e.g. an.peeters
 *   X-ROLE:  KLANT | MEDEWERKER | CHAUFFEUR
 *
 * This mock disappears once the real backend is reachable through the gateway (week 12).
 * The response shapes here follow the same contract as the real backend will.
 */
const express = require('express');
const app = express();
const PORT = 3000;
const ROLES = ['KLANT', 'MEDEWERKER', 'CHAUFFEUR'];

// ───────────────────────── Data ─────────────────────────
const recipes = [
  {
    id: 1,
    name: 'Romige paddenstoelenrisotto',
    description: 'Arborio met kastanjechampignons, Parmezaan en verse tijm.',
    prepTimeMinutes: 35,
    servings: 2,
    allergens: ['melk', 'selderij', 'sulfiet']
  },
  {
    id: 2,
    name: 'Thaise groene curry met kip',
    description: 'Kip, sperziebonen en paprika in kokosmelk, met jasmijnrijst.',
    prepTimeMinutes: 30,
    servings: 2,
    allergens: ['vis', 'schaaldieren']
  },
  {
    id: 3,
    name: 'Zalm met krieltjes en dillesaus',
    description: 'Ovengebakken zalm, geroosterde krieltjes en een frisse dillesaus.',
    prepTimeMinutes: 25,
    servings: 2,
    allergens: ['vis', 'melk', 'mosterd']
  },
  {
    id: 4,
    name: 'Vegetarische linzenbolognese',
    description: 'Rode linzen, wortel en tomaat met volkoren spaghetti.',
    prepTimeMinutes: 30,
    servings: 4,
    allergens: ['gluten', 'selderij']
  },
  {
    id: 5,
    name: 'Shakshuka met feta',
    description: 'Eieren gepocheerd in een pittige tomatensaus, met feta en pitabrood.',
    prepTimeMinutes: 20,
    servings: 2,
    allergens: ['eieren', 'melk', 'gluten']
  },
  {
    id: 6,
    name: 'Ovengeroosterde groenten met couscous',
    description: 'Courgette, aubergine en kikkererwten met citroen en munt.',
    prepTimeMinutes: 40,
    servings: 4,
    allergens: ['gluten', 'sesamzaad']
  },
  {
    id: 7,
    name: 'Stoofvlees op grootmoeders wijze',
    description: 'Rundvlees gestoofd in donker bier, met frietjes en appelmoes.',
    prepTimeMinutes: 60,
    servings: 4,
    allergens: ['gluten', 'mosterd', 'selderij']
  },
  {
    id: 8,
    name: 'Poké bowl met tofu',
    description: 'Gemarineerde tofu, edamame, komkommer en sushirijst.',
    prepTimeMinutes: 20,
    servings: 2,
    allergens: []
  }
];

// ───────────────────────── Middleware ─────────────────────────
app.use((req, res, next) => {
  res.header('Access-Control-Allow-Origin', '*');
  res.header('Access-Control-Allow-Methods', 'GET,POST,PUT,PATCH,DELETE,OPTIONS');
  res.header('Access-Control-Allow-Headers', 'Content-Type,X-USER,X-ROLE');
  if (req.method === 'OPTIONS') return res.sendStatus(204);
  next();
});

app.use(express.json());

function sendError(req, res, status, code, message, details) {
  const body = { code, message, status, path: req.originalUrl, timestamp: new Date().toISOString() };
  if (details) body.details = details;
  return res.status(status).json(body);
}

/** Reads X-USER + X-ROLE. There is no user list: whoever the frontend says it is, is accepted. */
function requireUser(req, res, next) {
  const username = req.header('X-USER');
  const role = req.header('X-ROLE');

  if (!username || !role) {
    return sendError(req, res, 401, 'UNAUTHENTICATED', 'Missing X-USER and/or X-ROLE header.');
  }
  if (!ROLES.includes(role)) {
    return sendError(req, res, 400, 'INVALID_ROLE', `Role must be one of ${ROLES.join(', ')} (got "${role}").`);
  }

  req.user = { username, role };
  next();
}

// ───────────────────────── Routes ─────────────────────────
app.get('/api/health', (_req, res) => res.status(200).json({ status: 'UP' }));

app.get('/api/recipes', requireUser, (_req, res) => res.status(200).json(recipes));

// ───────────────────────── 404 and errors ─────────────────────────
app.use((req, res) => sendError(req, res, 404, 'NOT_FOUND', `Path ${req.originalUrl} does not exist.`));

app.use((err, req, res, _next) => {
  if (err.type === 'entity.parse.failed') {
    return sendError(req, res, 400, 'MALFORMED_JSON', 'The body is not valid JSON.');
  }
  console.error(err);
  return sendError(req, res, 500, 'INTERNAL_ERROR', 'Something went wrong.');
});

app.listen(PORT, () => console.log(`Maaltijdbox mock backend listening on http://localhost:${PORT}`));

// שרת חסכונית. מפתח ה-AI נשמר כאן בלבד (משתנה סביבה), לא באפליקציה.
// הוראות הרצה: README.md
const express = require('express');

const MODEL = process.env.GEMINI_MODEL || 'gemini-3.8-flash';
const PROJECT_ID = process.env.FIREBASE_PROJECT_ID || 'heshonit-26df2';
const LIMIT_PER_HOUR = Number(process.env.LIMIT_PER_HOUR || 20);
const FALLBACK_MODEL = process.env.GEMINI_FALLBACK_MODEL || 'gemini-3.5-flash-lite';
const MAX_AGENT_STEPS = 5;

// ---------- כלים שהסוכן יכול להפעיל ----------
const num = (v) => (Number.isFinite(Number(v)) ? Number(v) : 0);

const sortedCategories = (ctx) =>
  (Array.isArray(ctx.categories) ? ctx.categories : []).slice().sort((a, b) => num(b.total) - num(a.total));

const tools = {
  get_month_summary: (ctx) => ({
    income: num(ctx.income),
    expenses: num(ctx.expenses),
    left: num(ctx.income) - num(ctx.expenses),
    categories: sortedCategories(ctx),
  }),
  get_goal_status: (ctx) => {
    if (!ctx.goalName) return { hasGoal: false };
    const remaining = Math.max(0, num(ctx.goalTarget) - num(ctx.goalSaved));
    const left = num(ctx.income) - num(ctx.expenses);
    return {
      hasGoal: true, name: ctx.goalName, target: num(ctx.goalTarget), saved: num(ctx.goalSaved), remaining,
      monthsAtCurrentPace: remaining === 0 ? 0 : left > 0 ? Math.ceil(remaining / left) : null,
    };
  },
  simulate_cut: (ctx, args) => {
    const cat = sortedCategories(ctx).find((c) => c.category === args.category);
    const percent = Math.min(100, Math.max(0, num(args.percent)));
    const saving = cat ? (num(cat.total) * percent) / 100 : 0;
    return { category: args.category, percent, extraSaving: saving, newLeft: num(ctx.income) - num(ctx.expenses) + saving };
  },
  get_history: (ctx) => ({ months: Array.isArray(ctx.history) ? ctx.history.slice(0, 12) : [] }),
};

const declarations = [
  { name: 'get_month_summary', description: 'הכנסות, הוצאות ופירוט קטגוריות של החודש הנוכחי' },
  { name: 'get_goal_status', description: 'יעד החיסכון, כמה נשאר ובעוד כמה חודשים יושג' },
  {
    name: 'simulate_cut', description: 'כמה נחסוך אם נקצץ אחוז מסוים בקטגוריה',
    parameters: {
      type: 'object',
      properties: { category: { type: 'string' }, percent: { type: 'number' } },
      required: ['category', 'percent'],
    },
  },
  { name: 'get_history', description: 'הכנסות והוצאות בחודשים קודמים' },
];

// עומס, שגיאה זמנית או timeout: עוברים למודל הגיבוי, ולשתי דקות מתחילים ממנו
let primaryDownUntil = 0;

async function callModel(fetchFn, key, body) {
  const attempts = [[MODEL, 6000], [FALLBACK_MODEL, 12000], [FALLBACK_MODEL, 12000]];
  if (Date.now() < primaryDownUntil) attempts.shift();
  let last;
  for (const [model, ms] of attempts) {
    try {
      const r = await fetchFn(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', 'x-goog-api-key': key },
        signal: AbortSignal.timeout(ms),
        body,
      });
      if (r.ok) return r;
      last = new Error('model HTTP ' + r.status);
      console.error(`model ${model} HTTP ${r.status}`);
      if (r.status !== 429 && r.status !== 503) break;
    } catch (e) {
      last = e;
      console.error(`model ${model}: ${e.message}`);
    }
    if (model === MODEL) primaryDownUntil = Date.now() + 120000;
  }
  throw last;
}

// ---------- לולאת הסוכן ----------
async function runAgent(question, ctx, key, fetchFn) {
  const contents = [{ role: 'user', parts: [{ text: question }] }];
  const used = [];
  for (let step = 0; step < MAX_AGENT_STEPS; step++) {
    const r = await callModel(fetchFn, key, JSON.stringify({
        systemInstruction: { parts: [{ text:
          'אתה סוכן ייעוץ לחיסכון. לפני שאתה עונה, הפעל את הכלים כדי לקבל נתונים אמיתיים. ' +
          'אל תמציא מספרים. ענה בעברית, קצר ומעשי (עד 4 משפטים).' }] },
        contents,
        tools: [{ functionDeclarations: declarations }],
    }));
    const content = (await r.json())?.candidates?.[0]?.content;
    const parts = content?.parts || [];
    const calls = parts.filter((p) => p.functionCall);
    if (!calls.length) {
      const text = parts.map((p) => p.text || '').join('').trim();
      if (!text) throw new Error('empty model response');
      return { answer: text, tools: used };
    }
    contents.push(content); // מחזירים למודל את התור שלו כמו שהוא
    contents.push({ role: 'user', parts: calls.map(({ functionCall: f }) => {
      used.push(f.name);
      const result = Object.hasOwn(tools, f.name) ? tools[f.name](ctx, f.args || {}) : { error: 'unknown tool' };
      return { functionResponse: { name: f.name, id: f.id, response: result } };
    }) });
  }
  throw new Error('agent did not finish');
}

function ruleBasedAdvice(ctx) {
  const s = tools.get_month_summary(ctx);
  const g = tools.get_goal_status(ctx);
  let a = s.left < 0
    ? `החודש הוצאת ₪${(-s.left).toFixed(0)} יותר ממה שהרווחת. `
    : `החודש נשארו לך ₪${s.left.toFixed(0)}. `;
  if (s.categories.length) {
    a += `הקטגוריה הגבוהה היא ${s.categories[0].category} (₪${num(s.categories[0].total).toFixed(0)}), שם הכי קל לקצץ. `;
  }
  if (g.hasGoal && g.monthsAtCurrentPace) a += `בקצב הזה תגיע ליעד "${g.name}" בעוד כ-${g.monthsAtCurrentPace} חודשים.`;
  return a.trim();
}

// ---------- אבטחה: זיהוי משתמש והגבלת קצב ----------
async function verifyFirebaseToken(token) {
  const admin = require('firebase-admin');
  if (!admin.apps.length) admin.initializeApp({ projectId: PROJECT_ID });
  return (await admin.auth().verifyIdToken(token)).uid;
}

function createApp({ verifyToken = verifyFirebaseToken, fetchFn = fetch,
                     authDisabled = process.env.AUTH_DISABLED === '1', limit = LIMIT_PER_HOUR } = {}) {
  const app = express();
  app.use(express.json({ limit: '20kb' }));
  const hits = new Map();

  app.get('/health', (req, res) => {
    res.json({ status: 'ok', time: new Date().toISOString(), ai: !!process.env.GEMINI_API_KEY });
  });

  const auth = async (req, res, next) => {
    if (authDisabled) { req.uid = req.ip; return next(); }
    const header = req.get('authorization') || '';
    if (!header.startsWith('Bearer ')) return res.status(401).json({ error: 'missing token' });
    try {
      req.uid = await verifyToken(header.slice(7));
      next();
    } catch (e) {
      res.status(401).json({ error: 'invalid token' });
    }
  };

  const rateLimit = (req, res, next) => {
    const now = Date.now();
    const recent = (hits.get(req.uid) || []).filter((t) => now - t < 3600000);
    if (recent.length >= limit) return res.status(429).json({ error: 'too many questions, try later' });
    recent.push(now);
    hits.set(req.uid, recent);
    next();
  };

  app.post('/advice', auth, rateLimit, async (req, res) => {
    const { question, context } = req.body || {};
    if (typeof question !== 'string' || !question.trim() || question.length > 500 ||
        !context || typeof context !== 'object') {
      return res.status(400).json({ error: 'missing or invalid question or context' });
    }
    const key = process.env.GEMINI_API_KEY;
    if (!key) return res.json({ answer: ruleBasedAdvice(context), source: 'rules' });
    try {
      const out = await runAgent(question, context, key, fetchFn);
      res.json({ answer: out.answer, source: 'agent', tools: out.tools });
    } catch (e) {
      console.error('agent failed:', e.message);
      res.json({ answer: ruleBasedAdvice(context), source: 'rules-fallback' });
    }
  });

  return app;
}

module.exports = { createApp, tools };

if (require.main === module) {
  const port = process.env.PORT || 3000;
  createApp().listen(port, () => console.log('Hisconit server on port ' + port));
}

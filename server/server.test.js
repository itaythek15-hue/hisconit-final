const test = require('node:test');
const assert = require('node:assert');
const { createApp, tools } = require('./server');

const context = { income: 4500, expenses: 1980, categories: [{ category: 'בילויים', total: 600 }],
  goalName: 'אוזניות', goalTarget: 400, goalSaved: 200 };

async function withServer(options, run) {
  const server = createApp(options).listen(0);
  const base = `http://127.0.0.1:${server.address().port}`;
  const ask = (body, headers = {}) => fetch(base + '/advice', {
    method: 'POST', headers: { 'Content-Type': 'application/json', ...headers }, body: JSON.stringify(body) });
  try { await run(base, ask); } finally { server.close(); }
}
const good = { question: 'איפה לקצץ?', context };
const token = { Authorization: 'Bearer x' };
const verifyToken = async () => 'user1';

test('health', () => withServer({}, async (base) => {
  assert.strictEqual((await (await fetch(base + '/health')).json()).status, 'ok');
}));

test('rejects a request without a valid token', () => withServer(
  { verifyToken: async () => { throw new Error('bad'); }, authDisabled: false }, async (base, ask) => {
    assert.strictEqual((await ask(good)).status, 401);
    assert.strictEqual((await ask(good, token)).status, 401);
  }));

test('rate limit and validation', () => withServer({ verifyToken, authDisabled: false, limit: 2 }, async (base, ask) => {
  delete process.env.GEMINI_API_KEY;
  assert.strictEqual((await ask({ question: '' }, token)).status, 400);
  assert.strictEqual((await ask(good, token)).status, 200);
  assert.strictEqual((await ask(good, token)).status, 429);
}));

test('agent calls a tool and then answers', async () => {
  process.env.GEMINI_API_KEY = 'test';
  const replies = [
    { parts: [{ functionCall: { name: 'simulate_cut', args: { category: 'בילויים', percent: 50 } } }] },
    { parts: [{ text: 'קצץ בבילויים' }] },
  ];
  const sent = [];
  const fetchFn = async (url, init) => {
    sent.push(JSON.parse(init.body));
    return { ok: true, json: async () => ({ candidates: [{ content: replies.shift() }] }) };
  };
  await withServer({ verifyToken, authDisabled: false, fetchFn }, async (base, ask) => {
    const body = await (await ask(good, token)).json();
    assert.strictEqual(body.source, 'agent');
    assert.deepStrictEqual(body.tools, ['simulate_cut']);
    assert.strictEqual(sent[1].contents[2].parts[0].functionResponse.response.extraSaving, 300);
  });
  delete process.env.GEMINI_API_KEY;
});

test('goal status', () => {
  assert.strictEqual(tools.get_goal_status(context).monthsAtCurrentPace, 1);
});

test('falls back to the second model when the first is overloaded', async () => {
  process.env.GEMINI_API_KEY = 'test';
  const urls = [];
  const fetchFn = async (url) => {
    urls.push(url);
    if (urls.length < 2) return { ok: false, status: 503 };
    return { ok: true, json: async () => ({ candidates: [{ content: { parts: [{ text: 'ok' }] } }] }) };
  };
  await withServer({ verifyToken, authDisabled: false, fetchFn }, async (base, ask) => {
    assert.strictEqual((await (await ask(good, token)).json()).answer, 'ok');
    assert.match(urls[1], /flash-lite/);
  });
  delete process.env.GEMINI_API_KEY;
});

test('falls back when a model call times out', async () => {
  process.env.GEMINI_API_KEY = 'test';
  const fetchFn = async (url) => {
    if (!url.includes('flash-lite')) throw new Error('aborted due to timeout');
    return { ok: true, json: async () => ({ candidates: [{ content: { parts: [{ text: 'ok' }] } }] }) };
  };
  await withServer({ verifyToken, authDisabled: false, fetchFn }, async (base, ask) => {
    assert.strictEqual((await (await ask(good, token)).json()).source, 'agent');
  });
  delete process.env.GEMINI_API_KEY;
});

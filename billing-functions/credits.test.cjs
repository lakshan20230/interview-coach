const test = require('node:test');
const assert = require('node:assert/strict');
const { WELCOME_CREDITS, CREDIT_COSTS, creditBalance, spendCredits } = require('./credits.cjs');

test('welcome balance is granted only for a new record', () => {
  assert.equal(creditBalance(null), WELCOME_CREDITS);
  assert.equal(creditBalance({ balance: 0 }), 0);
  assert.equal(creditBalance({ balance: 37 }), 37);
  assert.equal(creditBalance({ balance: -1 }), 0);
});

test('each feature deducts its cost and preserves the remainder', () => {
  for (const [feature, cost] of Object.entries(CREDIT_COSTS)) {
    assert.deepEqual(spendCredits(100, feature), { allowed: true, balance: 100 - cost });
    assert.deepEqual(spendCredits(cost, feature), { allowed: true, balance: 0 });
    assert.deepEqual(spendCredits(cost - 1, feature), { allowed: false, balance: cost - 1 });
  }
});

test('unknown features cannot spend credits', () => {
  assert.deepEqual(spendCredits(100, 'unknown'), { allowed: false, balance: 100 });
});

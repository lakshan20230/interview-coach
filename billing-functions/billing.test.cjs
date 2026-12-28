const test = require('node:test');
const assert = require('node:assert/strict');
const { planFor, entitlement, weekNumber, canConsume } = require('./billing.cjs');
test('period prices and invalid selections', () => {
  assert.equal(planFor('standard', 'monthly').price, 299);
  assert.equal(planFor('unknown', 'monthly'), null);
  assert.equal(planFor('basic', 'invalid'), null);
});
test('only current subscriptions receive paid allowances', () => {
  assert.equal(entitlement({ status: 'active', current_end: 200 }, 'basic', 'weekly', 100000).tier, 'basic');
  assert.equal(entitlement({ status: 'cancelled', current_end: 200 }, 'basic', 'weekly', 100000).tier, 'free');
  assert.equal(entitlement({ status: 'active', current_end: 90 }, 'basic', 'weekly', 100000).tier, 'free');
  assert.equal(entitlement({ status: 'authenticated', current_end: 200 }, 'basic', 'weekly', 100000).tier, 'free');
  assert.equal(entitlement({ status: 'cancelled' }, 'basic', 'weekly', 100000, 150000).tier, 'basic');
});
test('weekly limits and reset boundaries', () => {
  assert.equal(canConsume('free', 'voice', 0), false);
  assert.equal(canConsume('basic', 'voice', 2), true);
  assert.equal(canConsume('basic', 'voice', 3), false);
  assert.equal(weekNumber(0), weekNumber(86400000));
  assert.equal(weekNumber(4 * 86400000), weekNumber(0) + 1);
});

const plans = require('./plans.json');

function planFor(tier, period) {
  if (!['free', 'basic', 'standard', 'premium'].includes(tier)) return null;
  const plan = plans.tiers[tier];
  const index = plans.periods.indexOf(period);
  return plan && index >= 0 ? { ...plan, id: tier, period, price: plan.prices[index] } : null;
}

function entitlement(subscription, tier, period, now = Date.now(), paidThrough = 0) {
  const end = subscription?.status === 'cancelled' ? paidThrough : Number(subscription?.current_end || 0) * 1000;
  const usable = subscription && ['active', 'cancelled'].includes(subscription.status) && end > now;
  return usable && planFor(tier, period)
    ? { tier, period, status: subscription.status, endsAt: end }
    : { tier: 'free', period: '', status: subscription?.status || 'free', endsAt: 0 };
}

function weekNumber(now = Date.now()) {
  return Math.floor((now + 3 * 86400000) / (7 * 86400000));
}

function canConsume(tier, feature, used) {
  const limit = plans.tiers[tier]?.limits[feature];
  return Number.isInteger(limit) && Number.isInteger(used) && used >= 0 && used < limit;
}

module.exports = { planFor, entitlement, weekNumber, canConsume };

// Welcome credits are granted once per account. They do not reset weekly.
const WELCOME_CREDITS = 100;
const CREDIT_COSTS = Object.freeze({ mock: 5, voice: 20, jd: 10, ai: 10, guide: 10, followup: 2 });

function creditBalance(record) {
  if (!record) return WELCOME_CREDITS;
  return Number.isInteger(record.balance) && record.balance >= 0 ? record.balance : 0;
}

function spendCredits(balance, feature) {
  const cost = CREDIT_COSTS[feature];
  if (!Number.isInteger(balance) || !Number.isInteger(cost) || balance < cost)
    return { allowed: false, balance };
  return { allowed: true, balance: balance - cost };
}

module.exports = { WELCOME_CREDITS, CREDIT_COSTS, creditBalance, spendCredits };

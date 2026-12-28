const { onCall, HttpsError } = require('firebase-functions/v2/https');
const { initializeApp } = require('firebase-admin/app');
const { getFirestore } = require('firebase-admin/firestore');
const Razorpay = require('razorpay');
const plans = require('./plans.json');
const { planFor, entitlement, weekNumber, canConsume } = require('./billing.cjs');
const { creditBalance, spendCredits } = require('./credits.cjs');

initializeApp();
const db = getFirestore();
const options = { region: 'asia-south1' };
const planEnv = (tier, period) => 'RAZORPAY_PLAN_' + tier.toUpperCase() + '_' + period.toUpperCase();
function provider() {
  if (!process.env.RAZORPAY_KEY_ID || !process.env.RAZORPAY_KEY_SECRET)
    throw new HttpsError('failed-precondition', 'Payment setup is unavailable.');
  return new Razorpay({ key_id: process.env.RAZORPAY_KEY_ID, key_secret: process.env.RAZORPAY_KEY_SECRET });
}
function user(request) {
  if (!request.auth) throw new HttpsError('unauthenticated', 'Please sign in first.');
  return request.auth.uid;
}
function identify(planId) {
  for (const tier of ['basic', 'standard', 'premium'])
    for (const period of plans.periods)
      if (process.env[planEnv(tier, period)] && process.env[planEnv(tier, period)] === planId)
        return { tier, period };
  return null;
}
async function loadSubscription(uid) {
  const snap = await db.doc('coachBilling/' + uid).get();
  const id = snap.data()?.subscriptionId;
  if (!id) return { tier: 'free', period: '', status: 'free', endsAt: 0 };
  const sub = await provider().subscriptions.fetch(id);
  if (sub.notes?.coach_uid !== uid) throw new HttpsError('failed-precondition', 'Subscription unavailable.');
  const mapped = identify(sub.plan_id);
  const result = entitlement(sub, mapped?.tier, mapped?.period, Date.now(), snap.data()?.paidThrough || 0);
  return { ...result, cancelRequested: !!snap.data()?.cancelRequested,
    checkoutUrl: ['created', 'authenticated'].includes(sub.status) ? sub.short_url || '' : '' };
}
exports.getCoachBilling = onCall(options, async request => loadSubscription(user(request)));

exports.getCoachCredits = onCall(options, async request => {
  const ref = db.doc('coachCredits/' + user(request));
  return db.runTransaction(async tx => {
    const snap = await tx.get(ref);
    const balance = creditBalance(snap.exists ? snap.data() : null);
    if (!snap.exists) tx.set(ref, { balance });
    return { balance };
  });
});

exports.createCoachSubscription = onCall(options, async request => {
  const uid = user(request);
  const { tier, period } = request.data || {};
  const plan = planFor(tier, period);
  const id = process.env[planEnv(String(tier), String(period))];
  if (!plan || tier === 'free' || !id)
    throw new HttpsError('failed-precondition', 'This plan is not available yet.');
  const api = provider();
  const remote = await api.plans.fetch(id);
  if (remote.item?.amount !== plan.price * 100 || remote.item?.currency !== 'INR' ||
      remote.period !== { weekly: 'weekly', monthly: 'monthly', yearly: 'yearly' }[period] || remote.interval !== 1)
    throw new HttpsError('failed-precondition', 'Plan pricing is not ready.');
  const ref = db.doc('coachBilling/' + uid);
  const token = Date.now() + ':' + Math.random();
  const previous = await db.runTransaction(async tx => {
    const snap = await tx.get(ref);
    const data = snap.data() || {};
    if (data.leaseUntil > Date.now()) throw new HttpsError('aborted', 'Checkout is already starting.');
    tx.set(ref, { leaseToken: token, leaseUntil: Date.now() + 120000 }, { merge: true });
    return data.subscriptionId;
  });
  try {
    if (previous) {
      const existing = await api.subscriptions.fetch(previous);
      if (existing.notes?.coach_uid !== uid) throw new HttpsError('failed-precondition', 'Subscription unavailable.');
      const saved = (await ref.get()).data() || {};
      if (saved.paidThrough > Date.now())
        throw new HttpsError('failed-precondition', 'Your current paid cycle has not ended.');
      if (['created', 'authenticated'].includes(existing.status) && existing.plan_id === id && existing.short_url)
        return { checkoutUrl: existing.short_url };
      if (['created', 'authenticated', 'active', 'pending', 'halted', 'paused'].includes(existing.status))
        throw new HttpsError('failed-precondition', 'An existing subscription needs to finish or be cancelled first.');
    }
    const sub = await api.subscriptions.create({
      plan_id: id, total_count: { weekly: 52, monthly: 12, yearly: 5 }[period],
      customer_notify: 1, notes: { coach_uid: uid }
    });
    await ref.set({ subscriptionId: sub.id, paidThrough: 0, cancelRequested: false }, { merge: true });
    if (!sub.short_url) throw new HttpsError('unavailable', 'Checkout link is unavailable.');
    return { checkoutUrl: sub.short_url };
  } finally {
    await db.runTransaction(async tx => {
      const snap = await tx.get(ref);
      if (snap.data()?.leaseToken === token) tx.set(ref, { leaseUntil: 0, leaseToken: '' }, { merge: true });
    });
  }
});

exports.cancelCoachSubscription = onCall(options, async request => {
  const uid = user(request);
  const id = (await db.doc('coachBilling/' + uid).get()).data()?.subscriptionId;
  if (!id) throw new HttpsError('failed-precondition', 'No subscription found.');
  const api = provider();
  const sub = await api.subscriptions.fetch(id);
  if (sub.notes?.coach_uid !== uid) throw new HttpsError('failed-precondition', 'Subscription unavailable.');
  await api.subscriptions.cancel(id, ['active', 'authenticated'].includes(sub.status));
  await db.doc('coachBilling/' + uid).set({
    paidThrough: sub.status === 'active' ? Number(sub.current_end || 0) * 1000 : 0,
    cancelRequested: true
  }, { merge: true });
  return loadSubscription(uid);
});

exports.consumeCoachFeature = onCall(options, async request => {
  const uid = user(request);
  const feature = request.data?.feature;
  if (!['mock', 'voice', 'jd', 'ai', 'guide', 'followup'].includes(feature))
    throw new HttpsError('invalid-argument', 'Unknown feature.');
  const billing = await loadSubscription(uid);
  if (billing.tier === 'free') {
    const ref = db.doc('coachCredits/' + uid);
    return db.runTransaction(async tx => {
      const snap = await tx.get(ref);
      const result = spendCredits(creditBalance(snap.exists ? snap.data() : null), feature);
      if (!snap.exists || result.allowed) tx.set(ref, { balance: result.balance });
      return result;
    });
  }
  const week = weekNumber();
  const ref = db.doc('coachUsage/' + uid);
  return db.runTransaction(async tx => {
    const data = (await tx.get(ref)).data() || {};
    const counts = data.week === week ? (data.counts || {}) : {};
    const used = counts[feature] || 0;
    if (!canConsume(billing.tier, feature, used)) return { allowed: false };
    counts[feature] = used + 1;
    tx.set(ref, { week, counts });
    return { allowed: true };
  });
});

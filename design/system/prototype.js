/* =========================================================================
   Car Reminder · Interactive prototype (Direction A)
   In-memory only. Due dates, statuses and the oil estimate follow the spec.
   "Today" is simulated as 21 Dec 2026.
   ========================================================================= */
(function () {
  'use strict';
  const { esc, icon, ITEM_ICON } = window.UI;
  const root = document.getElementById('screen');
  if (!root) return;

  // ---------------------------------------------------------------- dates
  const DAY = 86400000;
  const D = (s) => { const [y, m, d] = s.split('-').map(Number); return Date.UTC(y, m - 1, d); };
  const TODAY = D('2026-12-21');
  const ISO = (t) => new Date(t).toISOString().slice(0, 10);
  const TODAY_ISO = ISO(TODAY);
  const addDays = (t, n) => t + n * DAY;
  const addMonths = (t, n) => { const x = new Date(t); const y = x.getUTCFullYear(), m = x.getUTCMonth() + n, day = x.getUTCDate(); const last = new Date(Date.UTC(y, m + 1, 0)).getUTCDate(); return Date.UTC(y, m, Math.min(day, last)); };
  const addYears = (t, n) => addMonths(t, 12 * n);
  const diff = (a, b) => Math.round((a - b) / DAY);
  const MON = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
  const MONTH = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
  const fDate = (t) => { const x = new Date(t); return `${x.getUTCDate()} ${MON[x.getUTCMonth()]} ${x.getUTCFullYear()}`; };
  const fDM = (t) => { const x = new Date(t); return `${x.getUTCDate()} ${MON[x.getUTCMonth()]}`; };
  const fKm = (n) => Math.round(n).toLocaleString('en-US');
  const num = (s) => { const v = String(s ?? '').replace(/[^\d]/g, ''); return v === '' ? null : Number(v); };
  const plural = (n, w) => `${n} ${w}${n === 1 ? '' : 's'}`;
  const ago = (t) => { const n = diff(TODAY, t); return n === 0 ? 'today' : n === 1 ? 'yesterday' : `${n} days ago`; };
  const approx = (days) => days <= 0 ? 'now' : days < 14 ? `~${plural(days, 'day')}` : days < 60 ? `~${plural(Math.round(days / 7), 'week')}` : `~${plural(Math.round(days / 30), 'month')}`;
  const nextMtv = (from) => { const y = new Date(from).getUTCFullYear(); const c = [D(`${y}-01-31`), D(`${y}-07-31`), D(`${y + 1}-01-31`)]; return ISO(c.find((t) => t >= from)); };

  // ---------------------------------------------------------------- domain
  const statusOf = (days) => days < 0 ? 'over' : days <= 14 ? 'soon' : 'ok';
  const chipOf = (days) => days < 0 ? `${plural(-days, 'day')} overdue` : days === 0 ? 'Today' : days === 1 ? 'Tomorrow' : `${days} days`;
  const RANK = { over: 0, soon: 1, ok: 2 };

  function currentKm(car) { return car.kmEntries.reduce((m, e) => Math.max(m, e.km), 0); }
  function lastEntry(car) { return car.kmEntries.slice().sort((a, b) => D(b.date) - D(a.date) || b.km - a.km)[0]; }

  function oilInfo(car) {
    const cur = currentKm(car);
    const used = cur - car.oilLastKm;
    const pct = Math.round((used / car.oilIntervalKm) * 100);
    const kmDue = car.oilLastKm + car.oilIntervalKm;
    const kmLeft = kmDue - cur;
    const last = lastEntry(car);
    const recent = car.kmEntries.filter((e) => D(e.date) >= addDays(D(last.date), -60)).sort((a, b) => D(a.date) - D(b.date));
    let avg = null;
    if (recent.length >= 2) {
      const span = diff(D(recent[recent.length - 1].date), D(recent[0].date));
      const driven = recent[recent.length - 1].km - recent[0].km;
      if (span > 0 && driven > 0) avg = driven / span;
    }
    const est = avg && kmLeft > 0 ? addDays(TODAY, Math.ceil(kmLeft / avg)) : null;
    const timeLimit = car.oilMonths ? addMonths(D(car.oilLastDate), car.oilMonths) : null;
    const due = [est, timeLimit].filter(Boolean).sort((a, b) => a - b)[0] ?? null;
    let status, chip, sub, days;
    if (kmLeft <= 0) {
      status = 'over'; chip = 'Km limit reached'; days = -1;
      sub = `${fKm(-kmLeft)} km past the ${fKm(kmDue)} km limit`;
    } else if (due != null) {
      days = diff(due, TODAY); status = statusOf(days); chip = chipOf(days);
      if (est && due === est) sub = `${approx(days)} · around ${fDM(est)}${new Date(est).getUTCFullYear() !== 2026 ? ' ' + new Date(est).getUTCFullYear() : ''}`;
      else if (!est) sub = `No estimate yet · due at ${fKm(kmDue)} km or by ${fDate(timeLimit)}`;
      else sub = `Time limit · by ${fDate(timeLimit)}`;
    } else {
      days = 9999; status = pct >= 100 ? 'over' : 'ok'; chip = `${fKm(kmLeft)} km left`;
      sub = `No estimate yet · due at ${fKm(kmDue)} km`;
    }
    const kmText = avg ? `${fKm(Math.max(used, 0))} / ${fKm(car.oilIntervalKm)} km since last change` : `${fKm(Math.max(used, 0))} / ${fKm(car.oilIntervalKm)} km · add another km entry to get a date estimate`;
    return { key: 'oil', kind: 'oil', title: 'Oil change', status, chip, sub, days, pct, kmText, kmDue, timeLimit, due };
  }

  function items(car) {
    const list = [];
    const mk = (key, kind, title, dueIso, action = 'Done') => {
      const due = D(dueIso), days = diff(due, TODAY), status = statusOf(days);
      const sub = status === 'over' ? `Was due ${fDate(due)}` : status === 'soon' ? fDate(due) : `${fDate(due)} · ${days} days`;
      list.push({ key, kind, title, due, days, status, chip: chipOf(days), sub, action });
    };
    mk('insurance', 'insurance', 'Insurance', car.insuranceEnd);
    if (car.kaskoEnd) mk('kasko', 'kasko', 'Kasko', car.kaskoEnd);
    mk('inspection', 'inspection', 'Vehicle inspection', car.inspectionNext);
    if (car.mtv) mk('mtv', 'mtv', `MTV (${new Date(D(car.mtvNext)).getUTCMonth() === 0 ? 'January' : 'July'})`, car.mtvNext, 'Paid');
    list.push(oilInfo(car));
    return list.sort((a, b) => RANK[a.status] - RANK[b.status] || a.days - b.days);
  }
  const mostUrgent = (car) => items(car)[0];
  const isStale = (car) => diff(TODAY, D(lastEntry(car).date)) > 14;

  // ---------------------------------------------------------------- scenarios
  const H = (type, date, km, note) => ({ id: Math.random().toString(36).slice(2), type, date, km: km ?? null, note: note ?? '' });
  const SCENARIOS = {
    mixed: { label: 'Mixed garage (3 cars)', notif: true, cars: () => [
      { id: 'fiat', plate: '34 ABC 123', name: 'Fiat Egea 2021', insuranceEnd: '2027-03-14', kaskoEnd: '2027-05-02', inspectionNext: '2027-08-20', inspectionYears: 2, oilIntervalKm: 10000, oilMonths: 12, oilLastKm: 84000, oilLastDate: '2026-09-01', mtv: true, mtvNext: '2027-01-31',
        kmEntries: [{ date: '2026-09-01', km: 84000 }, { date: '2026-11-21', km: 91900 }, { date: '2026-12-18', km: 93400 }],
        history: [H('oil', '2026-09-01', 84000, 'Shell Helix 5W-30 · Usta Garage · 2,450 TL'), H('mtv-jul', '2026-07-28', null, '1,870 TL'), H('insurance', '2026-03-12', null, 'Allianz · 8,900 TL'), H('kasko', '2026-05-01', null, 'Anadolu Sigorta'), H('inspection', '2025-08-19', 61200, 'TÜVTÜRK Kartal'), H('mtv-jan', '2026-01-25', null, '')] },
      { id: 'clio', plate: '06 KLM 482', name: 'Renault Clio 2019', insuranceEnd: '2027-06-10', kaskoEnd: null, inspectionNext: '2026-12-16', inspectionYears: 2, oilIntervalKm: 15000, oilMonths: null, oilLastKm: 60000, oilLastDate: '2026-06-01', mtv: true, mtvNext: '2027-01-31',
        kmEntries: [{ date: '2026-06-01', km: 60000 }, { date: '2026-11-30', km: 67500 }, { date: '2026-12-15', km: 68200 }],
        history: [H('oil', '2026-06-01', 60000, 'Castrol · 2,100 TL')] },
      { id: 'corolla', plate: '35 RTY 77', name: 'Toyota Corolla 2023', insuranceEnd: '2027-02-23', kaskoEnd: '2027-04-01', inspectionNext: '2028-05-10', inspectionYears: 2, oilIntervalKm: 15000, oilMonths: 12, oilLastKm: 20000, oilLastDate: '2026-10-10', mtv: false, mtvNext: '2027-01-31',
        kmEntries: [{ date: '2026-10-10', km: 20000 }, { date: '2026-11-10', km: 22600 }, { date: '2026-12-10', km: 24000 }],
        history: [] },
    ] },
    allgood: { label: 'All good (1 car)', notif: true, cars: () => [
      { id: 'i20', plate: '41 KCL 305', name: 'Hyundai i20 2022', insuranceEnd: '2027-07-01', kaskoEnd: '2027-07-01', inspectionNext: '2028-03-15', inspectionYears: 2, oilIntervalKm: 10000, oilMonths: 12, oilLastKm: 50000, oilLastDate: '2026-11-01', mtv: true, mtvNext: '2027-01-31',
        kmEntries: [{ date: '2026-11-01', km: 50000 }, { date: '2026-12-15', km: 51200 }], history: [H('oil', '2026-11-01', 50000, '')] },
    ] },
    attention: { label: 'Needs attention', notif: true, cars: () => [
      { id: 'golf', plate: '16 BRS 901', name: 'VW Golf 2018', insuranceEnd: '2026-12-10', kaskoEnd: '2026-12-28', inspectionNext: '2026-12-21', inspectionYears: 2, oilIntervalKm: 10000, oilMonths: 12, oilLastKm: 120000, oilLastDate: '2026-03-01', mtv: true, mtvNext: '2027-01-31',
        kmEntries: [{ date: '2026-03-01', km: 120000 }, { date: '2026-11-20', km: 129600 }, { date: '2026-12-17', km: 130250 }], history: [] },
    ] },
    stale: { label: 'Stale km · no oil estimate', notif: true, cars: () => [
      { id: 'megane', plate: '35 IZM 482', name: 'Renault Megane 2020', insuranceEnd: '2027-04-20', kaskoEnd: null, inspectionNext: '2027-11-02', inspectionYears: 2, oilIntervalKm: 10000, oilMonths: 12, oilLastKm: 70000, oilLastDate: '2026-07-15', mtv: true, mtvNext: '2027-01-31',
        kmEntries: [{ date: '2026-12-01', km: 74000 }], history: [] },
    ] },
    minimal: { label: 'No kasko · MTV off', notif: false, cars: () => [
      { id: 'sandero', plate: '06 ANK 77', name: 'Dacia Sandero 2017', insuranceEnd: '2027-05-05', kaskoEnd: null, inspectionNext: '2027-02-02', inspectionYears: 2, oilIntervalKm: 7500, oilMonths: null, oilLastKm: 140000, oilLastDate: '2026-10-01', mtv: false, mtvNext: '2027-01-31',
        kmEntries: [{ date: '2026-10-01', km: 140000 }, { date: '2026-11-15', km: 142000 }, { date: '2026-12-14', km: 143000 }], history: [] },
    ] },
    empty: { label: 'First launch (no cars)', notif: null, cars: () => [] },
  };

  // ---------------------------------------------------------------- state
  const S = {
    platform: 'ios', scenario: 'mixed', cars: [], nav: [{ s: 'list' }], overlay: null, snack: null,
    notif: true, histFilter: 'all', settings: { lang: 'device', time: '10:00' }, pendingRationale: false,
  };
  let snackTimer = null;
  const top = () => S.nav[S.nav.length - 1];
  const carById = (id) => S.cars.find((c) => c.id === id);
  const curCar = () => carById(top().carId) || S.cars[0];

  function loadScenario(key) {
    const sc = SCENARIOS[key];
    S.scenario = key; S.cars = sc.cars(); S.notif = sc.notif; S.nav = [{ s: 'list' }]; S.overlay = null; S.snack = null; S.histFilter = 'all';
    render();
  }
  function go(entry) { S.nav.push(entry); S.overlay = null; render(true); }
  function back() { if (S.nav.length > 1) S.nav.pop(); S.overlay = null; render(true); }
  function snack(text, undo) {
    clearTimeout(snackTimer); S.snack = { text, undo };
    snackTimer = setTimeout(() => { S.snack = null; render(); }, 4500);
  }
  const snapshot = () => JSON.stringify(S.cars);

  // ---------------------------------------------------------------- chrome
  function statusBar() {
    return S.platform === 'ios'
      ? `<div class="sb ios"><span>9:41</span><span class="icons"><svg width="18" height="12" viewBox="0 0 18 12" aria-hidden="true"><rect x="0" y="8" width="3" height="4" rx="1" fill="currentColor"/><rect x="5" y="5" width="3" height="7" rx="1" fill="currentColor"/><rect x="10" y="2" width="3" height="10" rx="1" fill="currentColor"/><rect x="15" y="0" width="3" height="12" rx="1" fill="currentColor"/></svg><svg width="26" height="12" viewBox="0 0 26 12" aria-hidden="true"><rect x="0.5" y="0.5" width="22" height="11" rx="3" fill="none" stroke="currentColor" opacity="0.5"/><rect x="2" y="2" width="17" height="8" rx="2" fill="currentColor"/><rect x="24" y="4" width="2" height="4" rx="1" fill="currentColor" opacity="0.5"/></svg></span></div>`
      : `<div class="sb android"><span>10:00</span><span class="icons"><svg width="14" height="14" viewBox="0 0 14 14" aria-hidden="true"><path d="M14 0v14H0z" fill="currentColor"/></svg><svg width="9" height="14" viewBox="0 0 9 14" aria-hidden="true"><rect x="0" y="1" width="9" height="13" rx="1.5" fill="currentColor"/><rect x="3" y="0" width="3" height="2" fill="currentColor"/></svg></span></div>`;
  }
  const homeBar = (overlay) => `<div class="hb ${S.platform}${overlay ? ' overlay' : ''}"><span></span></div>`;

  // ---------------------------------------------------------------- screens
  function screenList() {
    if (!S.cars.length) {
      return `<div class="appbar-large"><h2>My cars</h2><button class="icon-btn sl" data-act="settings" aria-label="Settings">${icon('gear')}</button></div>
        <div class="scroll" style="display: flex; flex-direction: column; justify-content: center; padding-bottom: 80px">
          <div class="empty"><div class="art">${icon('car')}</div><h3>Add your first car</h3><p>Track insurance, kasko, vehicle inspection, oil change and MTV in one place. Everything stays on this phone.</p>
          <button class="btn btn-filled btn-lg sl" data-act="add-car">${icon('plus')}Add car</button></div>
        </div>`;
    }
    const cars = S.cars.slice().sort((a, b) => { const x = mostUrgent(a), y = mostUrgent(b); return RANK[x.status] - RANK[y.status] || x.days - y.days; });
    const counts = { over: 0, soon: 0 };
    S.cars.forEach((c) => items(c).forEach((i) => { if (i.status !== 'ok') counts[i.status]++; }));
    const summary = [plural(S.cars.length, 'car'), counts.over ? `${counts.over} overdue` : '', counts.soon ? `${counts.soon} due soon` : ''].filter(Boolean).join(' · ');
    return `<div class="appbar-large"><h2>My cars</h2><button class="icon-btn sl" data-act="settings" aria-label="Settings">${icon('gear')}</button></div>
      <div class="scroll" style="padding: 0 16px 96px; display: flex; flex-direction: column; gap: 12px">
        <p class="t-body-m" style="margin: 0 0 4px; color: var(--on-surface-variant)">${esc(summary)}</p>
        ${S.notif === false ? `<div class="banner">${icon('bell')}<div class="body"><span><b>Reminders are off.</b> Turn on notifications to hear about due dates 14, 7 and 3 days ahead.</span><div class="acts"><button class="btn btn-tonal sl" data-act="rationale">Turn on</button></div></div></div>` : ''}
        ${cars.map((c) => { const u = mostUrgent(c); return window.UI.carCard({ plate: c.plate, name: c.name, status: u.status, kind: u.kind, title: u.title, sub: u.sub, chip: u.chip, nudge: isStale(c) ? `Km last updated ${ago(D(lastEntry(c).date))}` : '', attrs: `data-act="open-car" data-id="${c.id}"` }); }).join('')}
      </div>
      <button class="fab sl proto-fab" data-act="add-car" style="bottom: ${S.platform === 'ios' ? 50 : 40}px">${icon('plus')}Add car</button>`;
  }

  function screenDetail() {
    const car = curCar(); if (!car) return screenList();
    const its = items(car), oil = its.find((i) => i.key === 'oil'), rest = its.filter((i) => i.key !== 'oil');
    const le = lastEntry(car), stale = isStale(car);
    return `<div class="appbar">
        <button class="icon-btn sl" data-act="back" aria-label="Back" style="color: var(--on-surface)">${icon('arrowback')}</button>
        <div class="ttl"><b class="mono">${esc(car.plate)}</b><span>${esc(car.name)}</span></div>
        <button class="icon-btn sl" data-act="history" aria-label="History">${icon('history')}</button>
        <button class="icon-btn sl" data-act="edit-car" aria-label="Edit car">${icon('edit')}</button>
      </div>
      <div class="scroll" style="padding: 4px 16px 24px; display: flex; flex-direction: column; gap: 10px">
        <div class="card km-card ${stale ? '' : 'tonal'}" style="${stale ? 'background: var(--status-soon-container); border-color: transparent; color: var(--status-soon-on)' : ''}">
          <div style="flex: 1; display: flex; flex-direction: column; gap: 2px"><span class="t-overline">Current km</span><span class="val">${fKm(currentKm(car))} km</span><span class="t-body-s">${stale ? `Last updated ${ago(D(le.date))}. What's your km now?` : `Updated ${ago(D(le.date))}`}</span></div>
          <button class="btn btn-filled sl" data-act="km">Update km</button>
        </div>
        ${window.UI.oilCard({ status: oil.status, sub: oil.sub, pct: oil.pct, kmText: oil.kmText, chip: oil.chip, attrs: 'data-act="mark" data-key="oil"' })}
        <div class="card">${rest.map((i) => window.UI.itemRow({ kind: i.kind, status: i.status, title: i.title, sub: i.sub, chip: i.chip, action: i.action, attrs: `data-act="mark" data-key="${i.key}"` })).join('')}</div>
        ${!car.kaskoEnd ? `<p class="t-body-s" style="margin: 0 4px; color: var(--on-surface-variant)">No kasko set. Add a kasko end date in Edit car to track it.</p>` : ''}
        ${!car.mtv ? `<p class="t-body-s" style="margin: 0 4px; color: var(--on-surface-variant)">MTV tracking is off for this car.</p>` : ''}
        <button class="btn btn-outlined btn-lg btn-block sl" data-act="history">${icon('history')}View history</button>
      </div>`;
  }

  // ---- Add / edit form
  function blankForm() {
    return { plate: '', name: '', insuranceEnd: '', kaskoOn: false, kaskoEnd: '', inspectionNext: '', inspectionYears: 2, oilIntervalKm: '10,000', oilMonths: '12', oilLastKm: '', oilLastDate: TODAY_ISO, currentKm: '', mtv: true };
  }
  function formFromCar(c) {
    return { plate: c.plate, name: c.name, insuranceEnd: c.insuranceEnd, kaskoOn: !!c.kaskoEnd, kaskoEnd: c.kaskoEnd || '', inspectionNext: c.inspectionNext, inspectionYears: c.inspectionYears, oilIntervalKm: fKm(c.oilIntervalKm), oilMonths: c.oilMonths ? String(c.oilMonths) : '', oilLastKm: fKm(c.oilLastKm), oilLastDate: c.oilLastDate, currentKm: fKm(currentKm(c)), mtv: c.mtv };
  }
  const normPlate = (p) => p.toLocaleUpperCase('tr-TR').replace(/\s+/g, '').replace(/^(\d{2})([A-ZÇĞİÖŞÜ]{1,3})(\d{2,5})$/, '$1 $2 $3');
  function validate(v, editingCar) {
    const e = {};
    const plate = normPlate(v.plate || '');
    if (!v.plate.trim()) e.plate = 'Enter the plate';
    else if (!/^(0[1-9]|[1-7]\d|8[01]) [A-ZÇĞİÖŞÜ]{1,3} \d{2,5}$/.test(plate)) e.plate = 'Enter a plate like 34 ABC 123';
    else if (S.cars.some((c) => c.plate === plate && (!editingCar || c.id !== editingCar.id))) e.plate = 'You already added a car with this plate';
    if (!v.name.trim()) e.name = 'Enter a name or model';
    if (!v.insuranceEnd) e.insuranceEnd = 'Pick the insurance end date';
    if (v.kaskoOn && !v.kaskoEnd) e.kaskoEnd = 'Pick the kasko end date, or turn kasko off';
    if (!v.inspectionNext) e.inspectionNext = 'Pick the next inspection date';
    const iv = num(v.oilIntervalKm);
    if (iv == null) e.oilIntervalKm = 'Enter the interval, e.g. 10,000';
    else if (iv < 1000 || iv > 50000) e.oilIntervalKm = 'Use a value between 1,000 and 50,000 km';
    const mo = num(v.oilMonths);
    if (v.oilMonths && (mo < 1 || mo > 36)) e.oilMonths = 'Use 1 to 36 months, or leave empty';
    const lk = num(v.oilLastKm);
    if (lk == null) e.oilLastKm = 'Enter the km at your last oil change';
    if (!v.oilLastDate) e.oilLastDate = 'Pick the date of the last oil change';
    else if (D(v.oilLastDate) > TODAY) e.oilLastDate = "This date can't be in the future";
    const ck = num(v.currentKm);
    if (ck == null) e.currentKm = 'Enter the current km';
    else if (lk != null && ck < lk) e.currentKm = "Can't be lower than the km at the last oil change";
    else if (editingCar && ck < currentKm(editingCar)) e.currentKm = `Can't be lower than your last entry (${fKm(currentKm(editingCar))} km)`;
    return e;
  }

  function field({ id, label, req, type = 'text', value = '', placeholder = '', suffix = '', help = '', err, inputmode = '' }) {
    return `<div class="field ${err ? 'is-error' : ''}">
      <label for="pf-${id}">${esc(label)}${req ? ' <span class="req" aria-hidden="true">*</span>' : ''}</label>
      <div class="box"><input id="pf-${id}" data-field="${id}" type="${type}" value="${esc(value)}" placeholder="${esc(placeholder)}" ${inputmode ? `inputmode="${inputmode}"` : ''} ${req ? 'aria-required="true"' : ''} ${err ? `aria-invalid="true" aria-describedby="pf-${id}-h"` : ''}>${suffix ? `<span class="suffix">${esc(suffix)}</span>` : ''}${err ? `<span class="trail">${icon('alert', 'ic-20')}</span>` : ''}</div>
      ${err || help ? `<span class="help" id="pf-${id}-h">${esc(err || help)}</span>` : ''}
    </div>`;
  }
  function swRow(id, title, sub, on) {
    return `<div class="toggle-row"><div class="txt"><b id="pf-${id}-l">${esc(title)}</b><span>${esc(sub)}</span></div><label class="switch"><input type="checkbox" data-toggle="${id}" ${on ? 'checked' : ''} aria-labelledby="pf-${id}-l"><span class="track"></span><span class="thumb"></span></label></div>`;
  }

  function screenForm() {
    const t = top(), v = t.values, e = t.submitted ? t.errors : {};
    const editing = t.mode === 'edit';
    const nErr = Object.keys(e).length;
    return `<div class="appbar">
        <button class="icon-btn sl" data-act="back" aria-label="Close" style="color: var(--on-surface)">${icon('close')}</button>
        <div class="ttl"><b>${editing ? 'Edit car' : 'Add car'}</b></div>
        <button class="btn btn-text sl" data-act="save-car" style="margin-right: 4px">Save</button>
      </div>
      <div class="scroll" style="padding: 0 16px 24px; display: flex; flex-direction: column; gap: 8px">
        ${nErr ? `<div class="banner over" role="alert">${icon('alert')}<div class="body"><span><b>Check ${plural(nErr, 'field')}.</b> Fix the fields marked in red to save.</span></div></div>` : ''}
        <div class="sec-h">Car</div>
        <div class="card form-group">
          ${field({ id: 'plate', label: 'Plate', req: true, value: v.plate, placeholder: '34 ABC 123', err: e.plate })}
          ${field({ id: 'name', label: 'Name or model', req: true, value: v.name, placeholder: 'Fiat Egea 2021', err: e.name })}
        </div>
        <div class="sec-h">Insurance & kasko</div>
        <div class="card form-group">
          ${field({ id: 'insuranceEnd', label: 'Insurance end date', req: true, type: 'date', value: v.insuranceEnd, err: e.insuranceEnd })}
          ${swRow('kaskoOn', 'I have kasko', 'Optional. Tracked as its own item', v.kaskoOn)}
          ${v.kaskoOn ? field({ id: 'kaskoEnd', label: 'Kasko end date', req: true, type: 'date', value: v.kaskoEnd, err: e.kaskoEnd }) : ''}
        </div>
        <div class="sec-h">Vehicle inspection</div>
        <div class="card form-group">
          ${field({ id: 'inspectionNext', label: 'Next vehicle inspection date', req: true, type: 'date', value: v.inspectionNext, err: e.inspectionNext })}
          <div class="field"><span class="label" id="pf-iv-l">Inspection interval <span class="req" aria-hidden="true">*</span></span>
            <div class="seg block" role="group" aria-labelledby="pf-iv-l">
              <button type="button" data-act="iv" data-v="1" aria-pressed="${v.inspectionYears === 1}">${v.inspectionYears === 1 ? icon('check') : ''}1 year</button>
              <button type="button" data-act="iv" data-v="2" aria-pressed="${v.inspectionYears === 2}">${v.inspectionYears === 2 ? icon('check') : ''}2 years</button>
            </div></div>
        </div>
        <div class="sec-h">Oil change</div>
        <div class="card form-group">
          <div style="display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px">
            ${field({ id: 'oilIntervalKm', label: 'Interval', req: true, value: v.oilIntervalKm, suffix: 'km', inputmode: 'numeric', err: e.oilIntervalKm })}
            ${field({ id: 'oilMonths', label: 'Time limit', value: v.oilMonths, suffix: 'mo', placeholder: '12', inputmode: 'numeric', err: e.oilMonths, help: 'Optional' })}
          </div>
          ${field({ id: 'oilLastKm', label: 'Km at last oil change', req: true, value: v.oilLastKm, suffix: 'km', placeholder: '84,000', inputmode: 'numeric', err: e.oilLastKm })}
          ${field({ id: 'oilLastDate', label: 'Date of last oil change', req: true, type: 'date', value: v.oilLastDate, err: e.oilLastDate, help: 'Defaults to today' })}
        </div>
        <div class="sec-h">Km</div>
        <div class="card form-group">
          ${field({ id: 'currentKm', label: 'Current km', req: true, value: v.currentKm, suffix: 'km', placeholder: '89,400', inputmode: 'numeric', err: e.currentKm, help: editing ? 'Saving a higher value adds a km entry for today' : 'Saved as your first km entry' })}
        </div>
        <div class="sec-h">MTV</div>
        <div class="card form-group">
          ${swRow('mtv', 'Track MTV', v.mtv ? `Next payment: ${fDate(D(nextMtv(TODAY)))}. Two payments a year, 31 January and 31 July` : 'No MTV reminders for this car', v.mtv)}
        </div>
        <div style="display: flex; flex-direction: column; gap: 10px; margin-top: 12px">
          <button class="btn btn-filled btn-lg btn-block sl" data-act="save-car">${editing ? 'Save changes' : 'Save car'}</button>
          ${editing ? `<button class="btn btn-danger-outlined btn-lg btn-block sl" data-act="ask-delete-car">${icon('trash')}Delete car</button>` : ''}
        </div>
      </div>`;
  }

  // ---- History
  const TYPE_LABEL = { insurance: 'Insurance', kasko: 'Kasko', inspection: 'Vehicle inspection', oil: 'Oil change', 'mtv-jan': 'MTV (January)', 'mtv-jul': 'MTV (July)' };
  const TYPE_KIND = (t) => (t.startsWith('mtv') ? 'mtv' : t);
  function screenHistory() {
    const car = curCar();
    const f = S.histFilter;
    const filters = [['all', 'All'], ['insurance', 'Insurance'], ['kasko', 'Kasko'], ['inspection', 'Vehicle inspection'], ['oil', 'Oil change'], ['mtv', 'MTV']];
    const hasKasko = !!car.kaskoEnd || car.history.some((h) => h.type === 'kasko');
    const recs = car.history.filter((h) => f === 'all' || TYPE_KIND(h.type) === f).sort((a, b) => D(b.date) - D(a.date));
    let body;
    if (!car.history.length) body = `<div class="empty" style="margin-top: 40px"><div class="art" style="background: var(--surface-container-high); color: var(--on-surface-variant)">${icon('history')}</div><h3>No history yet</h3><p>Every time you mark something done, it's saved here with its date, km and note.</p></div>`;
    else if (!recs.length) body = `<div class="empty" style="margin-top: 40px"><div class="art" style="background: var(--surface-container-high); color: var(--on-surface-variant)">${icon(ITEM_ICON[f] || 'history')}</div><h3>No ${esc(filters.find((x) => x[0] === f)[1])} records</h3><p>Nothing matches this filter yet.</p><button class="btn btn-text sl" data-act="filter" data-f="all">Show all</button></div>`;
    else {
      let month = '', out = '';
      recs.forEach((h) => {
        const x = new Date(D(h.date)), m = `${MONTH[x.getUTCMonth()]} ${x.getUTCFullYear()}`;
        if (m !== month) { if (out) out += '</div>'; out += `<div class="hist-month">${m}</div><div class="card">`; month = m; }
        out += window.UI.histItem({ kind: TYPE_KIND(h.type), title: TYPE_LABEL[h.type], meta: fDate(D(h.date)) + (h.km ? ` · ${fKm(h.km)} km` : ''), note: h.note, attrs: `data-act="edit-rec" data-id="${h.id}"` });
      });
      body = out + '</div>';
    }
    return `<div class="appbar">
        <button class="icon-btn sl" data-act="back" aria-label="Back" style="color: var(--on-surface)">${icon('arrowback')}</button>
        <div class="ttl"><b>History</b><span>${esc(car.plate)} · ${esc(car.name)}</span></div>
      </div>
      <div class="chip-row" style="padding: 4px 16px 8px; flex-shrink: 0" role="group" aria-label="Filter by type">
        ${filters.map(([k, l]) => `<button class="chip sl ${f === k ? 'selected' : ''}" data-act="filter" data-f="${k}" aria-pressed="${f === k}" ${k === 'kasko' && !hasKasko ? 'disabled' : ''}>${f === k ? icon('check') : ''}${l}</button>`).join('')}
      </div>
      <div class="scroll" style="padding: 0 16px 24px">${body}</div>`;
  }

  // ---- Settings
  function screenSettings() {
    const st = S.settings;
    const langName = { device: 'Device (English)', tr: 'Türkçe', en: 'English' }[st.lang];
    return `<div class="appbar">
        <button class="icon-btn sl" data-act="back" aria-label="Back" style="color: var(--on-surface)">${icon('arrowback')}</button>
        <div class="ttl"><b>Settings</b></div>
      </div>
      <div class="scroll" style="padding: 0 16px 24px; display: flex; flex-direction: column; gap: 8px">
        <div class="sec-h">Language</div>
        <div class="card form-group">
          <div class="seg block" role="group" aria-label="Language">
            ${[['device', 'Device'], ['tr', 'Türkçe'], ['en', 'English']].map(([k, l]) => `<button type="button" data-act="lang" data-v="${k}" aria-pressed="${st.lang === k}">${st.lang === k ? icon('check') : ''}${l}</button>`).join('')}
          </div>
          <span class="t-body-s" style="color: var(--on-surface-variant)">Now showing: ${langName}. Dates and numbers follow the language: ${st.lang === 'tr' ? '9.400 km · 14 Mart 2027' : '9,400 km · 14 Mar 2027'}.</span>
        </div>
        <div class="sec-h">Reminders</div>
        <div class="card">
          <div class="set-row"><svg class="ic" aria-hidden="true"><use href="#i-bell"/></svg><span class="txt"><b>Notifications</b><span>${S.notif ? 'Allowed' : S.notif === false ? 'Off. Reminders will not fire' : 'Not asked yet'}</span></span>${S.notif ? `<span class="status ok">On</span>` : `<button class="btn btn-tonal sl" data-act="rationale">Turn on</button>`}</div>
          <div class="set-row"><svg class="ic" aria-hidden="true"><use href="#i-clock"/></svg><span class="txt"><b><label for="pf-time">Notification time</label></b><span>Reminders fire at this time</span></span><input id="pf-time" type="time" data-setting="time" value="${st.time}" style="font: 400 15px var(--font-sans); color: var(--on-surface); background: var(--surface-container); border: 0; border-radius: 8px; padding: 8px 10px"></div>
          <div class="set-row"><svg class="ic" aria-hidden="true"><use href="#i-cal"/></svg><span class="txt"><b>Schedule</b><span>14, 7 and 3 days before each due date · oil alert at 90% of the interval · km prompt every 14 days</span></span></div>
        </div>
        <div class="sec-h">About</div>
        <div class="card">
          <div class="set-row"><svg class="ic" aria-hidden="true"><use href="#i-info"/></svg><span class="txt"><b>Car Reminder</b><span>Version 1.0.0 · All data stays on this phone. No account, no sync</span></span></div>
        </div>
      </div>`;
  }

  // ---------------------------------------------------------------- overlays
  function nextDuePreview(car, key, dateIso, km) {
    const dt = dateIso ? D(dateIso) : TODAY;
    if (key === 'insurance') return `Next due: <b>${fDate(addYears(D(car.insuranceEnd), 1))}</b>`;
    if (key === 'kasko') return `Next due: <b>${fDate(addYears(D(car.kaskoEnd), 1))}</b>`;
    if (key === 'inspection') return `Next inspection: <b>${fDate(addYears(dt, car.inspectionYears))}</b> (every ${plural(car.inspectionYears, 'year')})`;
    if (key === 'mtv') return `Next payment: <b>${fDate(addMonths(D(car.mtvNext), 6))}</b>`;
    const k = (km ?? currentKm(car)) + car.oilIntervalKm;
    return `Next oil change at <b>${fKm(k)} km</b>${car.oilMonths ? ` or by <b>${fDate(addMonths(dt, car.oilMonths))}</b>, whichever comes first` : ''}.`;
  }

  function overlayHtml() {
    const o = S.overlay; if (!o) return '';
    const car = carById(o.carId);
    if (o.type === 'mark') {
      const it = items(car).find((i) => i.key === o.key);
      const isMtv = o.key === 'mtv', isOil = o.key === 'oil';
      const e = o.errors || {};
      const verb = isMtv ? 'paid' : 'done';
      return `<div class="scrim" data-act="close"></div>
        <div class="sheet" role="dialog" aria-modal="true" aria-labelledby="sh-t">
          <div class="handle"><span></span></div>
          <div class="s-head"><span class="item-ic lg ${it.status}">${icon(ITEM_ICON[it.kind])}</span><div><h3 id="sh-t">Mark ${esc(isMtv ? it.title : it.title.toLowerCase())} ${verb}</h3><p>${esc(car.plate)} · ${esc(car.name)}</p></div></div>
          ${field({ id: 'm-date', label: isMtv ? 'Paid on' : 'Done date', type: 'date', value: o.date, err: e.date })}
          ${field({ id: 'm-km', label: isOil ? 'Km at oil change' : 'Km (optional)', value: o.km, suffix: 'km', inputmode: 'numeric', placeholder: fKm(currentKm(car)), err: e.km, help: isOil ? 'Defaults to your current km' : '' })}
          <div class="field"><label for="pf-m-note">Note (optional)</label><div class="box area"><textarea id="pf-m-note" data-field="m-note" rows="2" placeholder="${isOil ? 'Garage, oil brand, cost…' : isMtv ? 'Amount paid…' : 'Company, garage, cost…'}">${esc(o.note)}</textarea></div></div>
          <div class="info">${icon('info')}<span>${nextDuePreview(car, o.key, o.date, num(o.km))}</span></div>
          <div class="s-acts" style="padding-bottom: ${S.platform === 'ios' ? 42 : 32}px"><button class="btn btn-text sl" data-act="close">Cancel</button><button class="btn btn-filled sl" data-act="save-mark">${isMtv ? 'Mark paid' : 'Save'}</button></div>
        </div>${homeBar(true)}`;
    }
    if (o.type === 'km') {
      const le = lastEntry(car);
      return `<div class="scrim" data-act="close"></div>
        <div class="sheet" role="dialog" aria-modal="true" aria-labelledby="sh-t">
          <div class="handle"><span></span></div>
          <div class="s-head"><span class="item-ic lg" style="background: var(--secondary-container); color: var(--primary)">${icon('gauge')}</span><div><h3 id="sh-t">Update km</h3><p>${esc(car.plate)} · ${esc(car.name)}</p></div></div>
          ${field({ id: 'k-km', label: 'Current km', value: o.km, suffix: 'km', inputmode: 'numeric', placeholder: fKm(currentKm(car)), err: o.error, help: `Last entry: ${fKm(le.km)} km on ${fDate(D(le.date))}` })}
          <div class="s-acts" style="padding-bottom: ${S.platform === 'ios' ? 42 : 32}px"><button class="btn btn-text sl" data-act="close">Cancel</button><button class="btn btn-filled sl" data-act="save-km">Save</button></div>
        </div>${homeBar(true)}`;
    }
    if (o.type === 'rec') {
      const e = o.errors || {};
      return `<div class="scrim" data-act="close"></div>
        <div class="sheet" role="dialog" aria-modal="true" aria-labelledby="sh-t">
          <div class="handle"><span></span></div>
          <div class="s-head"><span class="item-ic lg ok">${icon(ITEM_ICON[TYPE_KIND(o.recType)])}</span><div><h3 id="sh-t">Edit record</h3><p>${esc(TYPE_LABEL[o.recType])} · ${esc(car.plate)}</p></div></div>
          ${field({ id: 'r-date', label: 'Date', type: 'date', value: o.date, err: e.date })}
          ${field({ id: 'r-km', label: o.recType === 'oil' ? 'Km' : 'Km (optional)', value: o.km, suffix: 'km', inputmode: 'numeric', err: e.km })}
          <div class="field"><label for="pf-r-note">Note (optional)</label><div class="box area"><textarea id="pf-r-note" data-field="r-note" rows="2">${esc(o.note)}</textarea></div></div>
          <p class="t-body-s" style="margin: 0; color: var(--on-surface-variant)">Editing or deleting a record doesn't change due dates. To fix a due date, edit the car.</p>
          <div class="s-acts" style="justify-content: space-between; padding-bottom: ${S.platform === 'ios' ? 42 : 32}px"><button class="btn btn-danger-text sl" data-act="del-rec">${icon('trash')}Delete</button><span style="display: flex; gap: 8px"><button class="btn btn-text sl" data-act="close">Cancel</button><button class="btn btn-filled sl" data-act="save-rec">Save</button></span></div>
        </div>${homeBar(true)}`;
    }
    if (o.type === 'delete-car') {
      return `<div class="scrim" data-act="close"></div><div class="dialog-wrap" style="pointer-events: none"><div class="dialog" role="alertdialog" aria-modal="true" aria-labelledby="dl-t" style="pointer-events: auto">
        ${icon('trash', 'd-ic danger')}<h3 id="dl-t">Delete this car?</h3><p>${esc(car.plate)} · ${esc(car.name)} and ${plural(car.history.length, 'history record')} will be removed from this phone. This can't be undone.</p>
        <div class="d-acts"><button class="btn btn-text sl" data-act="close">Cancel</button><button class="btn btn-danger-text sl" data-act="delete-car">Delete</button></div></div></div>`;
    }
    if (o.type === 'rationale') {
      return `<div class="scrim"></div><div class="dialog-wrap"><div class="dialog" role="alertdialog" aria-modal="true" aria-labelledby="dl-t">
        ${icon('bell', 'd-ic')}<h3 id="dl-t">Get reminders?</h3><p>We'll remind you 14, 7 and 3 days before each due date, at ${S.settings.time}. Nothing leaves your phone.</p>
        <div class="d-acts"><button class="btn btn-text sl" data-act="notif-later">Not now</button><button class="btn btn-text sl" data-act="os-prompt">Continue</button></div></div></div>`;
    }
    if (o.type === 'os') {
      if (S.platform === 'ios') return `<div class="scrim" style="background: rgba(0,0,0,0.3)"></div><div class="dialog-wrap"><div class="ios-alert" role="alertdialog" aria-modal="true"><div class="a-body"><b>“Car Reminder” Would Like to Send You Notifications</b><span>Notifications may include alerts, sounds and icon badges. These can be configured in Settings.</span></div><div class="a-acts"><button data-act="notif-deny">Don't Allow</button><button data-act="notif-allow">Allow</button></div></div></div>`;
      return `<div class="scrim" style="background: rgba(0,0,0,0.4)"></div><div class="dialog-wrap"><div class="dialog" role="alertdialog" aria-modal="true" style="background: #ECEEF2; color: #1B1F24">${icon('bell', 'd-ic')}<p style="color: #1B1F24; text-align: center; font-size: 16px; line-height: 24px">Allow <b>Car Reminder</b> to send you notifications?</p><div style="display: flex; flex-direction: column; gap: 8px"><button class="btn btn-filled btn-block sl" data-act="notif-allow" style="background: #0B57D0; color: #fff">Allow</button><button class="btn btn-outlined btn-block sl" data-act="notif-deny" style="color: #0B57D0">Don't allow</button></div></div></div>`;
    }
    return '';
  }

  // ---------------------------------------------------------------- render
  let lastKey = '';
  function render(resetScroll) {
    const sc = root.querySelector('.scroll');
    const prevScroll = sc ? sc.scrollTop : 0;
    const t = top();
    const key = t.s + (t.carId || '') + (t.mode || '');
    let body = '';
    if (t.s === 'list') body = screenList();
    else if (t.s === 'detail') body = screenDetail();
    else if (t.s === 'form') body = screenForm();
    else if (t.s === 'history') body = screenHistory();
    else if (t.s === 'settings') body = screenSettings();
    const snackBottom = t.s === 'list' && S.cars.length ? (S.platform === 'ios' ? 118 : 108) : (S.platform === 'ios' ? 46 : 36);
    root.innerHTML = `<div class="island ${S.platform}"></div>${statusBar()}${body}${homeBar(false)}${overlayHtml()}
      ${S.snack ? `<div class="snackbar-host" style="bottom: ${snackBottom}px" role="status"><div class="snackbar"><span>${esc(S.snack.text)}</span>${S.snack.undo ? `<button class="btn btn-text sl" data-act="undo">Undo</button>` : ''}</div></div>` : ''}`;
    const nsc = root.querySelector('.scroll');
    if (nsc && !resetScroll && key === lastKey) nsc.scrollTop = prevScroll;
    lastKey = key;
    const ov = root.querySelector('.sheet input, .sheet textarea');
    if (S.overlay && S.overlay.focus && ov) { ov.focus(); S.overlay.focus = false; }
    describe();
  }
  function describe() {
    const t = top(), car = carById(t.carId);
    const parts = [`scenario: ${S.scenario}`, `screen: ${t.s}${t.mode ? ' (' + t.mode + ')' : ''}`];
    if (car) parts.push(`car: ${car.plate}`);
    if (S.overlay) parts.push(`overlay: ${S.overlay.type}${S.overlay.key ? ' · ' + S.overlay.key : ''}`);
    parts.push(`notifications: ${S.notif === null ? 'not asked' : S.notif ? 'allowed' : 'denied'}`);
    document.getElementById('proto-state').textContent = parts.join('  ·  ');
  }

  // ---------------------------------------------------------------- actions
  function openMark(key, carId) {
    const car = carById(carId || curCar().id);
    S.overlay = { type: 'mark', carId: car.id, key, date: TODAY_ISO, km: key === 'oil' ? fKm(currentKm(car)) : '', note: '', errors: null, focus: false };
    render();
  }
  function openKm(carId, km = '', error = '') {
    const car = carById(carId || curCar().id);
    S.overlay = { type: 'km', carId: car.id, km, error, focus: true };
    render();
  }

  function saveMark() {
    const o = S.overlay, car = carById(o.carId), e = {};
    const km = num(o.km);
    if (!o.date) e.date = 'Pick a date';
    else if (D(o.date) > TODAY) e.date = "This date can't be in the future";
    if (o.key === 'oil' && km == null) e.km = 'Enter the km at this oil change';
    if (km != null && km < car.oilLastKm && o.key === 'oil') e.km = `Can't be lower than the last oil change (${fKm(car.oilLastKm)} km)`;
    if (Object.keys(e).length) { o.errors = e; render(); return; }
    const before = snapshot();
    const it = items(car).find((i) => i.key === o.key);
    let type = o.key, msg;
    if (o.key === 'insurance') { car.insuranceEnd = ISO(addYears(D(car.insuranceEnd), 1)); msg = `Insurance done. Next due ${fDate(D(car.insuranceEnd))}`; }
    else if (o.key === 'kasko') { car.kaskoEnd = ISO(addYears(D(car.kaskoEnd), 1)); msg = `Kasko done. Next due ${fDate(D(car.kaskoEnd))}`; }
    else if (o.key === 'inspection') { car.inspectionNext = ISO(addYears(D(o.date), car.inspectionYears)); msg = `Inspection done. Next ${fDate(D(car.inspectionNext))}`; }
    else if (o.key === 'mtv') { type = new Date(D(car.mtvNext)).getUTCMonth() === 0 ? 'mtv-jan' : 'mtv-jul'; car.mtvNext = ISO(addMonths(D(car.mtvNext), 6)); msg = `${it.title} paid. Next ${fDate(D(car.mtvNext))}`; }
    else if (o.key === 'oil') {
      const k = km ?? currentKm(car);
      car.oilLastKm = k; car.oilLastDate = o.date;
      if (k > currentKm(car)) car.kmEntries.push({ date: o.date, km: k });
      msg = `Oil change saved. Next at ${fKm(k + car.oilIntervalKm)} km`;
    }
    if (km != null && km > currentKm(car) && o.key !== 'oil') car.kmEntries.push({ date: o.date, km });
    car.history.unshift(H(type, o.date, km ?? (o.key === 'oil' ? currentKm(car) : null), o.note.trim()));
    S.overlay = null;
    snack(msg, before);
    render();
  }

  function saveKm() {
    const o = S.overlay, car = carById(o.carId);
    const km = num(o.km);
    if (km == null) { o.error = 'Enter your current km'; render(); return; }
    if (km < currentKm(car)) { o.error = `Can't be lower than your last entry (${fKm(currentKm(car))} km)`; render(); return; }
    const before = snapshot();
    const ex = car.kmEntries.find((e) => e.date === TODAY_ISO);
    if (ex) ex.km = km; else car.kmEntries.push({ date: TODAY_ISO, km });
    S.overlay = null;
    snack(`Km updated to ${fKm(km)} km`, before);
    render();
  }

  function saveCar() {
    const t = top(), v = t.values;
    const editing = t.mode === 'edit' ? carById(t.carId) : null;
    t.errors = validate(v, editing); t.submitted = true;
    if (Object.keys(t.errors).length) { render(); const s = root.querySelector('.scroll'); if (s) s.scrollTop = 0; return; }
    const data = {
      plate: normPlate(v.plate), name: v.name.trim(), insuranceEnd: v.insuranceEnd, kaskoEnd: v.kaskoOn ? v.kaskoEnd : null,
      inspectionNext: v.inspectionNext, inspectionYears: v.inspectionYears, oilIntervalKm: num(v.oilIntervalKm), oilMonths: num(v.oilMonths) || null,
      oilLastKm: num(v.oilLastKm), oilLastDate: v.oilLastDate, mtv: v.mtv,
    };
    const ck = num(v.currentKm);
    if (editing) {
      const before = snapshot();
      Object.assign(editing, data);
      if (ck > currentKm(editing)) { const ex = editing.kmEntries.find((e) => e.date === TODAY_ISO); if (ex) ex.km = ck; else editing.kmEntries.push({ date: TODAY_ISO, km: ck }); }
      S.nav.pop(); S.overlay = null;
      snack('Changes saved', before);
      render(true);
      return;
    }
    const car = Object.assign({ id: 'c' + Date.now(), mtvNext: nextMtv(TODAY), kmEntries: [{ date: TODAY_ISO, km: ck }], history: [] }, data);
    if (data.oilLastDate !== TODAY_ISO && data.oilLastKm < ck) car.kmEntries.unshift({ date: data.oilLastDate, km: data.oilLastKm });
    const first = S.cars.length === 0;
    S.cars.push(car);
    S.nav = [{ s: 'list' }];
    snack(`${car.plate} added`);
    if (first && S.notif === null) S.overlay = { type: 'rationale' };
    render(true);
  }

  function openRec(id) {
    const car = curCar(), h = car.history.find((x) => x.id === id);
    S.overlay = { type: 'rec', carId: car.id, recId: id, recType: h.type, date: h.date, km: h.km ? fKm(h.km) : '', note: h.note, errors: null };
    render();
  }
  function saveRec() {
    const o = S.overlay, car = carById(o.carId), h = car.history.find((x) => x.id === o.recId), e = {};
    if (!o.date) e.date = 'Pick a date'; else if (D(o.date) > TODAY) e.date = "This date can't be in the future";
    if (o.recType === 'oil' && num(o.km) == null) e.km = 'Oil change records need a km value';
    if (Object.keys(e).length) { o.errors = e; render(); return; }
    const before = snapshot();
    h.date = o.date; h.km = num(o.km); h.note = o.note.trim();
    S.overlay = null; snack('Record updated', before); render();
  }
  function delRec() {
    const o = S.overlay, car = carById(o.carId), before = snapshot();
    car.history = car.history.filter((x) => x.id !== o.recId);
    S.overlay = null; snack('Record deleted', before); render();
  }

  // ---------------------------------------------------------------- events
  root.addEventListener('click', (ev) => {
    const el = ev.target.closest('[data-act]'); if (!el || !root.contains(el)) return;
    const a = el.dataset.act, t = top();
    switch (a) {
      case 'open-car': go({ s: 'detail', carId: el.dataset.id }); break;
      case 'back': back(); break;
      case 'settings': go({ s: 'settings' }); break;
      case 'history': S.histFilter = 'all'; go({ s: 'history', carId: curCar().id }); break;
      case 'add-car': go({ s: 'form', mode: 'add', values: blankForm(), errors: {}, submitted: false }); break;
      case 'edit-car': { const c = curCar(); go({ s: 'form', mode: 'edit', carId: c.id, values: formFromCar(c), errors: {}, submitted: false }); break; }
      case 'iv': t.values.inspectionYears = Number(el.dataset.v); render(); break;
      case 'save-car': saveCar(); break;
      case 'ask-delete-car': S.overlay = { type: 'delete-car', carId: t.carId }; render(); break;
      case 'delete-car': { const c = carById(S.overlay.carId); S.cars = S.cars.filter((x) => x.id !== c.id); S.nav = [{ s: 'list' }]; S.overlay = null; snack(`${c.plate} deleted`); render(true); break; }
      case 'mark': openMark(el.dataset.key); break;
      case 'save-mark': saveMark(); break;
      case 'km': openKm(); break;
      case 'save-km': saveKm(); break;
      case 'filter': S.histFilter = el.dataset.f; render(); break;
      case 'edit-rec': openRec(el.dataset.id); break;
      case 'save-rec': saveRec(); break;
      case 'del-rec': delRec(); break;
      case 'close': S.overlay = null; render(); break;
      case 'undo': if (S.snack && S.snack.undo) { S.cars = JSON.parse(S.snack.undo); if (!carById(top().carId) && top().carId) S.nav = [{ s: 'list' }]; } S.snack = null; clearTimeout(snackTimer); render(); break;
      case 'lang': S.settings.lang = el.dataset.v; render(); break;
      case 'rationale': S.overlay = { type: 'rationale' }; render(); break;
      case 'os-prompt': S.overlay = { type: 'os' }; render(); break;
      case 'notif-later': S.notif = false; S.overlay = null; render(); break;
      case 'notif-allow': S.notif = true; S.overlay = null; snack('Reminders are on'); render(); break;
      case 'notif-deny': S.notif = false; S.overlay = null; render(); break;
    }
  });

  root.addEventListener('input', (ev) => {
    const el = ev.target;
    const f = el.dataset.field, t = top();
    if (el.dataset.setting) { S.settings[el.dataset.setting] = el.value; return; }
    if (!f) return;
    if (S.overlay) {
      const map = { 'm-date': 'date', 'm-km': 'km', 'm-note': 'note', 'k-km': 'km', 'r-date': 'date', 'r-km': 'km', 'r-note': 'note' };
      if (map[f]) S.overlay[map[f]] = el.value;
      // live-update the "next due" preview in the mark-done sheet
      if (S.overlay.type === 'mark' && (f === 'm-date' || f === 'm-km')) {
        const info = root.querySelector('.sheet .info span');
        if (info) info.innerHTML = nextDuePreview(carById(S.overlay.carId), S.overlay.key, S.overlay.date, num(S.overlay.km));
      }
      return;
    }
    if (t.s === 'form') {
      t.values[f] = el.value;
      if (t.submitted) { t.errors = validate(t.values, t.mode === 'edit' ? carById(t.carId) : null); }
    }
  });
  root.addEventListener('change', (ev) => {
    const el = ev.target, t = top();
    if (el.dataset.toggle && t.s === 'form') { t.values[el.dataset.toggle] = el.checked; render(); }
    if (t.s === 'form' && el.dataset.field && t.submitted) render();
  });
  root.addEventListener('focusout', (ev) => {
    const el = ev.target, t = top();
    if (t.s === 'form' && el.dataset && el.dataset.field === 'plate' && el.value.trim()) {
      const n = normPlate(el.value); if (n !== el.value) { el.value = n; t.values.plate = n; }
    }
  });
  document.addEventListener('keydown', (ev) => {
    if (ev.key === 'Escape' && S.overlay && S.overlay.type !== 'os' && S.overlay.type !== 'rationale') { S.overlay = null; render(); }
  });

  // ---------------------------------------------------------------- panel
  const platBtns = document.querySelectorAll('[data-platform]');
  platBtns.forEach((b) => b.addEventListener('click', () => {
    S.platform = b.dataset.platform;
    platBtns.forEach((x) => x.setAttribute('aria-pressed', String(x === b)));
    render();
  }));

  document.getElementById('scenarios').innerHTML = Object.entries(SCENARIOS).map(([k, s]) => `<button class="chip sl" data-scen="${k}">${esc(s.label)}</button>`).join('');
  document.getElementById('scenarios').addEventListener('click', (ev) => {
    const b = ev.target.closest('[data-scen]'); if (!b) return;
    loadScenario(b.dataset.scen); markScenario();
    document.getElementById('screen').scrollIntoView({ block: 'nearest', behavior: 'smooth' });
  });
  function markScenario() { document.querySelectorAll('[data-scen]').forEach((b) => { const on = b.dataset.scen === S.scenario; b.classList.toggle('selected', on); b.setAttribute('aria-pressed', String(on)); }); }

  const ensureCars = () => { if (!S.cars.length) { loadScenario('mixed'); markScenario(); } };
  const fiat = () => carById('fiat') || S.cars[0];
  const JUMPS = [
    ['Car list', () => { ensureCars(); S.nav = [{ s: 'list' }]; S.overlay = null; render(true); }],
    ['Car list · empty', () => { loadScenario('empty'); markScenario(); }],
    ['Car list · reminders off', () => { ensureCars(); S.notif = false; S.nav = [{ s: 'list' }]; S.overlay = null; render(true); }],
    ['Add car · empty form', () => { S.nav = [{ s: 'list' }, { s: 'form', mode: 'add', values: blankForm(), errors: {}, submitted: false }]; S.overlay = null; render(true); }],
    ['Add car · validation errors', () => { const v = blankForm(); v.plate = '34 AB'; v.currentKm = '80,000'; v.oilLastKm = '84,000'; v.kaskoOn = true; S.nav = [{ s: 'list' }, { s: 'form', mode: 'add', values: v, errors: {}, submitted: false }]; S.overlay = null; saveCar(); }],
    ['Edit car', () => { ensureCars(); const c = fiat(); S.nav = [{ s: 'list' }, { s: 'detail', carId: c.id }, { s: 'form', mode: 'edit', carId: c.id, values: formFromCar(c), errors: {}, submitted: false }]; S.overlay = null; render(true); }],
    ['Delete car dialog', () => { ensureCars(); const c = fiat(); S.nav = [{ s: 'list' }, { s: 'detail', carId: c.id }, { s: 'form', mode: 'edit', carId: c.id, values: formFromCar(c), errors: {}, submitted: false }]; S.overlay = { type: 'delete-car', carId: c.id }; render(true); }],
    ['Car detail', () => { ensureCars(); S.nav = [{ s: 'list' }, { s: 'detail', carId: fiat().id }]; S.overlay = null; render(true); }],
    ['Car detail · stale km', () => { loadScenario('stale'); markScenario(); S.nav = [{ s: 'list' }, { s: 'detail', carId: 'megane' }]; render(true); }],
    ['Car detail · overdue', () => { loadScenario('attention'); markScenario(); S.nav = [{ s: 'list' }, { s: 'detail', carId: 'golf' }]; render(true); }],
    ['Mark done · insurance', () => { ensureCars(); S.nav = [{ s: 'list' }, { s: 'detail', carId: fiat().id }]; openMark('insurance', fiat().id); }],
    ['Mark done · oil change', () => { ensureCars(); S.nav = [{ s: 'list' }, { s: 'detail', carId: fiat().id }]; openMark('oil', fiat().id); }],
    ['Mark paid · MTV', () => { ensureCars(); const c = S.cars.find((x) => x.mtv) || fiat(); if (!c.mtv) c.mtv = true; S.nav = [{ s: 'list' }, { s: 'detail', carId: c.id }]; openMark('mtv', c.id); }],
    ['Mark done · error', () => { ensureCars(); S.nav = [{ s: 'list' }, { s: 'detail', carId: fiat().id }]; openMark('oil', fiat().id); S.overlay.date = '2027-01-15'; S.overlay.km = ''; saveMark(); }],
    ['Km update', () => { ensureCars(); S.nav = [{ s: 'list' }, { s: 'detail', carId: fiat().id }]; openKm(fiat().id); }],
    ['Km update · error', () => { ensureCars(); const c = fiat(); S.nav = [{ s: 'list' }, { s: 'detail', carId: c.id }]; openKm(c.id, fKm(currentKm(c) - 1400), `Can't be lower than your last entry (${fKm(currentKm(c))} km)`); }],
    ['History', () => { ensureCars(); S.histFilter = 'all'; S.nav = [{ s: 'list' }, { s: 'detail', carId: fiat().id }, { s: 'history', carId: fiat().id }]; S.overlay = null; render(true); }],
    ['History · filtered (MTV)', () => { ensureCars(); S.histFilter = 'mtv'; S.nav = [{ s: 'list' }, { s: 'detail', carId: fiat().id }, { s: 'history', carId: fiat().id }]; S.overlay = null; render(true); }],
    ['History · empty', () => { loadScenario('stale'); markScenario(); S.nav = [{ s: 'list' }, { s: 'detail', carId: 'megane' }, { s: 'history', carId: 'megane' }]; render(true); }],
    ['Edit history record', () => { ensureCars(); const c = fiat(); if (!c.history.length) c.history.push(H('oil', '2026-09-01', 84000, '')); S.histFilter = 'all'; S.nav = [{ s: 'list' }, { s: 'detail', carId: c.id }, { s: 'history', carId: c.id }]; openRec(c.history[0].id); }],
    ['Settings', () => { S.nav = [{ s: 'list' }, { s: 'settings' }]; S.overlay = null; render(true); }],
    ['Notification rationale', () => { S.overlay = { type: 'rationale' }; render(); }],
    ['OS permission prompt', () => { S.overlay = { type: 'os' }; render(); }],
    ['Snackbar', () => { snack('Insurance done. Next due 14 Mar 2028', snapshot()); render(); }],
  ];
  document.getElementById('jumps').innerHTML = JUMPS.map(([l], i) => `<button class="chip sl" data-jump="${i}">${esc(l)}</button>`).join('');
  document.getElementById('jumps').addEventListener('click', (ev) => {
    const b = ev.target.closest('[data-jump]'); if (!b) return;
    JUMPS[Number(b.dataset.jump)][1]();
    document.getElementById('screen').scrollIntoView({ block: 'nearest', behavior: 'smooth' });
  });

  loadScenario('mixed');
  markScenario();
})();

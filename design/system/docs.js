/* =========================================================================
   Docs site: navigation, theme, generated reference tables, and the shared
   component renderers (window.UI) that the prototype also uses.
   ========================================================================= */
(function () {
  'use strict';

  const UI = window.UI;
  const { esc, icon } = UI;

  // ---------- Theme ----------
  const themeBtns = document.querySelectorAll('[data-theme-btn]');
  function setTheme(t) {
    document.documentElement.setAttribute('data-theme', t);
    themeBtns.forEach((b) => b.setAttribute('aria-pressed', String(b.dataset.themeBtn === t)));
    try { localStorage.setItem('cr-ds-theme', t); } catch (e) {}
  }
  themeBtns.forEach((b) => b.addEventListener('click', () => setTheme(b.dataset.themeBtn)));
  let savedTheme = null;
  try { savedTheme = localStorage.getItem('cr-ds-theme'); } catch (e) {}
  setTheme(savedTheme === 'dark' ? 'dark' : 'light');

  // ---------- Tabs / hash routing ----------
  const PAGES = ['foundations', 'components', 'prototype'];
  function route() {
    const id = (location.hash || '#foundations').slice(1);
    let page = PAGES.includes(id) ? id : null;
    let target = null;
    if (!page) {
      target = document.getElementById(id);
      const p = target && target.closest('.page');
      page = p ? p.id.replace('page-', '') : 'foundations';
    }
    document.querySelectorAll('.page').forEach((p) => p.classList.toggle('on', p.id === 'page-' + page));
    document.querySelectorAll('.side').forEach((s) => { s.style.display = s.dataset.side === page ? '' : 'none'; });
    document.querySelectorAll('.tabs a').forEach((a) => a.setAttribute('aria-current', a.dataset.tab === page ? 'page' : 'false'));
    if (target && !PAGES.includes(id)) requestAnimationFrame(() => target.scrollIntoView());
    else window.scrollTo(0, 0);
  }
  window.addEventListener('hashchange', route);
  route();

  // ---------- Font weights ----------
  const ROBOTO = [[100, 'Thin'], [300, 'Light'], [400, 'Regular'], [500, 'Medium'], [700, 'Bold'], [900, 'Black']];
  const ROBOTO_USED = [400, 500];
  document.getElementById('roboto-weights').innerHTML =
    ROBOTO.map(([w, n]) => `<div class="weight-row"><span class="w">${w} · ${n}</span><span class="sample" style="font-family: var(--font-sans); font-weight: ${w}">Insurance ends 14 Mar 2027 · 9,400 km</span>${ROBOTO_USED.includes(w) ? '<span class="used">used</span>' : '<span class="unused">available</span>'}</div>`).join('') +
    `<div class="weight-row"><span class="w">400 · Italic</span><span class="sample" style="font-style: italic">Garage note, insurance company, cost</span><span class="unused">available</span></div>` +
    `<p class="note" style="margin-top: 10px">Roboto also ships 200 ExtraLight, 600 SemiBold and 800 ExtraBold in the variable version. The app doesn't use them.</p>`;

  const MONO = [[100, 'Thin'], [300, 'Light'], [400, 'Regular'], [500, 'Medium'], [600, 'SemiBold'], [700, 'Bold']];
  const MONO_USED = [500, 600];
  document.getElementById('mono-weights').innerHTML =
    MONO.map(([w, n]) => `<div class="weight-row"><span class="w">${w} · ${n}</span><span class="sample" style="font-family: var(--font-mono); font-weight: ${w}">34 ABC 123 · 06 KLM 482</span>${MONO_USED.includes(w) ? '<span class="used">used</span>' : '<span class="unused">available</span>'}</div>`).join('');

  // ---------- Type scale ----------
  const TYPE = [
    ['t-display-l', 'displayLarge', '57 / 64', 400, '-0.25', 'Not used'],
    ['t-display-m', 'displayMedium', '45 / 52', 400, '0', 'Not used'],
    ['t-display-s', 'displaySmall', '36 / 44', 400, '0', 'Not used'],
    ['t-headline-l', 'headlineLarge', '32 / 40', 500, '0', 'Not used'],
    ['t-headline-m', 'headlineMedium', '28 / 36', 500, '-0.2', 'Screen title: “My cars”'],
    ['t-headline-s', 'headlineSmall', '24 / 32', 500, '0', 'Dialog title, km value'],
    ['t-title-l', 'titleLarge', '22 / 28', 500, '0', 'Sheet title, empty-state title'],
    ['t-title-m', 'titleMedium', '16 / 24', 500, '0.15', 'Card title, car name'],
    ['t-title-s', 'titleSmall', '14 / 20', 500, '0.1', 'Row title (15 sp in rows)'],
    ['t-body-l', 'bodyLarge', '16 / 24', 400, '0.5', 'Field input, settings row'],
    ['t-body-m', 'bodyMedium', '14 / 20', 400, '0.25', 'Paragraphs, dialog body'],
    ['t-body-s', 'bodySmall', '13 / 18', 400, '0.2', 'Secondary row text, dates (M3 is 12/16)'],
    ['t-label-l', 'labelLarge', '14 / 20', 500, '0.1', 'Buttons, chips'],
    ['t-label-m', 'labelMedium', '12 / 16', 500, '0.5', 'Field label (13 sp), helper'],
    ['t-label-s', 'labelSmall', '11 / 16', 500, '0.5', 'Badges'],
    ['t-plate', 'AppTypography.plate', '14 / 20 mono', 600, '0.5', 'Plate tag'],
    ['t-plate-l', 'AppTypography.plateLarge', '20 / 28 mono', 500, '0.5', 'Plate in the app bar'],
    ['t-overline', 'AppTypography.overline', '12 / 16 caps', 500, '0.6', 'Section headers: “CURRENT KM”'],
  ];
  document.querySelector('#type-table tbody').innerHTML = TYPE.map(([cls, name, size, w, tr, use]) =>
    `<tr><td><code>${name}</code></td><td><span class="${cls}" style="white-space: nowrap">${cls.includes('plate') ? '34 ABC 123' : 'Vehicle inspection'}</span></td><td>${size}</td><td>${w}</td><td>${tr}</td><td class="note">${use}</td></tr>`).join('');

  // ---------- Color swatches (read live from tokens.css) ----------
  const GROUPS = [
    ['Primary', ['primary', 'on-primary', 'primary-container', 'on-primary-container']],
    ['Secondary', ['secondary', 'on-secondary', 'secondary-container', 'on-secondary-container']],
    ['Error', ['error', 'on-error', 'error-container', 'on-error-container']],
    ['Surface', ['background', 'surface', 'on-surface', 'on-surface-variant', 'surface-container-lowest', 'surface-container-low', 'surface-container', 'surface-container-high', 'surface-container-highest']],
    ['Outline', ['outline', 'outline-variant']],
    ['Inverse & scrim', ['inverse-surface', 'inverse-on-surface', 'inverse-primary', 'scrim']],
    ['Status · OK (AppColors)', ['status-ok-container', 'status-ok-on']],
    ['Status · Due soon (AppColors)', ['status-soon-container', 'status-soon-on', 'status-soon-accent', 'status-soon-outline']],
    ['Status · Overdue (AppColors)', ['status-over-container', 'status-over-on', 'status-over-accent', 'status-over-outline', 'progress-track']],
  ];
  const probe = (theme) => { const d = document.createElement('div'); d.setAttribute('data-theme', theme); d.style.display = 'none'; document.body.appendChild(d); return d; };
  const pl = probe('light'), pd = probe('dark');
  const csL = getComputedStyle(pl), csD = getComputedStyle(pd);
  const val = (cs, n) => cs.getPropertyValue('--' + n).trim().toUpperCase().replace(/RGBA/, 'rgba');
  const camel = (n) => n.replace(/^status-(\w+)-(\w+)$/, (m, a, b) => a + b[0].toUpperCase() + b.slice(1)).replace(/-(\w)/g, (m, c) => c.toUpperCase());
  const lum = (hex) => {
    const m = /^#([0-9A-F]{6})$/i.exec(hex); if (!m) return 0.5;
    const [r, g, b] = [0, 2, 4].map((i) => { const c = parseInt(m[1].substr(i, 2), 16) / 255; return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4); });
    return 0.2126 * r + 0.7152 * g + 0.0722 * b;
  };
  document.getElementById('swatches').innerHTML = GROUPS.map(([g, names]) => `
    <div class="sw-group"><h3>${g}</h3><div class="sw-grid">${names.map((n) => {
      const l = val(csL, n), d = val(csD, n);
      const fgL = lum(l) > 0.4 ? '#1B1F24' : '#FFFFFF', fgD = lum(d) > 0.4 ? '#1B1F24' : '#FFFFFF';
      const isStatus = n.startsWith('status') || n === 'progress-track';
      return `<button class="sw" data-copy="${l}" title="Copy ${l}" style="cursor: pointer; padding: 0; text-align: left; font: inherit; color: inherit">
        <div class="chip-c" style="background: linear-gradient(90deg, ${l} 50%, ${d} 50%)"><span style="color: ${fgL}; flex: 1">Light</span><span style="color: ${fgD}">Dark</span></div>
        <div class="meta"><b>${n}</b><code>${isStatus ? 'AppColors.' : 'colorScheme.'}${camel(n)}</code><span class="pair"><code>${l}</code><code>${d}</code></span></div>
      </button>`;
    }).join('')}</div></div>`).join('');
  document.getElementById('swatches').addEventListener('click', (e) => {
    const b = e.target.closest('[data-copy]'); if (!b) return;
    try { navigator.clipboard.writeText(b.dataset.copy); } catch (err) {}
    const m = b.querySelector('b'); const old = m.textContent; m.textContent = 'Copied ' + b.dataset.copy; setTimeout(() => { m.textContent = old; }, 1200);
  });

  // ---------- Spacing / shape / elevation ----------
  const SP = [['sp-1', 4, 'Icon-to-text in chips'], ['sp-2', 8, 'Gap between buttons, chip row'], ['sp-3', 12, 'Gap inside cards, between cards'], ['sp-4', 16, 'Screen side padding, card padding'], ['sp-5', 20, 'Sheet side padding'], ['sp-6', 24, 'Dialog padding'], ['sp-8', 32, 'Section spacing, empty-state padding'], ['sp-10', 40, 'Large gaps']];
  document.querySelector('#space-table tbody').innerHTML = SP.map(([t, v, u]) => `<tr><td><code>--${t}</code></td><td>${v} dp</td><td><div class="space-bar" style="width: ${v * 3}px"></div></td><td class="note">${u}</td></tr>`).join('');

  const SH = [['r-xs', 4, 'Snackbar, menu'], ['r-sm', 6, 'Plate tag'], ['r-md', 8, 'Field, chips'], ['r-lg', 12, 'Banner, info box'], ['r-xl', 16, 'Card, FAB'], ['r-2xl', 28, 'Sheet, dialog'], ['r-full', 999, 'Buttons, switch']];
  document.getElementById('shape-demo').innerHTML = SH.map(([t, v, u]) => `<div class="cell"><div class="shape-box" style="border-radius: ${Math.min(v, 32)}px"></div><small>--${t} · ${v === 999 ? 'full' : v + ' dp'}</small><span class="note">${u}</span></div>`).join('');

  const EL = [['elev-0', 'Cards (outlined)'], ['elev-1', 'Sheet, filled button hover'], ['elev-2', 'Menu'], ['elev-3', 'FAB, dialog, snackbar'], ['elev-4', 'System alerts']];
  document.getElementById('elev-demo').innerHTML = EL.map(([t, u]) => `<div class="cell"><div class="elev-box" style="box-shadow: var(--${t}); ${t === 'elev-0' ? 'border: 1px solid var(--outline-variant)' : ''}">--${t}</div><span class="note">${u}</span></div>`).join('');

  // ---------- Icons ----------
  const ICONS = [['car', 'directions_car', 'App, empty state'], ['shield', 'shield', 'Insurance'], ['shieldplus', 'add_moderator', 'Kasko'], ['clip', 'assignment_turned_in', 'Vehicle inspection'], ['drop', 'water_drop', 'Oil change'], ['receipt', 'receipt_long', 'MTV'], ['gauge', 'speed', 'Km'], ['history', 'history', 'History'], ['edit', 'edit', 'Edit'], ['trash', 'delete', 'Delete'], ['gear', 'settings', 'Settings'], ['bell', 'notifications', 'Reminders'], ['globe', 'language', 'Language'], ['clock', 'schedule', 'Notification time'], ['cal', 'calendar_today', 'Date field'], ['plus', 'add', 'Add'], ['check', 'check', 'Selected, done'], ['close', 'close', 'Close form'], ['arrowback', 'arrow_back', 'Back'], ['chev', 'chevron_right', 'Navigate'], ['more', 'more_vert', 'Overflow'], ['info', 'info', 'Info'], ['alert', 'error', 'Error'], ['note', 'description', 'Note'], ['tool', 'build', 'Service']];
  document.getElementById('icon-grid').innerHTML = ICONS.map(([n, m, u]) => `<div class="icon-cell">${icon(n)}<div><b>${u}</b><span>${m}</span></div></div>`).join('');

  // ---------- Button matrix ----------
  const VARIANTS = [['Filled', 'btn-filled', 'Save'], ['Tonal', 'btn-tonal', 'Edit car'], ['Outlined', 'btn-outlined', 'Mark done'], ['Text', 'btn-text', 'Done'], ['Danger', 'btn-danger', 'Delete'], ['Danger text', 'btn-danger-text', 'Delete']];
  const STATES = [['Enabled', ''], ['Hover', 'is-hover'], ['Focused', 'is-focus'], ['Pressed', 'is-pressed'], ['Disabled', 'disabled'], ['Loading', 'loading']];
  const m = document.getElementById('btn-matrix');
  m.querySelector('thead').innerHTML = `<tr><th>Variant</th>${STATES.map(([s]) => `<th>${s}</th>`).join('')}</tr>`;
  m.querySelector('tbody').innerHTML = VARIANTS.map(([vn, vc, label]) => `<tr><td><b>${vn}</b><br><code>${vc}</code></td>${STATES.map(([, sc]) => {
    if (sc === 'disabled') return `<td><button class="btn ${vc} sl" disabled>${label}</button></td>`;
    if (sc === 'loading') return `<td><button class="btn ${vc} sl is-loading" aria-busy="true"><span class="spinner" aria-hidden="true"></span>${label}</button></td>`;
    return `<td><button class="btn ${vc} sl ${sc}">${label}</button></td>`;
  }).join('')}</tr>`).join('');

  // ---------- Car cards ----------
  const cc = [
    ['ok', { plate: '35 RTY 77', name: 'Toyota Corolla 2023', status: 'ok', kind: 'insurance', title: 'Insurance', sub: 'Ends 23 Feb 2027', chip: '64 days' }],
    ['due soon', { plate: '34 ABC 123', name: 'Fiat Egea 2021', status: 'soon', kind: 'oil', title: 'Oil change', sub: '~2 Jan · 9,400 / 10,000 km', chip: '12 days' }],
    ['overdue', { plate: '06 KLM 482', name: 'Renault Clio 2019', status: 'over', kind: 'inspection', title: 'Vehicle inspection', sub: 'Was due 16 Dec 2026', chip: '5 days overdue' }],
    ['due today', { plate: '16 BRS 901', name: 'VW Golf 2018', status: 'soon', kind: 'mtv', title: 'MTV (January)', sub: '31 Jan 2027', chip: 'Today' }],
    ['with km nudge', { plate: '34 ABC 123', name: 'Fiat Egea 2021', status: 'ok', kind: 'insurance', title: 'Insurance', sub: 'Ends 14 Mar 2027', chip: '83 days', nudge: 'Km last updated 20 days ago' }],
    ['long name (truncates)', { plate: '07 ANT 2024', name: 'Mercedes-Benz C 200 d AMG Line 2022', status: 'ok', kind: 'kasko', title: 'Kasko', sub: 'Ends 2 May 2027', chip: '132 days' }],
  ];
  document.getElementById('car-card-demos').innerHTML = cc.map(([l, d]) => `<div class="cell"><small>${l}</small><div class="w-phone">${UI.carCard(d)}</div></div>`).join('');

  // ---------- Item rows ----------
  const ir = [
    ['ok', { kind: 'insurance', status: 'ok', title: 'Insurance', sub: '14 Mar 2027 · 83 days' }],
    ['due soon (chip)', { kind: 'kasko', status: 'soon', title: 'Kasko', sub: '2 Jan 2027', chip: '12 days' }],
    ['overdue (chip)', { kind: 'inspection', status: 'over', title: 'Vehicle inspection', sub: 'Was due 16 Dec 2026', chip: '5 days overdue' }],
    ['MTV · “Paid” action', { kind: 'mtv', status: 'ok', title: 'MTV (January)', sub: '31 Jan 2027 · 41 days', action: 'Paid' }],
  ];
  document.getElementById('item-demos').innerHTML = ir.map(([l, d]) => `<div class="cell"><small>${l}</small><div class="card w-phone">${UI.itemRow(d)}</div></div>`).join('') +
    `<div class="cell"><small>grouped in a card</small><div class="card w-phone">${ir.map(([, d]) => UI.itemRow(d)).join('')}</div></div>`;

  // ---------- Oil cards ----------
  const oc = [
    ['estimate · ok', { status: 'ok', sub: '~2 months · around 24 Feb 2027', pct: 45, kmText: '4,500 / 10,000 km since last change', chip: '65 days' }],
    ['estimate · due soon · past 90%', { status: 'soon', sub: '~2 weeks · around 2 Jan 2027', pct: 94, kmText: '9,400 / 10,000 km since last change', chip: '12 days' }],
    ['no estimate yet (one km entry)', { status: 'ok', sub: 'Due at 94,000 km or by 1 Sep 2027', pct: 54, kmText: 'Add another km entry to get a date estimate', chip: '254 days' }],
    ['overdue · km limit reached', { status: 'over', sub: 'Km limit reached on ~15 Dec', pct: 102, kmText: '10,250 / 10,000 km since last change', chip: 'Km limit reached' }],
  ];
  document.getElementById('oil-demos').innerHTML = oc.map(([l, d]) => `<div class="cell"><small>${l}</small><div class="w-phone">${UI.oilCard(d)}</div></div>`).join('');

  // ---------- History ----------
  document.getElementById('hist-demo').innerHTML =
    `<div class="hist-month" style="padding-left: 16px">December 2026</div>` +
    UI.histItem({ kind: 'oil', title: 'Oil change', meta: '18 Dec 2026 · 84,000 km', note: 'Shell Helix 5W-30 at Usta Garage, 2,450 TL' }) +
    UI.histItem({ kind: 'mtv', title: 'MTV (July)', meta: '28 Jul 2026' }) +
    `<div class="hist-month" style="padding-left: 16px; border-top: 1px solid var(--outline-variant)">March 2026</div>` +
    UI.histItem({ kind: 'insurance', title: 'Insurance', meta: '10 Mar 2026', note: 'Allianz, 8,900 TL' });
})();

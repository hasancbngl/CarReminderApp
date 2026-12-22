/* =========================================================================
   Shared component renderers (window.UI), used by docs.js, prototype.js
   and the screen gallery.
   ========================================================================= */
(function () {
  'use strict';
  // ---------- Shared component renderers ----------
  const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  const icon = (name, cls = '') => `<svg class="ic ${cls}" aria-hidden="true"><use href="#i-${name}"/></svg>`;

  const ITEM_ICON = { insurance: 'shield', kasko: 'shieldplus', inspection: 'clip', oil: 'drop', mtv: 'receipt' };

  const UI = {
    esc, icon, ITEM_ICON,
    statusChip(status, text) { return `<span class="status ${status}">${esc(text)}</span>`; },

    carCard({ plate, name, status, kind, title, sub, chip, nudge, attrs = '' }) {
      return `<button class="card car-card sl" ${attrs}>
        <span class="head"><span class="plate">${esc(plate)}</span><span class="name">${esc(name)}</span></span>
        <span class="urgent">
          <span class="item-ic ${status}">${icon(ITEM_ICON[kind] || 'car')}</span>
          <span class="txt" style="flex: 1; display: flex; flex-direction: column; min-width: 0">
            <span class="t-title-s" style="font-size: 15px">${esc(title)}</span>
            <span class="t-body-s" style="color: var(--on-surface-variant)">${esc(sub)}</span>
          </span>
          ${UI.statusChip(status, chip)}
        </span>
        ${nudge ? `<span class="nudge">${icon('gauge', 'ic-18')}${esc(nudge)}</span>` : ''}
      </button>`;
    },

    itemRow({ kind, status, title, sub, chip, action = 'Done', attrs = '' }) {
      const showChip = status !== 'ok' && chip;
      return `<div class="row">
        <span class="item-ic ${status}">${icon(ITEM_ICON[kind])}</span>
        <span class="txt"><span class="title">${esc(title)}</span><span class="sub ${showChip ? '' : ''}">${esc(sub)}</span></span>
        ${showChip ? UI.statusChip(status, chip) : ''}
        <button class="btn btn-text sl" ${attrs}>${esc(action)}</button>
      </div>`;
    },

    oilCard({ status, sub, pct, kmText, chip, attrs = '', kmAttrs = '' }) {
      const prog = pct >= 100 ? 'over' : pct >= 90 ? 'soon' : '';
      return `<div class="card oil-card ${status === 'ok' ? '' : status}">
        <div class="o-top">
          <span class="item-ic ${status}">${icon('drop')}</span>
          <span style="flex: 1; display: flex; flex-direction: column; min-width: 0"><span class="t-title-m">Oil change</span><span class="t-body-s" style="color: var(--on-surface-variant)">${esc(sub)}</span></span>
          ${UI.statusChip(status, chip)}
        </div>
        <div class="progress ${prog}" role="img" aria-label="${Math.min(pct, 100)}% of oil interval used"><span style="width: ${Math.min(pct, 100)}%"></span></div>
        <div class="o-foot"><span class="t-body-s" style="color: var(--on-surface-variant)">${esc(kmText)}</span><button class="btn btn-outlined sl" style="height: 36px; padding: 0 14px" ${attrs}>Mark done</button></div>
      </div>`;
    },

    histItem({ kind, title, meta, note, attrs = '' }) {
      return `<div class="hist">
        <span class="item-ic ok">${icon(ITEM_ICON[kind])}</span>
        <span class="txt"><span class="title">${esc(title)}</span><span class="meta">${esc(meta)}</span>${note ? `<span class="note">${esc(note)}</span>` : ''}</span>
        <button class="icon-btn sl" aria-label="Edit ${esc(title)} record" ${attrs}>${icon('edit', 'ic-20')}</button>
      </div>`;
    },
  };
  window.UI = UI;
})();

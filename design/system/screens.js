/* =========================================================================
   Screen gallery: every screen and state, rendered by the unchanged
   prototype inside screen.html. Each entry is a list of steps:
     ['scen', key]          load a prototype scenario
     ['jump', label]        press a "Jump to a state" button by its label
     ['act', selector]      click an element inside the phone
     ['type', selector, v]  type a value into a field
     ['scroll', n|'bottom'] scroll the screen
   h: 'auto' renders the full length of a scrolling screen.
   ========================================================================= */
(function () {
  'use strict';

  const fillForm = (plate, name) => [
    ['act', '[data-toggle="kaskoOn"]'],
    ['type', '#pf-plate', plate], ['type', '#pf-name', name],
    ['type', '#pf-insuranceEnd', '2027-03-14'], ['type', '#pf-kaskoEnd', '2027-05-02'],
    ['type', '#pf-inspectionNext', '2027-08-20'],
    ['type', '#pf-oilLastKm', '84,000'], ['type', '#pf-oilLastDate', '2026-09-01'],
    ['type', '#pf-currentKm', '89,400'],
  ];
  const addFirstCar = [['scen', 'empty'], ['act', '[data-act="add-car"]'], ...fillForm('34 ABC 123', 'Fiat Egea 2021'), ['act', '.appbar [data-act="save-car"]']];

  const GROUPS = [
    { id: 'list', title: 'Car list', note: 'Home screen. Each car shows its most urgent item. Cars are sorted overdue first, then by days left.', screens: [
      { t: '3 cars', n: 'Mixed garage: overdue, due soon, OK', s: [['scen', 'mixed']] },
      { t: 'All good', n: 'One car, nothing due within 14 days', s: [['scen', 'allgood']] },
      { t: 'Needs attention', n: 'Overdue insurance, km limit reached', s: [['scen', 'attention']] },
      { t: 'Stale km nudge', n: 'Last km entry over 14 days old', s: [['scen', 'stale']] },
      { t: 'Reminders off', n: 'Banner when notifications are denied', s: [['jump', 'Car list · reminders off']] },
      { t: 'Car added', n: 'Back on the list with a snackbar', s: [['scen', 'mixed'], ['act', '[data-act="add-car"]'], ...fillForm('41 KCL 305', 'Hyundai i20 2022'), ['act', '.appbar [data-act="save-car"]']] },
      { t: 'First launch', n: 'Empty state, no cars yet', s: [['scen', 'empty']] },
    ] },
    { id: 'add', title: 'Add car', note: 'Every field from “Data per car” in the spec, in six sections. Errors show after Save is tapped.', screens: [
      { t: 'Empty form', n: 'Defaults filled in: 10,000 km, 12 months, today, 2 years', s: [['jump', 'Add car · empty form']] },
      { t: 'Empty form · full length', n: 'Whole form, unscrolled', s: [['jump', 'Add car · empty form']], h: 'auto' },
      { t: 'Kasko switched on', n: 'Kasko end date appears and is required', s: [['jump', 'Add car · empty form'], ['act', '[data-toggle="kaskoOn"]']] },
      { t: 'Validation errors', n: 'Banner and red fields after tapping Save', s: [['jump', 'Add car · validation errors']] },
      { t: 'Validation errors · full length', n: 'Every error message', s: [['jump', 'Add car · validation errors']], h: 'auto' },
      { t: 'Filled in · full length', n: 'Ready to save', s: [['scen', 'empty'], ['act', '[data-act="add-car"]'], ...fillForm('34 ABC 123', 'Fiat Egea 2021')], h: 'auto' },
    ] },
    { id: 'perm', title: 'Notification permission', note: 'Asked once, right after the first car is saved (spec: Reminders).', screens: [
      { t: 'Rationale dialog', n: 'App dialog, shown before the system prompt', s: addFirstCar },
      { t: 'System prompt · iOS', n: 'UNUserNotificationCenter', s: [...addFirstCar, ['act', '[data-act="os-prompt"]']], platform: 'ios' },
      { t: 'System prompt · Android 13+', n: 'POST_NOTIFICATIONS', s: [...addFirstCar, ['act', '[data-act="os-prompt"]']], platform: 'android' },
      { t: 'Reminders on', n: 'After “Allow”', s: [...addFirstCar, ['act', '[data-act="os-prompt"]'], ['act', '[data-act="notif-allow"]']] },
    ] },
    { id: 'detail', title: 'Car detail', note: 'Km card, oil card with the estimate, then the other items sorted by urgency.', screens: [
      { t: 'Normal', n: 'Fiat Egea: oil due soon, everything else OK', s: [['jump', 'Car detail']] },
      { t: 'Overdue', n: 'VW Golf: km limit reached, overdue, due today', s: [['jump', 'Car detail · overdue']] },
      { t: 'Stale km · no estimate', n: 'One km entry, last one 20 days ago', s: [['jump', 'Car detail · stale km']] },
      { t: 'No kasko · MTV off', n: 'Optional items hidden, with a hint', s: [['scen', 'minimal'], ['act', '[data-act="open-car"]']] },
      { t: 'MTV off · oil far away', n: 'Toyota Corolla', s: [['scen', 'mixed'], ['act', '[data-act="open-car"][data-id="corolla"]']] },
      { t: 'After mark done', n: 'Due date rolled forward, with an Undo snackbar', s: [['jump', 'Mark done · insurance'], ['act', '[data-act="save-mark"]']] },
    ] },
    { id: 'mark', title: 'Mark done sheet', note: 'Done date (default today), km (default current km) and an optional note. Shows the next due date before saving.', screens: [
      { t: 'Insurance', n: 'Next due moves forward 1 year', s: [['jump', 'Mark done · insurance']] },
      { t: 'Kasko', n: 'Next due moves forward 1 year', s: [['jump', 'Car detail'], ['act', '[data-act="mark"][data-key="kasko"]']] },
      { t: 'Vehicle inspection', n: 'Next = done date + interval', s: [['jump', 'Car detail'], ['act', '[data-act="mark"][data-key="inspection"]']] },
      { t: 'Oil change', n: 'Km required, next by km or time limit', s: [['jump', 'Mark done · oil change']] },
      { t: 'MTV · Mark paid', n: 'Each half paid separately', s: [['jump', 'Mark paid · MTV']] },
      { t: 'Overdue item', n: 'Marked late, still saves to history', s: [['jump', 'Car detail · overdue'], ['act', '[data-act="mark"][data-key="insurance"]']] },
      { t: 'Validation error', n: 'Future date, missing km', s: [['jump', 'Mark done · error']] },
    ] },
    { id: 'km', title: 'Km update sheet', note: 'The current km, plus the last entry and its date. A km value lower than the last entry is rejected.', screens: [
      { t: 'Update km', n: 'Opened from the km card', s: [['jump', 'Km update']] },
      { t: 'Km too low', n: 'Rejected with a message', s: [['jump', 'Km update · error']] },
      { t: 'From the stale nudge', n: 'Last entry 20 days ago', s: [['jump', 'Car detail · stale km'], ['act', '[data-act="km"]']] },
      { t: 'Km saved', n: 'Estimate recalculated, with a snackbar', s: [['jump', 'Km update'], ['type', '#pf-k-km', '93,900'], ['act', '[data-act="save-km"]']] },
    ] },
    { id: 'history', title: 'History', note: 'Records for one car, newest first and grouped by month, with a type filter. Records can be edited or deleted.', screens: [
      { t: 'All records', n: 'Fiat Egea', s: [['jump', 'History']] },
      { t: 'All records · full length', n: 'Every month group', s: [['jump', 'History']], h: 'auto' },
      { t: 'Filtered · MTV', n: 'Both halves are separate records', s: [['jump', 'History · filtered (MTV)']] },
      { t: 'Filter with no matches', n: 'Renault Clio · Insurance', s: [['scen', 'mixed'], ['act', '[data-act="open-car"][data-id="clio"]'], ['act', '[data-act="history"]'], ['act', '[data-act="filter"][data-f="insurance"]']] },
      { t: 'No history yet', n: 'Kasko chip disabled (no kasko)', s: [['jump', 'History · empty']] },
      { t: 'Edit record', n: 'Edit date, km and note, or delete', s: [['jump', 'Edit history record']] },
      { t: 'Record deleted', n: 'Undo snackbar', s: [['jump', 'Edit history record'], ['act', '[data-act="del-rec"]']] },
    ] },
    { id: 'edit', title: 'Edit car', note: 'The same form as Add car, prefilled, with Delete car at the end.', screens: [
      { t: 'Edit car', n: 'Prefilled form', s: [['jump', 'Edit car']] },
      { t: 'Edit car · full length', n: 'Ends with Delete car', s: [['jump', 'Edit car']], h: 'auto' },
      { t: 'Delete confirmation', n: 'Destructive dialog', s: [['jump', 'Delete car dialog']] },
      { t: 'Car deleted', n: 'Back on the list', s: [['jump', 'Delete car dialog'], ['act', '[data-act="delete-car"]']] },
    ] },
    { id: 'settings', title: 'Settings', note: 'Language, notification time and reminder status, plus About.', screens: [
      { t: 'Notifications on', n: 'Default', s: [['jump', 'Settings']] },
      { t: 'Notifications off', n: '“Turn on” opens the rationale', s: [['scen', 'minimal'], ['act', '[data-act="settings"]']] },
      { t: 'Not asked yet', n: 'Before the first car', s: [['scen', 'empty'], ['act', '[data-act="settings"]']] },
      { t: 'Türkçe selected', n: 'Formats follow the language', s: [['jump', 'Settings'], ['act', '[data-act="lang"][data-v="tr"]']] },
    ] },
  ];
  window.SCREEN_GROUPS = GROUPS;
})();

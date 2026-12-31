// Clickable prototype: every screen is a function of the state, so the page, the images and the film share it.
const KIND = {
  allergie: ['Allergies', '#ffd9d5'], mange: ['Adore manger', '#ffe9a8'], evite: ['N’aime pas', '#e6e2f1'], couleur: ['Couleurs préférées', '#d3e8fd'],
  taille: ['Tailles', '#d9ccff'], loisir: ['Passe-temps', '#c5efda'], cadeau: ['Idées cadeaux', '#ffd0df'], note: ['En vrac', '#efeaf9'],
};
const F = (id, name, nick, bd, bg, a, info) => ({ id, name, nick, bd, bg, a, info: info.map(([k, t, x]) => ({ k, t, ...x })) });
const FRIENDS = [
  F('ines', 'Inès', 'Nénette', [5, 1, 1996], '#ffc2d4', { skin: 2, hair: 'bouclé', hc: 1, eyes: 2, mouth: 'rire', face: 'cœur', top: 'rayures', topc: 0, low: 'jean', h: 164, b: 30, detail: 'boucles' },
    [['allergie', 'Arachides'], ['allergie', 'Poils de chat'], ['mange', 'Ramen'], ['mange', 'Tarte au citron'], ['evite', 'Coriandre'], ['couleur', 'Vert sapin', { c: '#1f6b4a' }], ['couleur', 'Corail', { c: '#ff6f5e' }], ['taille', 'Haut M'], ['taille', 'Pointure 38'], ['loisir', 'Escalade'], ['loisir', 'Poterie'], ['cadeau', 'Cours de tournage'], ['cadeau', 'Sac à magnésie', { ok: true }], ['note', 'Sa sœur s’appelle Lina'], ['note', 'Déteste être en retard']]),
  F('malo', 'Malo', 'Le Grand', [21, 3, 1993], '#b8def9', { skin: 0, hair: 'houppe', hc: 5, eyes: 3, beard: 'courte', mouth: 'sourire', face: 'long', top: 'veste', topc: 3, low: 'noir', h: 194, b: 25 },
    [['mange', 'Burger'], ['evite', 'Champignons'], ['couleur', 'Bleu nuit', { c: '#24326e' }], ['taille', 'Haut L'], ['taille', 'Pointure 46'], ['loisir', 'Vélo'], ['loisir', 'Jeux de société'], ['cadeau', 'Sonnette de vélo'], ['note', 'Chien : Biscotte']]),
  F('awa', 'Awa', '', [14, 6, 1997], '#ffe08a', { skin: 5, hair: 'afro', hc: 0, eyes: 0, mouth: 'sourire', glasses: 'rondes', top: 'robe', topc: 4, h: 171, b: 55, detail: 'boucles' },
    [['allergie', 'Fruits de mer'], ['mange', 'Mafé'], ['couleur', 'Violet', { c: '#8a5cf0' }], ['taille', 'Robe 42'], ['loisir', 'Photo argentique'], ['cadeau', 'Pellicules 35 mm'], ['cadeau', 'Livre de Malick Sidibé'], ['note', 'Boit son café sans sucre']]),
  F('theo', 'Théo', 'Tété', [2, 9, 1995], '#c5efda', { skin: 1, hair: 'court', hc: 2, eyes: 1, mouth: 'malin', face: 'carré', hat: 'casquette', hatc: 0, top: 'capuche', topc: 2, low: 'short', h: 176, b: 80, detail: 'taches' },
    [['allergie', 'Lactose (léger)'], ['mange', 'Barbecue coréen'], ['couleur', 'Jaune', { c: '#ffb81f' }], ['taille', 'Haut XL'], ['loisir', 'Basket'], ['loisir', 'Jeux vidéo'], ['cadeau', 'Casquette vintage']]),
  F('yasmine', 'Yasmine', 'Yaya', [30, 10, 1998], '#d9ccff', { skin: 3, eyes: 1, mouth: 'sourire', face: 'rond', hat: 'voile', hatc: 1, top: 'capuche', topc: 6, low: 'noir', h: 158, b: 40 },
    [['mange', 'Pastilla'], ['evite', 'Arachides (trop sec)'], ['couleur', 'Bleu', { c: '#3d5af1' }], ['loisir', 'Course à pied'], ['cadeau', 'Brassard de course']]),
  F('jules', 'Jules', '', [11, 12, 1990], '#ffd2ad', { skin: 1, hair: 'carré', hc: 3, eyes: 4, mouth: 'calme', face: 'long', glasses: 'carrées', top: 'tee', topc: 7, low: 'jean', h: 181, b: 45 },
    [['mange', 'Fromage'], ['couleur', 'Noir', { c: '#221a3d' }], ['loisir', 'Guitare'], ['cadeau', 'Médiators gravés'], ['note', 'Ne pas l’appeler avant 10 h']]),
];
const clone = x => JSON.parse(JSON.stringify(x));
const initial = () => ({ v: 'home', id: 'ines', tab: 'Cheveux', q: '', add: null, draft: '', hist: [], friends: clone(FRIENDS) });
const esc = s => String(s).replace(/[&<>"']/g, c => `&#${c.charCodeAt(0)};`);
const norm = s => s.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
const cm = h => `${Math.floor(h / 100)},${String(h % 100).padStart(2, '0')} m`;
const MONTHS = ['janvier', 'février', 'mars', 'avril', 'mai', 'juin', 'juillet', 'août', 'septembre', 'octobre', 'novembre', 'décembre'];
function birthday(f) {
  if (!f.bd) return null;
  const [d, m, y] = f.bd, n = new Date(), t = new Date(n.getFullYear(), n.getMonth(), n.getDate());
  let x = new Date(t.getFullYear(), m - 1, d); if (x < t) x = new Date(t.getFullYear() + 1, m - 1, d);
  return { days: Math.round((x - t) / 864e5), age: x.getFullYear() - y, text: `${d === 1 ? '1er' : d} ${MONTHS[m - 1]}` };
}
const inDays = n => n === 0 ? 'aujourd’hui' : n === 1 ? 'demain' : `dans ${n} jours`;
const ic = (d, w = 24) => `<svg class="ic" viewBox="0 0 24 24" width="${w}" height="${w}" aria-hidden="true"><path d="${d}" fill="none" stroke="currentColor" stroke-width="2.200" stroke-linecap="round" stroke-linejoin="round"/></svg>`;
const I = { back: 'M15 5l-7 7 7 7', plus: 'M12 5v14M5 12h14', find: 'M11 4a7 7 0 1 0 0 14 7 7 0 0 0 0-14M16 16l4 4', undo: 'M8 5L4 9l4 4M4 9h10a5 5 0 0 1 0 10h-3', dice: 'M5 5h14v14H5zM9 9h.01M15 15h.01M12 12h.01', gift: 'M4 11h16v9H4zM3 7h18v4H3zM12 7v13M12 7C9 1 4 5 8 7M12 7c3-6 8-2 4 0', people: 'M9 5a3.500 3.500 0 1 0 0 7 3.500 3.500 0 0 0 0-7M3 20c0-8 12-8 12 0M16 6a3 3 0 0 1 0 6M18 15c2 1 3 3 3 5', gear: 'M4 7h9M17 7h3M4 17h3M11 17h9M15 5v4M9 15v4', pen: 'M4 20l1-4L16 5l3 3L8 19zM14 7l3 3', check: 'M5 13l4 4L19 7' };

const nav = v => `<nav>${[['home', 'Amis', I.people], ['gifts', 'Cadeaux', I.gift], ['prefs', 'Réglages', I.gear]].map(([k, t, i]) => `<button data-a="go:${k}" class="${v === k ? 'on' : ''}">${ic(i)}<span>${t}</span></button>`).join('')}</nav>`;

function matches(f, q) {
  const n = norm(q).trim(), look = [`Cheveux ${NAMES.hair[f.a.hc ?? 1]}`, `Yeux ${NAMES.eyes[f.a.eyes ?? 0]}`];
  const hit = f.info.filter(i => norm(i.t).includes(n)).map(i => [KIND[i.k][0], i.t, i.k]);
  look.filter(t => norm(t).includes(n)).forEach(t => hit.push(['Physique', t, 'note']));
  if (!hit.length && norm(f.name + ' ' + f.nick).includes(n)) hit.push(['Prénom', f.nick || f.name, 'note']);
  return hit;
}
function home(S) {
  const next = S.friends.map(f => [f, birthday(f)]).filter(x => x[1]).sort((a, b) => a[1].days - b[1].days)[0];
  const res = S.q.trim() ? S.friends.map(f => [f, matches(f, S.q)]).filter(r => r[1].length) : null;
  const list = res ? (res.length ? res.map(([f, h]) => `<button class="row" data-a="open:${f.id}" style="background:${f.bg}"><i>${avatar(f.a, { crop: 'bust' })}</i><span><b>${esc(f.name)}</b>${h.map(([k, t, c]) => `<em class="${c === 'allergie' ? 'warn' : ''}">${k} : ${esc(t)}</em>`).join('')}</span></button>`).join('') : '<p class="none">Personne pour l’instant. Essaie « arachides », « vélo » ou « yeux verts ».</p>')
    : `${next ? `<button class="next" data-a="open:${next[0].id}"><i>${avatar(next[0].a, { crop: 'bust' })}</i><span><b>${esc(next[0].name)}, ${next[1].age} ans ${inDays(next[1].days)}</b><em>${(n => n > 1 ? `${n} idées cadeaux notées` : n ? '1 idée cadeau notée' : 'Aucune idée cadeau')(next[0].info.filter(i => i.k === 'cadeau').length)}</em></span></button>` : ''}
      <div class="grid">${S.friends.map(f => `<button class="card" data-a="open:${f.id}" style="background:${f.bg}">${clipIcon('#221a3d')}${avatar(f.a, { crop: 'bust' })}<b>${esc(f.name)}</b></button>`).join('')}</div>`;
  return `<header class="hd"><i class="lg">${logo()}</i><h3>Mes amis</h3><button class="rd" data-a="new" aria-label="Nouvel ami">${ic(I.plus)}</button></header>
    <label class="find">${ic(I.find, 20)}<input id="q" value="${esc(S.q)}" placeholder="Arachides, vélo, yeux verts…" aria-label="Chercher dans toutes les fiches" autocomplete="off"></label><div class="body" data-s="home">${list}</div>${nav('home')}`;
}
function friend(S) {
  const f = S.friends.find(x => x.id === S.id), b = birthday(f), a = { ...BASE, ...f.a };
  const facts = [[a.hat === 'voile' ? 'Voile' : `Cheveux ${a.hair === 'aucun' ? 'aucun' : NAMES.hair[a.hc]}`], [`Yeux ${NAMES.eyes[a.eyes]}`], [cm(a.h)]];
  return `<div class="body sheet" data-s="friend" style="--c:${f.bg}"><div class="top"><button class="rd" data-a="go:home" aria-label="Retour">${ic(I.back)}</button><button class="pill" data-a="edit">${ic(I.pen, 18)} Dessiner</button>
      <div class="who"><div><h3>${esc(f.name)}</h3>${f.nick ? `<p>« ${esc(f.nick)} »</p>` : ''}${b ? `<p><b>${b.text}</b><br>${b.age} ans ${inDays(b.days)}</p>` : ''}<ul>${facts.map(t => `<li>${t}</li>`).join('')}</ul></div><i>${avatar(f.a, { wave: S.wave || 0, sway: S.sway || 0 })}</i></div></div>
    <div class="paper">${clipIcon('#ff5a4e')}${Object.entries(KIND).map(([k, [t, c]]) => {
      const it = f.info.map((i, n) => ({ ...i, n })).filter(i => i.k === k);
      return it.length ? `<section class="${k === 'allergie' ? 'al' : ''}"><h4>${t}</h4>${k === 'cadeau' ? it.map(i => `<button class="gift ${i.ok ? 'ok' : ''}" data-a="gift:${i.n}"><u>${i.ok ? ic(I.check, 16) : ''}</u>${esc(i.t)}</button>`).join('') : `<div class="chips">${it.map(i => `<span style="background:${c}">${i.c ? `<u style="background:${i.c}"></u>` : ''}${esc(i.t)}</span>`).join('')}</div>`}</section>` : '';
    }).join('') || '<p class="none">Fiche vide. Note un premier détail !</p>'}</div></div>
    ${S.add ? `<form class="add"><div class="chips">${Object.entries(KIND).map(([k, [t, c]]) => `<button type="button" data-a="kind:${k}" class="${S.add === k ? 'on' : ''}" style="background:${c}">${t}</button>`).join('')}</div><div class="line"><input id="draft" value="${esc(S.draft)}" placeholder="Écris un détail…" aria-label="Détail à noter" autocomplete="off"><button class="rd" aria-label="Ajouter">${ic(I.check)}</button></div></form>` : `<button class="fab" data-a="kind:cadeau">${ic(I.plus, 20)} Noter un détail</button>`}`;
}
const TABS = {
  Cheveux: [['hair', 'Coupe', Object.keys(HAIR)], ['hc', 'Couleur', 'hair']],
  Visage: [['skin', 'Peau', 'skin'], ['face', 'Forme', Object.keys(FACE)], ['eyes', 'Yeux', 'eyes'], ['mouth', 'Bouche', Object.keys(MOUTH)], ['beard', 'Barbe', ['aucune', 'moustache', 'courte', 'longue']], ['detail', 'Détails', ['aucun', 'taches', 'grain', 'boucles']]],
  Corps: [['h', 'Taille', [145, 200]], ['b', 'Corpulence', [0, 100]]],
  Habits: [['top', 'Haut', ['tee', 'rayures', 'capuche', 'veste', 'robe']], ['topc', 'Couleur', 'cloth'], ['low', 'Bas', ['jean', 'noir', 'short']]],
  Accessoires: [['glasses', 'Lunettes', ['aucune', 'rondes', 'carrées', 'soleil']], ['hat', 'Tête', ['aucun', 'bonnet', 'casquette', 'bandeau', 'voile']], ['hatc', 'Couleur', 'cloth']],
};
const WORD = { taches: 'taches de rousseur', grain: 'grain de beauté', tee: 't-shirt', boucles: 'boucles d’oreilles' };
function editor(S) {
  const f = S.friends.find(x => x.id === S.id), a = { ...BASE, ...f.a };
  return `<header class="hd"><button class="rd" data-a="undo" aria-label="Annuler" ${S.hist.length ? '' : 'disabled'}>${ic(I.undo)}</button><button class="rd" data-a="random" aria-label="Au hasard">${ic(I.dice)}</button><input id="name" class="mid" value="${esc(f.name)}" maxlength="24" aria-label="Prénom" autocomplete="off"><button class="pill" data-a="open:${f.id}">Terminé</button></header>
    <div class="stage" style="background:${f.bg}"><i id="stage">${avatar(a, { blink: S.blink })}</i><span class="cm" id="cm">${cm(a.h)}</span></div>
    <div class="tabs" data-s="tabs">${Object.keys(TABS).map(t => `<button data-a="tab:${t}" class="${S.tab === t ? 'on' : ''}">${t}</button>`).join('')}</div>
    <div class="body opts" data-s="opts">${TABS[S.tab].map(([k, t, v]) => `<h4>${t}</h4>` + (typeof v === 'string' ? `<div class="sw">${PAL[v].map((c, i) => `<button data-a="set:${k}:${i}" class="${a[k] === i ? 'on' : ''}" style="background:${c}" aria-label="${t} ${i + 1}"></button>`).join('')}</div>`
      : typeof v[0] === 'number' ? `<label class="rg"><span>${k === 'h' ? 'Petit' : 'Mince'}</span><input type="range" id="r-${k}" data-r="${k}" min="${v[0]}" max="${v[1]}" value="${a[k]}" aria-label="${t}"><span>${k === 'h' ? 'Grand' : 'Large'}</span></label>`
      : `<div class="tl">${v.map(x => `<button data-a="set:${k}:${x}" class="${a[k] === x ? 'on' : ''}">${avatar({ ...a, [k]: x }, { crop: ['top', 'low'].includes(k) ? 'full' : 'bust' })}<span>${WORD[x] || x}</span></button>`).join('')}</div>`)).join('')}</div>`;
}
const gifts = S => `<header class="hd"><h3>Idées cadeaux</h3></header><div class="body" data-s="gifts">${S.friends.map(f => [f, birthday(f)]).sort((a, b) => (a[1]?.days ?? 999) - (b[1]?.days ?? 999)).map(([f, b]) => { const g = f.info.map((i, n) => ({ ...i, n })).filter(i => i.k === 'cadeau'); return g.length ? `<div class="gf" style="background:${f.bg}"><i>${avatar(f.a, { crop: 'bust' })}</i><div><b>${esc(f.name)}</b><em>${b ? `${b.text}, ${inDays(b.days)}` : ''}</em>${g.map(i => `<button class="gift ${i.ok ? 'ok' : ''}" data-a="gift:${i.n}:${f.id}"><u>${i.ok ? ic(I.check, 16) : ''}</u>${esc(i.t)}</button>`).join('')}</div></div>` : ''; }).join('')}</div>${nav('gifts')}`;
const prefs = () => `<header class="hd"><h3>Réglages</h3></header><div class="body prefs" data-s="prefs"><div class="safe"><i>${logo({ bg: '' })}</i><b>Pas de compte, rien à créer</b><p>Tes fiches restent sur ce téléphone. Personne d’autre ne les voit.</p></div>
  ${[['Sauvegarder mes fiches', 'Un fichier à garder où tu veux'], ['Reprendre une sauvegarde', 'Pour changer de téléphone'], ['Rappels d’anniversaire', '7 jours avant, puis le jour même'], ['Verrouiller Trombine', 'Empreinte ou code du téléphone'], ['Mise à jour', 'Version 0.1.0. Touche pour en chercher une plus récente.']].map(([a, b], i) => `<div class="pr"><b>${a}</b><em>${b}</em>${i === 2 || i === 3 ? '<s></s>' : ''}</div>`).join('')}</div>${nav('prefs')}`;
const SCREENS = { home, friend, editor, gifts, prefs };
const phone = S => `<div class="scr"><div class="bar"${S.v === "friend" ? ` style="background:${S.friends.find(f => f.id === S.id).bg}"` : ""}><span>9:41</span><span class="bat"></span></div>${SCREENS[S.v](S)}</div>`;

function act(S, a) {
  const [t, x, y] = a.split(':'), f = S.friends.find(z => z.id === S.id);
  const keep = () => { S.hist.push(clone(f.a)); if (S.hist.length > 40) S.hist.shift(); };
  if (t === 'go') { S.v = x; S.add = null; }
  if (t === 'open') { S.v = 'friend'; S.id = x; S.add = null; S.hist = []; }
  if (t === 'edit') { S.v = 'editor'; S.hist = []; }
  if (t === 'tab') S.tab = x;
  if (t === 'set') { keep(); f.a[x] = /^\d+$/.test(y) ? +y : y; }
  if (t === 'undo' && S.hist.length) f.a = S.hist.pop();
  if (t === 'random') { keep(); const r = v => v[Math.floor(Math.random() * v.length)]; for (const g of Object.values(TABS)) for (const [k, , v] of g) f.a[k] = typeof v === 'string' ? Math.floor(Math.random() * PAL[v].length) : typeof v[0] === 'number' ? Math.round(v[0] + Math.random() * (v[1] - v[0])) : r(v); if (Math.random() < .7) f.a.hat = 'aucun'; }
  if (t === 'gift') { const g = S.friends.find(z => z.id === (y || S.id)).info[+x]; g.ok = !g.ok; }
  if (t === 'kind') S.add = x;
  if (t === 'new') { const id = 'n' + Date.now(); S.friends.unshift({ id, name: 'Nouvel ami', nick: '', bd: null, bg: ['#ffc2d4', '#b8def9', '#ffe08a', '#c5efda', '#d9ccff'][S.friends.length % 5], a: { ...BASE }, info: [] }); S.id = id; S.v = 'editor'; S.tab = 'Cheveux'; S.hist = []; }
}
function mount(el, S, save) {
  const pos = {};
  const draw = () => {
    el.querySelectorAll('[data-s]').forEach(e => pos[e.dataset.s] = [e.scrollTop, e.scrollLeft]);
    const id = document.activeElement?.id, at = document.activeElement?.selectionStart;
    el.innerHTML = phone(S);
    el.querySelectorAll('[data-s]').forEach(e => { const p = pos[e.dataset.s]; if (p) [e.scrollTop, e.scrollLeft] = p; });
    if (id && ['q', 'draft'].includes(id)) { const i = el.querySelector('#' + id); i?.focus({ preventScroll: true }); i?.setSelectionRange(at, at); }
    save(S);
  };
  el.addEventListener('click', e => {
    const b = e.target.closest('[data-a]'); if (!b) return;
    const v = S.v, id = S.id, tab = S.tab, add = S.add; act(S, b.dataset.a);
    if (S.v !== v || S.id !== id) for (const k in pos) pos[k] = [0, 0];
    draw();
    if (S.tab !== tab) { el.querySelector('.opts').scrollTop = 0; el.querySelector('.tabs').scrollLeft = Object.keys(TABS).indexOf(S.tab) > 2 ? 400 : 0; }
    if (S.v !== v || S.id !== id) el.querySelectorAll('[data-s]').forEach(x => x.scrollTop = 0);
    if (S.add && !add) el.querySelector('#draft').focus({ preventScroll: true });
  });
  el.addEventListener('submit', e => { e.preventDefault(); const t = S.draft.trim(); if (t) { S.friends.find(f => f.id === S.id).info.push({ k: S.add, t }); S.draft = ''; } S.add = null; draw(); });
  let held = false;
  el.addEventListener('input', e => {
    if (e.target.id === 'q') { S.q = e.target.value; draw(); }
    if (e.target.id === 'draft') { S.draft = e.target.value; save(S); }
    if (e.target.id === "name") { S.friends.find(f => f.id === S.id).name = e.target.value.trim() || "Sans nom"; save(S); }
    const k = e.target.dataset.r; if (!k) return;
    const f = S.friends.find(x => x.id === S.id); if (!held) { S.hist.push(clone(f.a)); held = true; }
    f.a[k] = +e.target.value; el.querySelector('#stage').innerHTML = avatar(f.a); el.querySelector('#cm').textContent = cm(f.a.h ?? BASE.h);
  });
  el.addEventListener('change', e => { if (e.target.dataset.r) { held = false; draw(); } });
  draw(); return draw;
}

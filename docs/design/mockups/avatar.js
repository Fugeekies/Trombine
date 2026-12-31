// Draws a friend as an SVG character from a plain options object, plus the logo.
const PAL = {
  skin: ['#ffe0c8', '#f7c9a3', '#e5a877', '#c5834f', '#96592f', '#5f3820'],
  hair: ['#2a1d1a', '#5b3420', '#935a2c', '#d9a441', '#f3d48b', '#c8472b', '#a9a6b3', '#ff7eb0', '#4e7bf2'],
  eyes: ['#5b3420', '#a8743a', '#3f8f5b', '#3f86d1', '#7b8794'],
  cloth: ['#ff5a4e', '#3d5af1', '#ffb81f', '#1f9d74', '#8a5cf0', '#ffffff', '#ff9ec0', '#3a3357'],
};
const NAMES = {
  hair: ['noirs', 'bruns', 'châtains', 'blonds', 'blond clair', 'roux', 'gris', 'roses', 'bleus'],
  eyes: ['marron', 'noisette', 'verts', 'bleus', 'gris'],
};
const BASE = { skin: 1, face: 'rond', hair: 'court', hc: 1, eyes: 0, mouth: 'sourire', beard: 'aucune', detail: 'aucun', glasses: 'aucune', hat: 'aucun', hatc: 0, top: 'tee', topc: 1, low: 'jean', h: 172, b: 35 };
const INK = '#221a3d';
let uid = 0;

function mix(hex, to, k) {
  const p = (s, i) => parseInt(s.slice(i, i + 2), 16);
  return '#' + [1, 3, 5].map(i => Math.round(p(hex, i) * (1 - k) + p(to, i) * k).toString(16).padStart(2, '0')).join('');
}
const dark = (c, k = .22) => mix(c, '#2b1450', k);

const FACE = {
  rond: 'M0-41C25-41 39-24 39-1 39 25 22 41 0 41S-39 25-39-1C-39-24-25-41 0-41Z',
  long: 'M0-44C23-44 35-28 35-2 35 28 19 47 0 47S-35 28-35-2C-35-28-23-44 0-44Z',
  carré: 'M0-41C27-41 38-28 38-4L36 20C34 35 20 42 0 42S-34 35-36 20L-38-4C-38-28-27-41 0-41Z',
  cœur: 'M0-41C27-41 40-26 39-5 37 18 15 44 0 44S-37 18-39-5C-40-26-27-41 0-41Z',
};
// Each style: [behind the body, in front of the body, over the forehead]
const CAP = 'M-41 2C-47-40-26-58 2-58S47-40 41 2C39-10 36-19 30-26 12-16-12-18-29-28-36-20-39-10-41 2Z';
const PART = 'M-42 8C-49-38-28-58 0-58S49-38 42 8C39-12 26-26 4-36-6-24-34-18-42 8Z';
const bumps = (pts, r, c) => pts.map(([x, y]) => `<circle cx="${x}" cy="${y}" r="${r}" fill="${c}"/>`).join('');
// The ringlets that fall in front of the shoulders: x, y, radius
const RINGLETS = [[43, 4, 11], [47, 20, 12], [49, 37, 12], [47, 54, 11.5], [44, 69, 10.5], [42, 82, 8.5]];
const HAIR = {
  aucun: () => ['', '', ''],
  rasé: c => ['', '', `<path d="M-39-4C-42-34-22-46 0-46S42-34 39-4C36-16 32-24 24-28 8-32-8-32-24-28-32-24-36-16-39-4Z" fill="${c}" opacity=".62"/>`],
  court: c => ['', '', `<path d="${CAP}" fill="${c}"/>`],
  houppe: c => ['', '', `<path d="M-41 0C-46-26-40-40-28-46-26-66 4-78 34-68 28-64 27-60 29-57 43-48 45-26 41 0 38-14 34-22 28-27 10-24-14-24-30-30-37-20-39-10-41 0Z" fill="${c}"/><path d="M-18-46C-8-60 10-66 25-63" stroke="${mix(c, '#ffffff', .22)}" stroke-width="4" fill="none" stroke-linecap="round"/>`],
  bouclé: c => ['', bumps([[-38, -6], [38, -6], [-41, 10], [41, 10]], 13, c), bumps([[-34, -26], [-20, -40], [0, -46], [20, -40], [34, -26], [-10, -32], [10, -32], [-26, -30], [26, -30], [0, -54], [-16, -52], [16, -52]], 13, c) + bumps([[-22, -46], [2, -56], [22, -44]], 5, mix(c, '#ffffff', .16))],
  afro: c => [`<circle cx="0" cy="-20" r="61" fill="${dark(c, .15)}"/>`, `<circle cx="0" cy="-21" r="57" fill="${c}"/>`, `<path d="M-38-2C-42-30-24-46 0-46S42-30 38-2C34-16 28-25 20-28 8-31-8-31-20-28-28-25-34-16-38-2Z" fill="${c}"/>`],
  carré: c => ['', `<path d="M-46-10C-46-46-24-58 0-58S46-46 46-10L49 38C38 47 28 45 24 38L-24 38C-28 45-38 47-49 38Z" fill="${dark(c, .14)}"/>`, `<path d="M-43 14C-50-38-28-59 0-59S50-38 43 14C41 4 40-6 37-15 14-11-14-11-37-15-40-6-41 4-43 14Z" fill="${c}"/>`],
  long: c => [`<path d="M-45-14C-45-46-24-58 0-58S45-46 45-14C46 24 60 60 54 98 34 110-34 110-54 98-60 60-46 24-45-14Z" fill="${dark(c, .14)}"/>`, '', `<path d="${PART}" fill="${c}"/>`],
  'long bouclé': c => {
    const sides = pts => pts.flatMap(([x, y, r]) => [[-x, y, r], [x, y, r]]), balls = (pts, f) => pts.map(([x, y, r]) => `<circle cx="${x}" cy="${y}" r="${r}" fill="${f}"/>`).join('');
    const lock = sides(RINGLETS), coil = lock.map(([x, y, r]) => `M${x - r * .6} ${y - 1}Q${x} ${y + r * .8} ${x + r * .6} ${y - 1}`).join('');
    return [`<path d="M-46-14C-46-46-24-59 0-59S46-46 46-14L50 88H-50Z" fill="${dark(c, .2)}"/>` + balls(sides([[48, 4, 12], [53, 24, 13], [54, 46, 13], [52, 68, 13], [45, 86, 12], [30, 94, 12], [11, 96, 12]]), dark(c, .2)),
      balls(lock, c) + line(coil, dark(c, .22), 2.6),
      `<path d="${PART}" fill="${c}"/>` + balls([[-41, -8, 9], [-39, -24, 9], [-29, -38, 9], [-15, -47, 9], [1, -50, 9], [17, -47, 9], [30, -38, 9], [39, -24, 9], [41, -8, 9]], c) + line('M-31-37Q-26-46-17-48M-3-52Q6-55 14-49M-38-18Q-38-25-34-30', mix(c, '#ffffff', .22), 3)];
  },
  chignon: c => ['', `<circle cx="0" cy="-64" r="19" fill="${c}"/><path d="M-10-69C-4-76 6-76 11-70" stroke="${mix(c, '#ffffff', .22)}" stroke-width="3.5" fill="none" stroke-linecap="round"/>`, `<path d="${CAP}" fill="${c}"/><path d="M-13-54Q0-48 13-54" stroke="#ff5a4e" stroke-width="5" fill="none" stroke-linecap="round"/>`],
  queue: c => ['', `<path d="M26-46C62-58 74-20 62 20 58 38 50 44 46 48 48 20 44-4 24-24Z" fill="${dark(c, .1)}"/>`, `<path d="${PART}" fill="${c}"/>`],
  tresses: c => ['', '', `<path d="${PART}" fill="${c}"/>` + [-1, 1].map(s => [0, 1, 2, 3, 4].map(i => `<ellipse cx="${s * (43 + (i % 2) * 2)}" cy="${12 + i * 15}" rx="${10 - i * .7}" ry="10" fill="${i % 2 ? dark(c, .14) : c}"/>`).join('') + `<rect x="${s * 44 - 7}" y="80" width="14" height="6" rx="3" fill="#ffb81f"/>`).join('')],
};
const MOUTH = {
  sourire: '<path d="M-12 21Q0 33 12 21" fill="none" stroke="#7a2436" stroke-width="3.6" stroke-linecap="round"/>',
  rire: '<path d="M-14 19H14C13 34-13 34-14 19Z" fill="#7a2436"/><path d="M-11 19H11V22.500Q0 25-11 22.500Z" fill="#fff"/><path d="M-7 29Q0 25 7 29 0 32-7 29Z" fill="#ff7d86"/>',
  malin: '<path d="M-9 24Q4 29 13 19" fill="none" stroke="#7a2436" stroke-width="3.600" stroke-linecap="round"/>',
  calme: '<path d="M-9 24H9" fill="none" stroke="#7a2436" stroke-width="3.600" stroke-linecap="round"/>',
};
const line = (d, c, w) => `<path d="${d}" fill="none" stroke="${c}" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round"/>`;

// opt: { crop: 'bust' | 'full', wave: 0..1, sway: degrees, blink: bool }
function avatar(src, opt = {}) {
  const o = { ...BASE, ...src }, id = 'v' + ++uid;
  const skin = PAL.skin[o.skin], sk2 = dark(skin, .16), hc = PAL.hair[o.hc], top = PAL.cloth[o.topc], hat = PAL.cloth[o.hatc];
  const k = (o.h - 145) / 55, b = o.b / 100;
  const legs = 80 + k * 46, torso = 82 + k * 18, hip = 388 - legs, sh = hip - torso, cy = sh - 42;
  const s = 29 + b * 17, w = 23 + b * 33, lw = 19 + b * 11, lx = 10 + b * 8, aw = 15 + b * 8;
  const X = 100, P = (x, y) => `${(X + x).toFixed(1)} ${y.toFixed(1)}`;
  const hijab = o.hat === 'voile', dress = o.top === 'robe', long = !['tee', 'robe'].includes(o.top);
  const lowC = o.low === 'jean' ? '#46619e' : o.low === 'noir' ? '#33294f' : '#d9a86c';
  let [back, mid, front] = (HAIR[hijab ? 'aucun' : o.hair] || HAIR.court)(hc);
  if (['bonnet', 'casquette'].includes(o.hat) && ['houppe', 'chignon'].includes(o.hair)) [back, mid, front] = HAIR.court(hc);

  const leg = q => {
    const x = q * lx, short = o.low === 'short' || dress;
    return line(`M${P(x, hip)}L${P(x, 374)}`, skin, lw * .72)
      + (dress ? '' : line(`M${P(x, hip)}L${P(x, short ? hip + legs * .36 : 372)}`, q > 0 ? dark(lowC, .14) : lowC, lw))
      + `<path d="M${P(x - 9, 372)}h18c1 6 ${q > 0 ? '10 7 10 16' : '1 10 1 16'}h-${q > 0 ? 29 : 29}c0-9 ${q > 0 ? '1-10 1-16' : '9-10 10-16'}Z" fill="${INK}"/>`;
  };
  const arm = q => {
    const wv = q > 0 ? (opt.wave || 0) : 0, out = Math.max(s, w) + 7;
    const S = [q * (s - 5), sh + 14];
    const E = [q * (out + wv * 14), sh + torso * .52 - wv * torso * .1], H = [q * (out - 2 + wv * (26 + (opt.sway || 0))), hip + 6 - wv * (torso + 32)];
    const c = q > 0 ? dark(top, .12) : top, m = [(S[0] + E[0]) / 2 + q * 2, (S[1] + E[1]) / 2 + 4];
    return line(`M${P(...S)}L${P(...E)}L${P(...H)}`, skin, aw * .74) + `<circle cx="${X + H[0]}" cy="${H[1]}" r="${aw * .5}" fill="${skin}"/>`
      + (long ? line(`M${P(...S)}L${P(...E)}L${P(E[0] + (H[0] - E[0]) * .72, E[1] + (H[1] - E[1]) * .72)}`, c, aw) : line(`M${P(...S)}L${P(...m)}`, c, aw + 1));
  };
  const hem = dress ? hip + legs * .4 : hip + 6, hw = dress ? w + 16 : w;
  const body = `M${P(-13, sh)}C${P(-s, sh + 1)} ${P(-s - 3, sh + 8)} ${P(-s - 1, sh + 24)}C${P(-w, sh + torso * .55)} ${P(-w, hip - 14)} ${P(-hw, hem)}Q${P(0, hem + 7)} ${P(hw, hem)}C${P(w, hip - 14)} ${P(w, sh + torso * .55)} ${P(s + 1, sh + 24)}C${P(s + 3, sh + 8)} ${P(s, sh + 1)} ${P(13, sh)}Q${P(0, sh + 12)} ${P(-13, sh)}Z`;
  let deco = '';
  const t2 = dark(top, .2), li = mix(top, top === '#ffffff' ? '#3d5af1' : '#ffffff', .75);
  if (o.top === 'rayures') deco = [0, 1, 2, 3, 4].map(i => `<rect x="20" y="${sh + 26 + i * 16}" width="160" height="7" fill="${li}"/>`).join('');
  if (o.top === 'capuche') deco = `<path d="M${P(-19, hip - 30)}L${P(19, hip - 30)}L${P(25, hip - 8)}L${P(-25, hip - 8)}Z" fill="${t2}"/>` + line(`M${P(-7, sh + 8)}V${sh + 30}M${P(7, sh + 8)}V${sh + 26}`, li, 3);
  if (o.top === 'veste') deco = `<path d="M${P(-13, sh)}L${P(-9, hem + 8)}L${P(9, hem + 8)}L${P(13, sh)}Q${P(0, sh + 12)} ${P(-13, sh)}Z" fill="#fff"/>` + line(`M${P(-13, sh)}L${P(-9, hem)}M${P(13, sh)}L${P(9, hem)}`, t2, 4);
  const hood = o.top === 'capuche' ? `<path d="M${P(-31, sh + 9)}C${P(-34, sh - 18)} ${P(34, sh - 18)} ${P(31, sh + 9)}Q${P(0, sh + 26)} ${P(-31, sh + 9)}Z" fill="${t2}"/>` : '';

  const eye = q => opt.blink ? line(`M${q * 15 - 6} 1Q${q * 15} 5 ${q * 15 + 6} 1`, INK, 3)
    : `<ellipse cx="${q * 15}" cy="0" rx="7.500" ry="8.500" fill="#fff"/><circle cx="${q * 15 + .8}" cy="1" r="5.300" fill="${PAL.eyes[o.eyes]}"/><circle cx="${q * 15 + .8}" cy="1" r="2.700" fill="#1c1430"/><circle cx="${q * 15 - 1.200}" cy="-1.500" r="1.700" fill="#fff"/>`;
  const br = hijab ? '#4a2f24' : dark(hc, .25);
  const beards = {
    moustache: `<path d="M0 15C-6 10-16 13-19 21-11 22-4 21 0 18 4 21 11 22 19 21 16 13 6 10 0 15Z" fill="${hc}"/>`,
    courte: `<g clip-path="url(#${id}f)"><path d="M-42-2C-34 8-28 15-18 15-8 10 8 10 18 15 28 15 34 8 42-2V60H-42Z" fill="${hc}"/></g>`,
    longue: `<path d="M-39-2C-34 8-28 15-18 15-8 10 8 10 18 15 28 15 34 8 39-2 42 34 26 66 0 68-26 66-42 34-39-2Z" fill="${hc}"/>`,
  };
  const smile = ['courte', 'longue'].includes(o.beard) ? `<ellipse cx="0" cy="24" rx="17" ry="9" fill="${skin}"/>` : '';
  const gl = { rondes: [-1, 1].map(q => `<circle cx="${q * 16}" cy="1" r="13" fill="#fff" fill-opacity=".18"/>`).join(''), carrées: [-1, 1].map(q => `<rect x="${q * 16 - 13}" y="-10" width="26" height="21" rx="5" fill="#fff" fill-opacity=".18"/>`).join(''), soleil: [-1, 1].map(q => `<path d="M${q * 16 - 14}-9h28v8c0 16-28 16-28 0Z" fill="#2b2146"/><path d="M${q * 16 - 7}-5l-3 7" stroke="#fff" stroke-opacity=".6" stroke-width="2.500" stroke-linecap="round"/>`).join('') }[o.glasses];
  const hats = {
    bonnet: `<path d="M-43-16C-46-52-24-68 0-68S46-52 43-16Z" fill="${hat}"/><path d="M12-66C32-60 44-44 43-16H26C28-38 24-56 12-66Z" fill="${dark(hat, .16)}"/><rect x="-46" y="-28" width="92" height="17" rx="8" fill="${mix(hat, '#ffffff', .3)}"/><circle cx="0" cy="-71" r="10" fill="${mix(hat, '#ffffff', .3)}"/>`,
    casquette: `<path d="M-42-16C-45-50-24-62 0-62S45-50 42-16Z" fill="${hat}"/><path d="M-42-20C-20-28 20-28 42-20 60-18 68-12 66-7 40-14-10-16-42-13Z" fill="${dark(hat, .25)}"/>`,
    voile: `<path fill-rule="evenodd" d="M0-56C34-56 49-30 47 2 46 24 54 40 48 54 30 68-30 68-48 54-54 40-46 24-47 2-49-30-34-56 0-56ZM0-33C-22-33-33-20-32 2-31 24-16 38 0 38S31 24 32 2C33-20 22-33 0-33Z" fill="${hat}"/><path d="M-44 44C-20 58 14 56 40 30 44 44 50 48 48 54 30 68-30 68-48 54Z" fill="${dark(hat, .16)}"/>`,
    bandeau: `<path d="M-41-14C-36-28-20-36 0-36S36-28 41-14L42-25C34-42 18-48 0-48S-34-42-42-25Z" fill="${hat}"/>`,
  };
  const head = `<g transform="translate(${X} ${cy})">${hijab ? '' : [-1, 1].map(q => `<circle cx="${q * 38}" cy="4" r="8" fill="${q > 0 ? sk2 : skin}"/>`).join('')}
    <path d="${FACE[o.face]}" fill="${skin}"/><g clip-path="url(#${id}f)"><path d="M16-50C32-20 32 22 4 50H60V-50Z" fill="${sk2}" opacity=".55"/><circle cx="-24" cy="14" r="8" fill="#ff5a4e" opacity=".22"/><circle cx="25" cy="14" r="8" fill="#ff5a4e" opacity=".22"/></g>
    ${beards[o.beard] || ''}${smile}${o.detail === 'taches' ? [[-26, 10], [-20, 13], [-23, 17], [20, 13], [26, 10], [23, 17], [-15, 10], [15, 10]].map(([x, y]) => `<circle cx="${x}" cy="${y}" r="1.700" fill="#a4552a" opacity=".75"/>`).join('') : ''}${o.detail === 'grain' ? '<circle cx="19" cy="20" r="2.300" fill="#4a2a1c"/>' : ''}
    ${eye(-1)}${eye(1)}${line('M-22-14Q-15-19-8-15M8-15Q15-19 22-14', br, 3.6)}${line('M-2 8Q1 15 5 11', dark(skin, .34), 3)}
    <g${o.beard === 'moustache' ? ' transform="translate(0 4)"' : ''}>${o.skin > 3 ? MOUTH[o.mouth].replace('stroke="#7a2436"', 'stroke="#dd7277"') : MOUTH[o.mouth]}</g>
    ${front}${o.detail === 'boucles' && !hijab ? '<circle cx="-39" cy="15" r="4" fill="#ffb81f"/><circle cx="39" cy="15" r="4" fill="#ffb81f"/>' : ''}${gl ? `<g stroke="${INK}" stroke-width="3">${gl}<path d="M-3-1Q0-4 3-1M-29-2L-38-4M29-2L38-4" fill="none"/></g>` : ''}${hats[o.hat] || ''}</g>`;
  const vb = opt.crop === 'bust' ? `32 ${(cy - 87).toFixed(1)} 136 145` : '0 0 200 400';
  return `<svg viewBox="${vb}" role="img" aria-label="Personnage dessiné"><defs><clipPath id="${id}f"><path d="${FACE[o.face]}"/></clipPath><clipPath id="${id}b"><path d="${body}"/></clipPath></defs>
    ${opt.crop === 'bust' ? '' : `<ellipse cx="104" cy="389" rx="${46 + b * 20}" ry="6" fill="${INK}" opacity=".16"/>`}
    <g transform="translate(${X} ${cy})">${back}</g>${leg(-1)}${leg(1)}${opt.wave ? '' : arm(1)}${arm(-1)}
    <path d="${body}" fill="${top}"/><g clip-path="url(#${id}b)">${deco}<path d="M${P(s * .5, sh - 4)}C${P(s * .75, sh + 40)} ${P(w * .6, hip - 20)} ${P(w * .55, hem + 10)}H200V${sh - 4}Z" fill="${INK}" opacity=".13"/></g>
    ${hood}${line(`M${P(0, sh - 6)}V${sh + 5}`, sk2, 20)}${opt.wave ? arm(1) : ''}<g transform="translate(${X} ${cy})">${mid}</g>${head}</svg>`;
}

const CLIP = 'M0 22V-16A13 13 0 0 1 26-16V30A20 20 0 0 1-14 30V-18';
// size-independent logo: a smiling face wearing a paper clip as a hair clip
function logo(opt = {}) {
  const { bg = '#3d5af1', face = '#ffd23f', ink = INK, clip = '#ffffff', r = 116 } = opt;
  return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" role="img" aria-label="Logo Trombine">${bg ? `<rect width="512" height="512" rx="${r}" fill="${bg}"/>` : ''}
<path d="M109 236H403V300H109Z" fill="${face}"/><circle cx="112" cy="300" r="32" fill="${face}"/><circle cx="400" cy="300" r="32" fill="${face}"/>
<path d="M256 128C352 128 400 192 400 284 400 380 338 446 256 446S112 380 112 284C112 192 160 128 256 128Z" fill="${face}"/>
<path d="M104 288C84 150 150 70 268 72 296 72 318 62 332 46 350 66 352 88 344 104 400 134 424 200 408 288 398 246 382 218 356 200 290 226 206 218 160 184 130 212 112 246 104 288Z" fill="${ink}"/>
<ellipse cx="200" cy="292" rx="17" ry="22" fill="${ink}"/><ellipse cx="312" cy="292" rx="17" ry="22" fill="${ink}"/>
<path d="M190 356Q256 416 322 356" fill="none" stroke="${ink}" stroke-width="22" stroke-linecap="round"/>
<g transform="translate(318 146) rotate(58) scale(1.350)"><path d="${CLIP}" fill="none" stroke="${clip}" stroke-width="10.500" stroke-linecap="round"/></g></svg>`;
}
const clipIcon = c => `<svg class="clip" viewBox="-20 -36 52 94" aria-hidden="true"><path d="${CLIP}" fill="none" stroke="${c}" stroke-width="6" stroke-linecap="round"/></svg>`;

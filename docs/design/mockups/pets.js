// Draws an animal as an SVG from a plain options object, in the style of avatar.js (uses mix, dark, line, INK and PAL).
const FUR = ['#3b3444', '#6b4226', '#a8672f', '#d9793a', '#e8b46a', '#f4dfba', '#a5a2ad', '#fffaf2'];
const PET_EYES = ['#5b3420', '#d99a2b', '#3f8f5b', '#3f86d1', '#2a2036'];
const PET_BASE = { kind: 'chien', ears: 0, coat: 'uni', c1: 2, c2: 7, fur: 'court', eyes: 0, muzzle: 'classique', mouth: 'content', wear: 'aucun', wearc: 0, size: 50, b: 40 };
// Head outline, eyes (x, y), ear styles, how wide the body is, where the head sits.
const PETS = {
  chien: { name: 'Chien', head: 'M0-43C25-43 41-28 41-5 41 20 26 41 0 41S-41 20-41-5C-41-28-25-43 0-43Z', eye: [16, -6], ears: ['tombantes', 'dressées', 'pliées'], cy: 82, w: 34 },
  chat: { name: 'Chat', head: 'M0-39C25-39 43-24 43 0 43 23 25 37 0 37S-43 23-43 0C-43-24-25-39 0-39Z', eye: [18, -3], ears: ['pointues', 'pliées', 'touffues'], cy: 86, w: 29 },
  lapin: { name: 'Lapin', head: 'M0-39C22-39 35-24 36-2 37 22 23 38 0 38S-37 22-36-2C-35-24-22-39 0-39Z', eye: [19, -4], ears: ['dressées', 'tombantes', 'une pliée'], cy: 102, w: 31 },
  hamster: { name: 'Hamster', head: 'M0-38C22-38 36-26 40-6 50 6 48 36 24 40 10 43-10 43-24 40-48 36-50 6-40-6-36-26-22-38 0-38Z', eye: [17, -8], ears: ['rondes'], cy: 118, w: 46 },
  cobaye: { name: 'Cochon d’Inde', head: 'M0-42C24-42 40-30 42-6 44 22 28 42 0 42S-44 22-42-6C-40-30-24-42 0-42Z', eye: [23, -7], ears: ['pétales'], cy: 124, w: 54 },
};
const COATS = ['uni', 'ventre clair', 'flamme', 'taches', 'rayures', 'masque'];
// Pugs and bulldogs, Persian cats: only these two can have a flat face.
const MUZZLES = { chien: ['classique', 'écrasé'], chat: ['classique', 'écrasé'] };


function petEars(o, q, f1, f2, inner) {
  const s = `transform="scale(${q} 1)"`, d = dark(f1, .16), g = (a, b = '') => `<g ${s}><path d="${a}" fill="${q > 0 ? d : f1}"/>${b}</g>`, i = (a, c = inner) => `<path d="${a}" fill="${c}"/>`;
  const k = PETS[o.kind].ears[o.ears] || PETS[o.kind].ears[0];
  if (o.kind === 'chien') return {
    tombantes: ['', g('M22-39C42-44 57-30 58-6 59 14 52 27 43 25 34 23 36 6 34-8 32-20 26-28 22-39Z')],
    dressées: [g('M12-36C16-58 28-76 38-74 48-72 50-40 41-16Z', i('M22-40C25-54 31-63 36-62 41-60 42-40 37-26Z')), ''],
    pliées: ['', g('M14-39C20-58 40-60 46-50 54-38 58-24 52-20 44-17 40-26 36-24 28-30 20-34 14-39Z')],
  }[k];
  if (o.kind === 'chat') return {
    pointues: [g('M8-34L31-69C34-73 38-72 39-67L43-10Z', i('M20-37L32-56 36-24Z')), ''],
    pliées: ['', g('M9-37L30-55C36-57 44-50 45-42L43-17C38-15 32-19 28-24Z')],
    touffues: [g('M8-34L33-74C36-80 40-78 40-71L43-10Z', i('M20-37L33-60 37-24Z') + i('M18-34C26-40 28-48 29-54 31-44 35-38 37-24Z', mix(f1, '#ffffff', .55))), ''],
  }[k];
  if (o.kind === 'lapin') {
    const up = [g('M4-34C0-66 6-101 19-101 33-101 35-62 27-28Z', i('M12-40C10-66 13-90 19-90 26-90 27-62 22-38Z')), ''], lop = ['', g('M16-36C34-50 55-36 57-8 58 18 54 40 44 41 33 41 34 18 32-2 31-16 24-26 16-36Z')];
    return k === 'dressées' ? up : k === 'tombantes' ? lop : q < 0 ? up : [g('M4-34C2-56 6-74 18-80 32-84 52-74 58-56 60-48 52-46 46-50 38-56 32-54 28-28Z', i('M18-79C32-84 52-74 58-56 60-48 52-46 46-50 40-62 30-72 18-79Z')), ''];
  }
  if (o.kind === 'hamster') return [`<g ${s}><circle cx="29" cy="-34" r="14" fill="${q > 0 ? d : f1}"/><circle cx="30" cy="-33" r="8" fill="${inner}"/></g>`, ''];
  return [g('M26-34C40-46 60-36 60-18 60-6 50-4 40-10Z', i('M34-30C44-36 54-30 54-19 54-12 48-12 42-15Z')), ''];
}

function pet(src, opt = {}) {
  const o = { ...PET_BASE, ...src }, K = PETS[o.kind], id = 'p' + ++uid, small = ['hamster', 'cobaye'].includes(o.kind);
  const f1 = FUR[o.c1], f2 = FUR[o.c2], d1 = dark(f1, .16), wear = PAL.cloth[o.wearc], pink = '#f2a0a4', inner = mix(f1, '#f08f98', .6), nose = o.kind === 'chien' ? (o.c1 === 7 ? '#4a3a44' : INK) : '#e0707a';
  const two = o.coat !== 'uni' && o.coat !== 'rayures', mask = o.coat === 'masque', light = two && !mask && o.coat !== "taches" ? f2 : mix(f1, '#ffffff', o.c1 === 0 ? .2 : .42), long = o.fur === 'long', flat = o.muzzle === 'écrasé' && !!MUZZLES[o.kind], dog = o.kind === 'chien';
  const cy = K.cy, w = K.w + o.b / 100 * (small ? 10 : 16), G = 226, P = (x, y) => `${(100 + x).toFixed(1)} ${y.toFixed(1)}`, B = (c, r = '') => `fill="${c}"${r}`;
  const top = cy + (small ? 14 : 24), hw = w + (small ? 4 : 13);
  const body = small ? `M${P(-w * .62, top)}C${P(-w - 14, top + 14)} ${P(-w - 14, G - 2)} ${P(-w * .6, G - 2)}H${100 + w * .6}C${P(w + 14, G - 2)} ${P(w + 14, top + 14)} ${P(w * .62, top)}Z`
    : `M${P(-w * .7, top)}C${P(-w - 2, top + 26)} ${P(-w, G - 58)} ${P(-hw, G - 34)}C${P(-hw - 7, G - 12)} ${P(-hw + 2, G - 2)} ${P(-hw + 18, G - 2)}H${100 + hw - 18}C${P(hw - 2, G - 2)} ${P(hw + 7, G - 12)} ${P(hw, G - 34)}C${P(w, G - 58)} ${P(w + 2, top + 26)} ${P(w * .7, top)}Z`;
  const tailC = o.coat === 'flamme' ? f2 : d1;
  const tail = o.kind === 'chien' ? line(`M${P(hw - 8, G - 18)}C${P(hw + 26, G - 18)} ${P(hw + 32, G - 44)} ${P(hw + 22, G - 66)}`, d1, long ? 21 : 12) + (two ? line(`M${P(hw + 26, G - 54)}L${P(hw + 22, G - 66)}`, tailC, long ? 21 : 12) : '')
    : o.kind === 'chat' ? line(`M${P(hw - 10, G - 12)}C${P(hw + 38, G - 8)} ${P(hw + 36, G - 48)} ${P(hw + 20, G - 60)}C${P(hw + 8, G - 72)} ${P(hw + 18, G - 92)} ${P(hw + 30, G - 88)}`, d1, long ? 20 : 11)
    : o.kind === 'lapin' ? `<circle cx="${100 + hw + 3}" cy="${G - 24}" r="13" fill="${two ? f2 : light}"/>` : '';
  // Long fur: locks all along the body, behind it, and a few strands on it
  const H = G - top, edge = small ? [[.16, w * .8 + 6.7], [.345, w * .88 + 9.6], [.55, w * .9 + 10.5], [.75, w * .88 + 9.6], [.9, w * .8 + 6.7]]
    : [[.08, w * .82], [.21, w * .97], [.34, w], [.47, w + 1], [.6, hw - 6], [.73, hw + 1], [.86, hw + 3]];
  const locks = q => {
    const at = i => [edge[i][1], top + edge[i][0] * H], [x0, y0] = at(0), low = y => Math.min(y, G - 1);
    return `M${P(q * (x0 - 14), y0 - 8)}L${P(q * (x0 - 2), y0 - 5)}` + edge.map((_, i) => {
      const [x, y] = at(i), [nx, ny] = i < edge.length - 1 ? at(i + 1) : [x - 6, y + 14];
      return `Q${P(q * (x + 9), low(y + 5))} ${P(q * (x + 11), low(y + 20))}Q${P(q * (x + 5), low(y + 14))} ${P(q * (nx - 1), low(ny - 1))}`;
    }).join('') + `L${P(q * (x0 - 14), G - 8)}Z`;
  };
  const shag = long ? `<path d="${locks(-1)}" fill="${f1}"/><path d="${locks(1)}" fill="${d1}"/>` : '';
  const strands = long ? line([[-.72, .3], [-.8, .52], [-.66, .7], [.7, .34], [.8, .55], [.68, .72]].map(([x, y]) => `M${P(x * w, top + y * H)}q${x < 0 ? -4 : 4} 7 ${x < 0 ? -1 : 1} 14`).join(''), dark(f1, .24), 2.4) : '';
  // Fur markings of the body, clipped to it
  const belly = `<ellipse cx="100" cy="${top + (small ? 46 : 36)}" rx="${w * (small ? .72 : .6)}" ry="${small ? 44 : 40}" fill="${light}"/>`;
  const stripes = o.coat === 'rayures' ? [0, 1, 2].map(i => [-1, 1].map(q => line(`M${P(q * (w + 16), top + 30 + i * 17)}Q${P(q * (w - 4), top + 36 + i * 17)} ${P(q * (w - 14), top + 31 + i * 17)}`, dark(f1, .42), 6)).join('')).join('') : '';
  const spots = o.coat === 'taches' ? `<ellipse cx="${100 - w * .8}" cy="${top + 44}" rx="17" ry="22" fill="${f2}"/><ellipse cx="${100 + w * .75}" cy="${top + (small ? 26 : 58)}" rx="19" ry="17" fill="${f2}"/>` : '';
  const marks = (['ventre clair', 'flamme'].includes(o.coat) || small && o.coat !== 'taches' ? belly : '') + stripes + spots + strands;
  // Feet
  const sock = ['ventre clair', 'flamme'].includes(o.coat) ? f2 : f1, toes = (x, y) => line(`M${x - 4} ${y - 5}v5M${x + 4} ${y - 5}v5`, dark(sock, .4), 2);
  let feet;
  if (small) feet = [-1, 1].map(q => `<ellipse cx="${100 + q * w * .42}" cy="${G - 1}" rx="12" ry="6" fill="${pink}"/>`).join('') + (o.kind === 'hamster' ? [-1, 1].map(q => `<ellipse cx="${100 + q * 13}" cy="${top + 34}" rx="7" ry="6" fill="${pink}"/>`).join('') : [-1, 1].map(q => `<ellipse cx="${100 + q * 19}" cy="${G - 3}" rx="10" ry="6" fill="${dark(pink, .06)}"/>`).join(''));
  else {
    const hind = [-1, 1].map(q => `<ellipse cx="${100 + q * (hw - 9)}" cy="${G - 7}" rx="${o.kind === 'lapin' ? 21 : 17}" ry="9" fill="${q > 0 ? dark(sock, .14) : sock}"/>`).join('');
    const x = 9 + o.b * .05, leg = q => `<path d="M${P(q * x - 9, G - 54)}L${P(q * x - 9.500, G - 12)}C${P(q * x - 13, G + 2)} ${P(q * x + 13, G + 2)} ${P(q * x + 9.500, G - 12)}L${P(q * x + 9, G - 54)}C${P(q * x + 9, G - 68)} ${P(q * x - 9, G - 68)} ${P(q * x - 9, G - 54)}Z" fill="${q > 0 ? dark(f1, .11) : f1}"/>` + (sock !== f1 ? `<path d="M${P(q * x - 9.500, G - 22)}V${G - 12}C${P(q * x - 13, G + 2)} ${P(q * x + 13, G + 2)} ${P(q * x + 9.500, G - 12)}V${G - 22}Z" fill="${q > 0 ? dark(sock, .1) : sock}"/>` : '') + toes(100 + q * x, G - 2);
    const feather = q => long ? `<path d="M${P(q * x - 9, G - 36)}L${P(q * x - 12, G - 13)}L${P(q * x - 6, G - 18)}L${P(q * x - 1, G - 11)}L${P(q * x + 4, G - 18)}L${P(q * x + 11, G - 13)}L${P(q * x + 9, G - 36)}Z" fill="${q > 0 ? dark(sock, .11) : sock}"/>` : '';
    feet = hind + leg(1) + feather(1) + leg(-1) + feather(-1);
  }
  const chest = long ? `<path d="M${P(-w * .8, top + 2)}C${P(-w * .9, top + 20)} ${P(-18, top + 26)} ${P(-15, top + 40)}L${P(-5, top + 34)}L${P(0, top + 50)}L${P(6, top + 34)}L${P(15, top + 40)}C${P(18, top + 26)} ${P(w * .9, top + 20)} ${P(w * .8, top + 2)}Z" fill="${light}"/>` : '';
  // Head
  const [ex, ey] = flat ? (dog ? [20, -4] : [19, 0]) : K.eye, ears = [-1, 1].map(q => petEars(o, q, mask || o.coat === 'taches' && q > 0 ? f2 : f1, f2, inner)), dot = o.kind === 'hamster' || o.kind === 'cobaye';
  const eye = q => opt.blink ? line(`M${q * ex - 6} ${ey}Q${q * ex} ${ey + 5} ${q * ex + 6} ${ey}`, INK, 3)
    : dot && o.eyes === 4 ? `<ellipse cx="${q * ex}" cy="${ey}" rx="6.500" ry="7.500" fill="#1c1430"/><circle cx="${q * ex - 2}" cy="${ey - 2.500}" r="2.200" fill="#fff"/>`
    : `<ellipse cx="${q * ex}" cy="${ey}" rx="8" ry="9" fill="#fff"/><circle cx="${q * ex + .8}" cy="${ey + 1}" r="6.300" fill="${PET_EYES[o.eyes]}"/>${o.kind === 'chat' ? `<ellipse cx="${q * ex + .8}" cy="${ey + 1}" rx="2.200" ry="5" fill="#1c1430"/>` : `<circle cx="${q * ex + .8}" cy="${ey + 1}" r="3.400" fill="#1c1430"/>`}<circle cx="${q * ex - 1.500}" cy="${ey - 2}" r="2" fill="#fff"/>`;
  const snoutC = mask ? f2 : light, blob = (x, y, rx, ry) => `<ellipse cx="${x}" cy="${y}" rx="${rx}" ry="${ry}" fill="${snoutC}"/>`;
  const flatMuzzle = dog ? blob(0, 8, 19, 13) + blob(-12, 17, 17, 14) + blob(12, 17, 17, 14) : blob(0, 5, 11, 8) + blob(-9, 12, 14, 11) + blob(9, 12, 14, 11);
  const muzzle = flat ? flatMuzzle : { chien: `<ellipse cx="0" cy="17" rx="23" ry="18" fill="${snoutC}"/>`, chat: `<ellipse cx="-8" cy="15" rx="12" ry="10" fill="${snoutC}"/><ellipse cx="8" cy="15" rx="12" ry="10" fill="${snoutC}"/>`, lapin: `<ellipse cx="-7" cy="16" rx="11" ry="10" fill="${snoutC}"/><ellipse cx="7" cy="16" rx="11" ry="10" fill="${snoutC}"/>`, hamster: `<ellipse cx="-24" cy="20" rx="22" ry="17" fill="${snoutC}"/><ellipse cx="24" cy="20" rx="22" ry="17" fill="${snoutC}"/><ellipse cx="0" cy="18" rx="16" ry="12" fill="${snoutC}"/>`, cobaye: `<ellipse cx="0" cy="20" rx="21" ry="17" fill="${snoutC}"/>` }[o.kind];
  const ny = o.kind === 'chien' ? 8 : 9, my = flat ? (dog ? 11 : 9) : ny + (o.kind === 'chien' ? 8 : 6), lip = (o.coat === "taches" || !two ? o.c1 : o.c2) === 0 ? '#e9c9cf' : '#7a2436';
  // Folds above a nose set between the eyes
  const fold = mask ? dark(f2, .35) : o.coat === 'flamme' ? dark(f2, .25) : dark(f1, .3);
  const flatNose = dog ? line('M-13-3Q-9-11 0-11 9-11 13-3M-8-21Q0-26 8-21', fold, 2.6) + `<path d="M-8 0C-8-4 8-4 8 0 8 5 3 7 0 7S-8 5-8 0Z" fill="${nose}"/><ellipse cx="-3" cy="-.5" rx="2.6" ry="1.3" fill="#fff" opacity=".5"/>` + line('M0 7V14', lip, 2.6)
    : line('M-7-3Q0-8 7-3', fold, 2) + `<path d="M-4.500 0C-4.500-2 4.500-2 4.500 0 4.500 3 1 5 0 5S-4.500 3-4.500 0Z" fill="${nose}"/>` + line('M0 5V11', lip, 2.2);
  const snout = flat ? flatNose : o.kind === 'chien' ? `<path d="M-9 3C-9-1 9-1 9 3 9 9 3 13 0 13S-9 9-9 3Z" fill="${nose}"/><ellipse cx="-3" cy="3.500" rx="3" ry="1.600" fill="#fff" opacity=".5"/>` : `<path d="M-5 6C-5 4 5 4 5 6 5 9 1 12 0 12S-5 9-5 6Z" fill="${nose}"/>`;
  const mouths = { content: line(`M-11 ${my + 4}Q-6 ${my + 11} 0 ${my + 3}Q6 ${my + 11} 11 ${my + 4}`, lip, 3), langue: `<path d="M-6 ${my + 7}H6V${my + 15}C6 ${my + 23}-6 ${my + 23}-6 ${my + 15}Z" fill="#ff7d86"/>` + line(`M0 ${my + 9}v6`, '#d9545f', 2) + line(`M-11 ${my + 4}Q-6 ${my + 11} 0 ${my + 3}Q6 ${my + 11} 11 ${my + 4}`, lip, 3), calme: line(`M0 ${my - 2}v5M-6 ${my + 6}Q0 ${my + 3} 6 ${my + 6}`, lip, 3) };
  const teeth = o.kind === 'lapin' && o.mouth === 'content' ? `<path d="M-4 ${my + 5}h8v6q-4 2-8 0Z" fill="#fff" stroke="${lip}" stroke-width="1"/>` : '';
  const whisk = o.kind === 'chien' ? '' : [-1, 1].map(q => line(`M${q * 22} 13L${q * 47} 8M${q * 22} 18L${q * 47} 20`, mix(f1, o.c1 === 0 ? '#ffffff' : INK, .45), 1.800)).join('');
  const hm = o.coat === 'flamme' ? `<path d="M-5-46H5C6-20 16-4 24 10 24 30 12 46 0 46S-24 30-24 10C-16-4-6-20-5-46Z" fill="${f2}"/>` : o.coat === 'taches' ? `<path d="M4-46H50V14C34 18 20 12 10 2 4-8 2-30 4-46Z" fill="${f2}"/>`
    : o.coat === 'rayures' ? line('M0-40V-25M-11-38L-9-27M11-38L9-27M-42 2L-31 5M-41 12L-31 13M42 2L31 5M41 12L31 13', dark(f1, .42), 5)
    : mask ? `<ellipse cx="0" cy="14" rx="${dog ? 31 : 27}" ry="${dog ? 27 : 24}" fill="${f2}"/>` : '';
  const cheeks = long ? [-1, 1].map(q => `<path transform="scale(${q} 1)" d="M34-14C44-6 50 2 56 4 50 8 50 12 54 19 46 19 44 23 45 30 36 29 24 34 16 32Z" fill="${q > 0 ? d1 : f1}"/>`).join('') : '';
  const tuft = long ? `<path d="M-14-36C-14-48-6-54 0-57 0-52 4-52 9-55 9-48 14-46 15-36Z" fill="${o.coat === 'flamme' ? f2 : f1}"/>` : '';
  const ny2 = cy + (small ? 40 : 37), wx = small ? w * .74 : w * .82;
  const collar = o.wear === 'collier' ? line(`M${P(-wx, ny2 - 8)}Q${P(0, ny2 + 12)} ${P(wx, ny2 - 8)}`, wear, 9) + `<circle cx="100" cy="${ny2 + 11}" r="8" fill="#ffb81f"/><circle cx="100" cy="${ny2 + 11}" r="3" fill="#d98a00"/>`
    : o.wear === 'bandana' ? `<path d="M${P(-wx - 3, ny2 - 13)}Q${P(0, ny2 + 6)} ${P(wx + 3, ny2 - 13)}L${P(wx, ny2 - 2)}Q${P(12, ny2 + 14)} ${P(0, ny2 + 32)}Q${P(-12, ny2 + 14)} ${P(-wx, ny2 - 2)}Z" fill="${wear}"/>` + [[-12, 6], [10, 7], [-1, 16]].map(([x, y]) => `<circle cx="${100 + x}" cy="${ny2 + y}" r="2.400" fill="${wear === '#ffffff' ? '#ff5a4e' : '#fff'}"/>`).join('')
    : o.wear === 'nœud' ? `<path d="M100 ${ny2 + 5}L78 ${ny2 - 6}V${ny2 + 16}ZM100 ${ny2 + 5}L122 ${ny2 - 6}V${ny2 + 16}Z" fill="${wear}" stroke="${wear}" stroke-width="5" stroke-linejoin="round"/><circle cx="100" cy="${ny2 + 5}" r="6" fill="${dark(wear, .2)}"/>` : '';
  const head = `<g transform="translate(100 ${cy})${opt.tilt ? ` rotate(${opt.tilt})` : ''}">${ears.map(e => e[0]).join('')}${cheeks}<path d="${K.head}" fill="${f1}"/><g clip-path="url(#${id}h)">${hm}<path d="M18-50C34-20 34 22 6 50H60V-50Z" fill="${INK}" opacity=".1"/></g>${tuft}${muzzle}${whisk}${eye(-1)}${eye(1)}${snout}${mouths[o.mouth] || mouths.content}${teeth}${ears.map(e => e[1]).join('')}</g>`;
  const scale = opt.crop === 'bust' ? 1 : (small ? .62 : .8) + o.size / 100 * (small ? .22 : .32);
  const vb = opt.crop === 'bust' ? `${100 - 73} ${cy - (o.kind === 'lapin' && o.ears !== 1 ? 103 : 88)} 146 156` : `-14 -6 236 244`;
  return `<svg viewBox="${vb}" role="img" aria-label="${K.name} dessiné"><defs><clipPath id="${id}h"><path d="${K.head}"/></clipPath><clipPath id="${id}b"><path d="${body}"/></clipPath></defs>
    <g transform="translate(${100 * (1 - scale)} ${G * (1 - scale)}) scale(${scale})">${opt.crop === 'bust' ? '' : `<ellipse cx="106" cy="${G + 1}" rx="${hw + 16}" ry="7" fill="${INK}" opacity=".16"/>`}${opt.crop === "bust" ? "" : tail}${shag}<path d="${body}" fill="${f1}"/><g clip-path="url(#${id}b)">${marks}<path d="M${P(w * .5, top - 6)}C${P(w * .8, top + 40)} ${P(w * .8, G - 40)} ${P(w * .7, G + 4)}H220V${top - 6}Z" fill="${INK}" opacity=".12"/></g>${feet}${chest}${collar}${head}</g></svg>`;
}

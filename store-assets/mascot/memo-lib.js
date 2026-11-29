// Memo, the Wiz Snap Notes mascot: same 100x100 geometry as ui/mascot/MemoArt.kt, as SVG strings.
const MEMO_T = { // eyeH, arc, px, py, bt, by, bl, br, mc, mo, mw, ck, tilt, aL, aR, stars, sp, sweat, zz, q, ex, tear, chin, nostar, slump
 happy:[1,0,0,0,0,0,0,0,.7,0,5,.35,0,0,0,0,0,0,0,0,0,0,0,0,0],
 excited:[.2,1,0,0,0,1,0,0,1,1,6,.5,0,75,75,1,0,0,0,0,0,0,0,0,0],
 proud:[.35,1,0,0,0,1,0,0,.8,0,5,.5,-5,10,28,0,1,0,0,0,0,0,0,0,0],
 curious:[1.1,0,.6,-.2,0,1,2.5,0,.15,0,3.5,0,8,0,0,0,0,0,0,1,0,0,0,0,0],
 thinking:[.9,0,.5,-.8,.3,.5,0,0,0,0,3,0,5,55,0,0,0,0,0,0,0,0,1,0,0],
 focused:[.45,0,.2,.2,-.7,-1,0,0,.1,0,3.5,0,-3,25,0,0,0,0,0,0,0,0,0,0,0],
 surprised:[1.35,0,0,0,.2,2.5,1,1,0,1,2.6,0,0,40,40,0,0,0,0,0,1,0,0,0,0],
 worried:[1,0,0,.3,1,1,0,0,-.8,0,4,0,-4,0,0,0,0,1,0,0,0,0,0,0,0],
 sad:[.6,0,0,.6,1,-1,0,0,-1,0,4,0,8,-10,0,0,0,0,0,0,0,1,0,0,1],
 sleepy:[.12,0,0,0,0,0,0,0,.1,.25,3,0,6,0,0,0,0,0,1,0,0,0,0,0,.4],
 nostalgic:[.15,1,0,0,0,.5,0,0,.6,0,4.5,.55,4,0,0,0,0,0,0,0,0,0,0,1,0]
};
function memo(name, o) {
  o = o || {}; const p = MEMO_T[name]; const [eyeH,arc,px,py,bt,by,bl,br,mc,mo,mw,ck,tilt,aL,aR,stars,sp,sweat,zz,q,ex,tear,chin,nostar,slump] = p;
  const outline = o.outline || '#E6DDD2', ink = '#1C232C', uid = 'm' + Math.random().toString(36).slice(2, 7);
  let s = `<defs><linearGradient id="${uid}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#5EC8E0"/><stop offset="1" stop-color="#FDBA74"/></linearGradient></defs>`;
  s += `<ellipse cx="50" cy="94.5" rx="18" ry="2" fill="#000" opacity=".10"/><path d="M42 82V90M58 82V90" stroke="${ink}" stroke-width="2.6" stroke-linecap="round"/>`;
  s += `<g transform="rotate(${tilt} 50 84) translate(0 ${-slump*0}) ">`;
  s += `<rect x="24" y="22" width="52" height="60" rx="4" fill="#fff" stroke="${outline}" stroke-width=".8"/><rect x="30" y="27" width="40" height="36" rx="2" fill="url(#${uid})"/><circle cx="65" cy="33" r="3.6" fill="#FFF7ED"/>`;
  const arm = (side, lift, ch) => { const bx = side < 0 ? 24 : 76, by2 = 58, th = (20 + lift) * Math.PI / 180; let tx = bx + side * Math.sin(th) * 13, ty = by2 + Math.cos(th) * 13; if (side < 0) { tx += (40 - tx) * ch; ty += (63 - ty) * ch; }
    let r = `<path d="M${bx} ${by2}L${tx} ${ty}" stroke="${ink}" stroke-width="2.2" stroke-linecap="round"/><circle cx="${tx}" cy="${ty}" r="1.9" fill="${ink}"/>`;
    if (side < 0) { const ang = -35 + 45 * ch + (lift > 20 && ch < .2 ? -25 : 0); r += `<g transform="rotate(${ang} ${tx} ${ty})"><rect x="${tx-1.5}" y="${ty-.5}" width="3" height="2.4" fill="#64748B"/><rect x="${tx-1.5}" y="${ty-14}" width="3" height="14" fill="#E8C8A8"/><path d="M${tx-1.5} ${ty-14}L${tx} ${ty-18.5}L${tx+1.5} ${ty-14}Z" fill="#24131D"/></g>`; }
    return r; };
  s += arm(-1, aL, chin) + arm(1, aR, 0);
  for (const side of [0, 1]) { const x = (side ? 58 : 42) + px * 1.6, h = Math.max(.1, eyeH);
    if (arc < .98) { s += `<ellipse cx="${x}" cy="${43 + py*1.4}" rx="3" ry="${4*h}" fill="${ink}" opacity="${1-arc}"/>`; if (h > .5) s += `<circle cx="${x+1}" cy="${43+py*1.4-2.2*h}" r="1.1" fill="#fff" opacity="${.9*(1-arc)}"/>`; }
    if (arc > .02) s += `<path d="M${x-3.4} ${44+py*1.4+3.4}A3.4 3.4 0 0 1 ${x+3.4} ${44+py*1.4+3.4}" fill="none" stroke="${ink}" stroke-width="2" stroke-linecap="round" opacity="${arc}"/>`;
    const lift = by + (side ? br : bl), b = 36.5 - lift, inner = b - bt * 2, outer = b + bt * 1.5, ix = side ? x - 3.5 : x + 3.5, ox = side ? x + 3.5 : x - 3.5;
    s += `<path d="M${ix} ${inner}L${ox} ${outer}" stroke="${ink}" stroke-width="1.9" stroke-linecap="round"/>`; }
  const cy = 54 - mc * 1.5, ctrl = 54 + mc * 7;
  s += mo > .08 ? `<path d="M${50-mw} ${cy}Q50 ${ctrl} ${50+mw} ${cy}Q50 ${ctrl+mo*10} ${50-mw} ${cy}Z" fill="${ink}"/>` : `<path d="M${50-mw} ${cy}Q50 ${ctrl} ${50+mw} ${cy}" fill="none" stroke="${ink}" stroke-width="1.6" stroke-linecap="round"/>`;
  if (ck > .02) s += `<circle cx="36.5" cy="51" r="3" fill="#FB923C" opacity="${.35*ck}"/><circle cx="63.5" cy="51" r="3" fill="#FB923C" opacity="${.35*ck}"/>`;
  s += `<g transform="rotate(10 50 22)"><rect x="49.2" y="17" width="1.6" height="8" fill="#9A3412"/><circle cx="50" cy="16.5" r="6" fill="#EA580C"/><circle cx="48" cy="14.5" r="1.8" fill="#FFEDD5"/></g></g>`;
  const star = (cx, cy2, r, c, a) => `<path d="M${cx} ${cy2-r}L${cx+r*.3} ${cy2-r*.3}L${cx+r} ${cy2}L${cx+r*.3} ${cy2+r*.3}L${cx} ${cy2+r}L${cx-r*.3} ${cy2+r*.3}L${cx-r} ${cy2}L${cx-r*.3} ${cy2-r*.3}Z" fill="${c}" opacity="${a}"/>`;
  if (stars) s += star(20, 17, 4, '#FDBA74', 1) + star(80, 15, 3.4, '#5EC8E0', 1) + star(50, 4, 3, '#EA580C', 1);
  if (sp) s += star(76, 24, 5, '#FDBA74', 1) + star(24, 30, 3, '#5EC8E0', 1);
  if (nostar) s += star(79, 26, 4, '#FDBA74', 1);
  if (sweat) s += `<ellipse cx="66.3" cy="34.5" rx="1.8" ry="2.5" fill="#5EC8E0"/>`;
  if (tear) s += `<ellipse cx="39.8" cy="50" rx="1.3" ry="1.8" fill="#5EC8E0"/>`;
  if (zz) s += `<path d="M70 22h4l-4 4h4M76 13h5l-5 5h5" fill="none" stroke="#5E6B7A" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/>`;
  if (q) s += `<path d="M73 14a4 4 0 1 1 5.5 3.7c-1 .5-1.5 1.2-1.5 2.3" fill="none" stroke="#EA580C" stroke-width="2" stroke-linecap="round"/><circle cx="77" cy="24" r="1.2" fill="#EA580C"/>`;
  if (ex) s += `<path d="M80 8V19" stroke="#EA580C" stroke-width="2.4" stroke-linecap="round"/><circle cx="80" cy="25" r="1.4" fill="#EA580C"/>`;
  return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">${s}</svg>`;
}

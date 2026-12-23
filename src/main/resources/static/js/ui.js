import { state } from './state.js';

export const $ = (selector) => document.querySelector(selector);
const ENTITIES = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' };
export const esc = (text) => String(text).replace(/[&<>"]/g, (c) => ENTITIES[c]);
export const COMMONS = 'https://commons.wikimedia.org/wiki/';

export const photo = (f) => `<div class="ph" style="background:${f.color}">
  <img src="${COMMONS}Special:FilePath/${encodeURIComponent(f.photo)}?width=500" alt="${f.name}" onerror="this.remove()">
</div>`;

export const card = (f) => `<article class="card">${photo(f)}<h3>${f.name}</h3>
  <p>₹${f.price}${f.vegan ? ', vegan' : ''}</p>
  <button class="btn alt" data-preview="${f.name}">Preview</button> <button class="btn" data-add="${f.name}">Add to cart</button></article>`;

export const HOME_PAGE = { CUSTOMER: 'profile', STAFF: 'kitchen', DELIVERY: 'delivery', OWNER: 'owner', ADMIN: 'admin' };

export function renderHeader() {
  const count = Object.values(state.cart).reduce((a, b) => a + b, 0);
  const unread = state.notes.filter((n) => !n.seen).length;
  const role = state.user?.role;
  const links = [['home', 'Home'], ['menu', 'Menu'], ['finder', 'Flavour finder']];
  if (!role || role === 'CUSTOMER') links.push(['cart', `Cart (${count})`], ['track', 'Track order']);
  if (role) links.push([HOME_PAGE[role], 'Dashboard']);
  links.push(['contact', 'Contact']);
  const profile = state.user
    ? `<button class="avatar" id="me" aria-label="Profile">${esc((state.user.name || state.user.email)[0].toUpperCase())}</button>`
    : '<a href="#account">Sign in</a>';
  $('header').innerHTML = `<a class="logo" href="#home">ScoopSmart</a>
    ${links.map(([id, label]) => `<a href="#${id}">${label}</a>`).join('')}
    <button id="bell" aria-label="Notifications">🔔${unread ? `<b>${unread}</b>` : ''}</button>${profile}`;
}

export function notify(text) {
  $('#toast').textContent = text;
  $('#toast').classList.add('show');
  setTimeout(() => $('#toast').classList.remove('show'), 3000);
}

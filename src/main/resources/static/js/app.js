import { api } from './api.js';
import { state } from './state.js';
import { $, esc, photo, notify, renderHeader, COMMONS, HOME_PAGE } from './ui.js';
import { views, setCart } from './views.js';
import { signOut } from './dashboards.js';

let lastSeen = null;

function route() {
  closePopups();
  renderHeader();
  (views[location.hash.slice(1)] ?? views.home)($('main'));
  scrollTo(0, 0);
}

function closePopups() {
  $('#panel').hidden = true;
  $('#preview').close();
}

/** One shared popup is used for notifications and the profile menu. */
function toggle(kind, html) {
  const panel = $('#panel');
  const open = panel.hidden || panel.dataset.kind !== kind;
  panel.dataset.kind = kind;
  panel.innerHTML = html;
  panel.hidden = !open;
}

function showPreview(name) {
  const item = state.menu.find((f) => f.name === name);
  $('#preview').innerHTML = `<div class="sheet">${photo(item)}<h2>${item.name}</h2><p>₹${item.price} per serving</p>
    <p>A ${item.category} pick for when you feel ${item.mood}. Please ask our team about allergens.</p>
    <button class="btn" data-add="${item.name}">Add to cart</button> <button class="btn alt" data-close>Close</button>
    <p><small><a target="_blank" rel="noopener" href="${COMMONS}File:${encodeURIComponent(item.photo)}">Photo source</a></small></p></div>`;
  $('#preview').showModal();
}

document.addEventListener('click', (event) => {
  const hit = (selector) => event.target.closest(selector);
  if (hit('[data-add]')) {
    setCart(hit('[data-add]').dataset.add, 1);
    notify(`${hit('[data-add]').dataset.add} added to cart.`);
  }
  if (hit('[data-preview]')) showPreview(hit('[data-preview]').dataset.preview);
  // A click on the dialog element itself is a click on the dimmed backdrop.
  if (hit('[data-close]') || event.target === $('#preview')) $('#preview').close();

  if (hit('#bell')) {
    toggle('notes', `<h3>Notifications</h3>${state.notes.map((n) => `<p class="${n.seen ? '' : 'unread'}">${esc(n.message)}<br><small>${new Date(n.createdAt).toLocaleString()}</small></p>`).join('') || '<p>No notifications yet.</p>'}`);
    if (state.user) api('notifications/read', {}).then(refreshNotes).catch(() => {});
  } else if (hit('#me')) {
    toggle('me', `<h3>${esc(state.user.name)}</h3><p>${esc(state.user.email)}<br>${state.user.role}</p>
      <p><a href="#${HOME_PAGE[state.user.role]}">My dashboard</a></p><p><button class="btn" id="leave">Sign out</button></p>`);
  } else if (hit('#leave')) {
    closePopups();
    signOut();
  } else if (!hit('#panel') || hit('#panel a')) {
    $('#panel').hidden = true;
  }
});
addEventListener('keydown', (event) => event.key === 'Escape' && ($('#panel').hidden = true));

async function refreshNotes() {
  state.notes = state.user ? await api('notifications').catch(() => state.notes) : [];
  const newest = state.notes[0];
  if (newest && lastSeen !== null && newest.id > lastSeen && !newest.seen) notify(newest.message);
  lastSeen = state.user ? newest?.id ?? 0 : null;
  renderHeader();
}

async function start() {
  try {
    state.menu = await api('flavours');
  } catch {
    $('main').textContent = 'Server not reachable. Run "mvn spring-boot:run" and open http://localhost:8080';
    return;
  }
  state.user = await api('auth/me').catch(() => null);
  addEventListener('hashchange', route);
  route();
  refreshNotes();
  setInterval(refreshNotes, 4000);
}

start();

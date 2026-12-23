import { api } from './api.js';
import { state, STAGES } from './state.js';
import { $, esc, photo, notify, renderHeader, HOME_PAGE } from './ui.js';

const tile = (label, value) => `<div class="tile"><span>${label}</span><strong>${value}</strong></div>`;
const onPage = (name) => location.hash === `#${name}`;
const denied = (main) => {
  main.innerHTML = '<h1>Access denied</h1><p>Your role cannot open this page. <a href="#home">Go home</a></p>';
};

export function account(main, creating = false) {
  if (state.user) return profile(main);
  const field = (label, name, type, extra = '') =>
    `<label>${label}<input name="${name}" type="${type}" ${extra} required></label>`;
  const password = 'minlength="6" maxlength="64"';
  main.innerHTML = `<div class="auth"><aside>${photo(state.menu.find((f) => f.name === 'Strawberry Scoop') ?? state.menu[0])}<h2>ScoopSmart</h2><p>Your favourite scoops, saved orders and live updates.</p></aside>
    <section><h1>${creating ? 'Create your account' : 'Welcome back'}</h1>
    <form id="auth">${creating ? field('Full name', 'name', 'text', 'maxlength="60"') : ''}
    ${field('Email', 'email', 'email')}${field('Password', 'password', 'password', password)}
    ${creating ? field('Confirm password', 'confirm', 'password', password) : ''}
    <label class="check"><input type="checkbox" id="show"> Show password</label>
    <button class="btn" id="submit">${creating ? 'Create account' : 'Sign in'}</button><p id="error" role="alert"></p></form>
    <p>${creating ? 'Already registered?' : 'New here?'} <button class="link" id="switch">${creating ? 'Sign in' : 'Create an account'}</button></p></section></div>`;
  $('#switch').onclick = () => account(main, !creating);
  $('#show').onchange = (event) => {
    main.querySelectorAll('[name=password], [name=confirm]').forEach((input) => {
      input.type = event.target.checked ? 'text' : 'password';
    });
  };
  $('#auth').onsubmit = async (event) => {
    event.preventDefault();
    const { confirm: repeat, ...body } = Object.fromEntries(new FormData(event.target));
    if (creating && repeat !== body.password) {
      $('#error').textContent = 'Passwords do not match.';
      return;
    }
    try {
      state.user = await api(creating ? 'auth/register' : 'auth/login', body);
      notify(`Welcome, ${state.user.name}.`);
      location.hash = HOME_PAGE[state.user.role];
    } catch (error) {
      $('#error').textContent = error.message;
    }
  };
}

const MENUS = {
  CUSTOMER: [['profile', 'Overview'], ['track', 'Track orders'], ['menu', 'Order more']],
  STAFF: [['kitchen', 'Kitchen queue']],
  DELIVERY: [['delivery', 'My deliveries']],
  OWNER: [['owner', 'Sales report']],
  ADMIN: [['admin', 'Overview'], ['orders', 'All orders'], ['people', 'Users and roles'], ['inbox', 'Messages']],
};

/** Renders a role dashboard and refreshes it while the page stays open. */
async function dashboard(main, { page, title, roles, path, render, bind }) {
  if (!state.user) return account(main);
  if (roles && !roles.includes(state.user.role)) return denied(main);
  let previous;
  const refresh = async () => {
    const data = await api(path).catch(() => null);
    if (!onPage(page)) return clearInterval(timer);
    const snapshot = JSON.stringify(data);
    if (!data || snapshot === previous) return;
    previous = snapshot;
    main.innerHTML = `<div class="dash"><nav class="side"><strong>${esc(state.user.name)}</strong><small>${state.user.role}</small>
      ${MENUS[state.user.role].map(([id, label]) => `<a class="${id === page ? 'on' : ''}" href="#${id}">${label}</a>`).join('')}
      <button class="link" id="out">Sign out</button></nav><section><h1>${title}</h1>${render(data)}</section></div>`;
    $('#out').onclick = signOut;
    bind?.(main, () => { previous = null; refresh(); });
  };
  clearInterval(timer);
  timer = setInterval(refresh, 4000);
  await refresh();
}
let timer;

export async function signOut() {
  await api('auth/logout', {}).catch(() => {});
  state.user = null;
  state.notes = [];
  renderHeader();
  notify('You have signed out.');
  if (location.hash === '#account') dispatchEvent(new HashChangeEvent('hashchange'));
  else location.hash = 'account';
}

const table = (heads, rows) => rows.length
  ? `<div class="scroll"><table><tr>${heads.map((h) => `<th>${h}</th>`).join('')}</tr>${rows.map((r) => `<tr>${r.map((c) => `<td>${c}</td>`).join('')}</tr>`).join('')}</table></div>`
  : '<p>Nothing here yet.</p>';
const badge = (status) => `<em class="badge s${status}">${STAGES[status]}</em>`;
const newest = (orders) => [...orders].sort((a, b) => b.id - a.id);

export const profile = (main) => dashboard(main, {
  page: location.hash.slice(1) === 'account' ? 'account' : 'profile', title: 'My overview', path: 'orders',
  render: (orders) => `<div class="tiles">${tile('Orders', orders.length)}${tile('Total spent', `₹${orders.reduce((s, o) => s + o.total, 0)}`)}${tile('Active', orders.filter((o) => o.status < 3).length)}</div>
    <p>${esc(state.user.email)}</p>${table(['Order', 'Items', 'Total', 'Status'], orders.map((o) => [`#${o.id}`, esc(o.items), `₹${o.total}`, badge(o.status)]))}`,
});

const ICONS = ['🧾', '🍨', '🛵', '✅'];

export const track = (main) => dashboard(main, {
  page: 'track', title: 'Live order tracking', roles: ['CUSTOMER'], path: 'orders',
  render: (orders) => orders.map((o) => `<article class="tile"><b>Order #${o.id}, ₹${o.total}</b><p>${esc(o.items)}<br>${esc(o.address)}</p>
    <progress max="3" value="${o.status}"></progress><ol class="steps">${STAGES.map((s, i) => `<li class="${i <= o.status ? 'done' : ''}">${ICONS[i]} ${s}</li>`).join('')}</ol>
    ${o.courier ? `<p>Delivery partner: ${esc(o.courier.split('@')[0])}</p>` : ''}</article>`).join('') || '<p>No orders to track yet. <a href="#menu">Browse the menu</a></p>',
});

function workQueue(main, page, title, role, columns) {
  let couriers = [];
  const load = role === 'STAFF' ? api('work/couriers').then((list) => { couriers = list; }).catch(() => {}) : Promise.resolve();
  return load.then(() => dashboard(main, {
    page, title, roles: [role], path: 'work/orders',
    render: (orders) => `<div class="board">${columns.map(([status, heading, action]) => {
      const list = orders.filter((o) => o.status === status);
      return `<div><h3>${heading} (${list.length})</h3>${list.map((o) => `<article class="tile"><b>#${o.id} ${esc(o.customerName)}</b><p>${esc(o.items)}</p>
        ${role === 'DELIVERY' ? `<p>${esc(o.address)}<br><a href="tel:${esc(o.phone)}">${esc(o.phone)}</a><br>Collect ₹${o.total}</p>` : ''}
        ${role === 'STAFF' && status === 1 ? (o.courier ? `<p>Assigned to ${esc(o.courier)}</p>` : `<select aria-label="Delivery person">${couriers.map((c) => `<option value="${c.id}">${esc(c.name)}</option>`).join('')}</select> <button class="btn" data-assign="${o.id}">Assign</button>`) : ''}
        ${action ? `<button class="btn" data-id="${o.id}">${action}</button>` : ''}</article>`).join('')}</div>`;
    }).join('')}</div>`,
    bind: (root, reload) => {
      const send = (path) => api(path, {}).then(reload).catch((e) => notify(e.message));
      root.querySelectorAll('[data-id]').forEach((b) => { b.onclick = () => send(`work/orders/${b.dataset.id}/advance`); });
      root.querySelectorAll('[data-assign]').forEach((b) => { b.onclick = () => send(`work/orders/${b.dataset.assign}/assign/${b.previousElementSibling.value}`); });
    },
  }));
}

export const kitchen = (main) => workQueue(main, 'kitchen', 'Kitchen queue', 'STAFF',
  [[0, 'New orders', 'Start scooping'], [1, 'Ready to assign']]);

export const orders = (main) => dashboard(main, {
  page: 'orders', title: 'All orders', roles: ['ADMIN'], path: 'admin/orders',
  render: (list) => table(['Order', 'Customer', 'Items', 'Delivery person', 'Status'], newest(list).map((o) => [`#${o.id}`, esc(o.customerName), esc(o.items), esc(o.courier ?? 'Not assigned'), badge(o.status)])),
});

export const delivery = (main) => workQueue(main, 'delivery', 'My deliveries', 'DELIVERY',
  [[1, 'Ready for pickup', 'Pick up'], [2, 'On the way', 'Mark delivered'], [3, 'Delivered']]);

function topFlavours(orders) {
  const sold = {};
  orders.forEach((o) => o.items.slice(1, -1).split(', ').forEach((entry) => {
    const [name, quantity] = entry.split('=');
    sold[name] = (sold[name] || 0) + Number(quantity);
  }));
  return Object.entries(sold).sort((a, b) => b[1] - a[1]).slice(0, 5);
}

export const owner = (main) => dashboard(main, {
  page: 'owner', title: 'Sales report', roles: ['OWNER'], path: 'owner/orders',
  render: (orders) => {
    const revenue = orders.reduce((sum, o) => sum + o.total, 0);
    const top = topFlavours(orders);
    return `<div class="tiles">${tile('Order value', `₹${revenue}`)}${tile('Orders', orders.length)}${tile('Delivered', orders.filter((o) => o.status === 3).length)}${tile('Average order', `₹${orders.length ? Math.round(revenue / orders.length) : 0}`)}</div>
      <h2>Best sellers</h2>${top.map(([name, n]) => `<p>${esc(name)}: ${n}<meter max="${top[0][1]}" value="${n}"></meter></p>`).join('') || '<p>No sales yet.</p>'}
      <h2>Recent orders</h2>${table(['Order', 'Customer', 'Total', 'Status'], newest(orders).slice(0, 10).map((o) => [`#${o.id}`, esc(o.customerName), `₹${o.total}`, badge(o.status)]))}`;
  },
});

export const admin = (main) => dashboard(main, {
  page: 'admin', title: 'Admin overview', roles: ['ADMIN'], path: 'admin/summary',
  render: (d) => `<div class="tiles">${['CUSTOMER', 'STAFF', 'DELIVERY', 'OWNER', 'ADMIN'].map((r) => tile(r, d.users.filter((u) => u.role === r).length)).join('')}</div>`,
});

export const people = (main) => dashboard(main, {
  page: 'people', title: 'Users and roles', roles: ['ADMIN'], path: 'admin/summary',
  render: (d) => table(['Name', 'Email', 'Role'], d.users.map((u) => [esc(u.name), esc(u.email),
    `<select data-user="${u.id}" aria-label="Role" ${u.id === state.user.id ? 'disabled' : ''}>${Object.keys(HOME_PAGE).map((r) => `<option ${r === u.role ? 'selected' : ''}>${r}</option>`).join('')}</select>`])),
  bind: (main, reload) => main.querySelectorAll('[data-user]').forEach((select) => {
    select.onchange = () => api(`admin/users/${select.dataset.user}/role/${select.value}`, {})
      .then(() => { notify('Role updated.'); reload(); }).catch((e) => notify(e.message));
  }),
});

export const inbox = (main) => dashboard(main, {
  page: 'inbox', title: 'Customer messages', roles: ['ADMIN'], path: 'admin/messages',
  render: (list) => table(['From', 'Email', 'Message'], newest(list).map((m) => [esc(m.name), esc(m.email), esc(m.message)])),
});

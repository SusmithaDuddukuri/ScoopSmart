import { account, profile, track, kitchen, delivery, owner, admin, orders, people, inbox } from './dashboards.js';
import { api } from './api.js';
import { state, save, STAGES, stageOf } from './state.js';
import { $, esc, card, photo, notify, renderHeader, COMMONS } from './ui.js';

export function setCart(name, delta) {
  const quantity = Math.min(50, (state.cart[name] || 0) + delta);
  if (quantity > 0) state.cart[name] = quantity;
  else delete state.cart[name];
  save('cart3', state.cart);
  renderHeader();
}

function home(main) {
  main.innerHTML = `<section class="hero"><div><h1>Slow-churned happiness, delivered cold</h1>
    <a class="btn" href="#finder">Find my flavour</a> <a class="btn alt" href="#menu">See the menu</a></div>
    ${photo(state.menu[3])}</section><h2>Customer favourites</h2>
    <div class="grid">${[0, 9, 10].map((i) => card(state.menu[i])).join('')}</div>`;
}

function menu(main) {
  main.innerHTML = '<h1>Menu</h1><input id="search" placeholder="Search flavours" aria-label="Search"><div id="filters"></div><div id="list" class="grid"></div>';
  let category = 'all';
  const draw = () => {
    const query = $('#search').value.toLowerCase();
    const found = state.menu.filter((f) => (category === 'all' || f.category === category) && f.name.toLowerCase().includes(query));
    $('#list').innerHTML = found.map(card).join('') || '<p>No flavours match.</p>';
    $('#filters').innerHTML = ['all', 'classic', 'fruit', 'special', 'sundae']
      .map((c) => `<button class="btn ${c === category ? '' : 'alt'}" data-category="${c}">${c}</button>`).join(' ');
  };
  $('#search').oninput = draw;
  $('#filters').onclick = (event) => {
    category = event.target.dataset.category ?? category;
    draw();
  };
  draw();
}

function finder(main) {
  const moods = { happy: '😊', tired: '😴', stressed: '😣', adventurous: '🤠' };
  main.innerHTML = `<section class="finder"><h1>What is your mood today?</h1><p>Tap a mood and we will suggest scoops for it.</p>
    <div class="moods">${Object.entries(moods).map(([mood, icon]) => `<button data-mood="${mood}"><span>${icon}</span>${mood}</button>`).join('')}</div></section>
    <div id="result" class="grid"></div>`;
  main.querySelectorAll('[data-mood]').forEach((button) => {
    button.onclick = () => {
      main.querySelectorAll('[data-mood]').forEach((b) => b.classList.toggle('on', b === button));
      $('#result').innerHTML = state.menu.filter((f) => f.mood === button.dataset.mood).map(card).join('');
    };
  });
}

function cart(main) {
  const lines = Object.entries(state.cart).map(([name, quantity]) => ({
    quantity, item: state.menu.find((f) => f.name === name),
  })).filter((line) => line.item);
  if (!lines.length) {
    main.innerHTML = '<div class="empty"><h1>Your cart is empty</h1><a class="btn" href="#menu">Browse flavours</a></div>';
    return;
  }
  const total = lines.reduce((sum, l) => sum + l.item.price * l.quantity, 0);
  main.innerHTML = `<h1>Checkout</h1><div class="checkout"><div id="cart">${lines.map(({ item, quantity }) => `<article class="line">${photo(item)}
    <div><b>${item.name}</b><br><small>₹${item.price} each</small></div>
    <div class="stepper"><button data-name="${item.name}" data-delta="-1" aria-label="Remove one">−</button>${quantity}<button data-name="${item.name}" data-delta="1" aria-label="Add one">+</button></div>
    <strong>₹${item.price * quantity}</strong></article>`).join('')}</div>
    <form id="order"><h2>Delivery details</h2><label>Name<input name="name" value="${esc(state.user?.name ?? '')}" required></label>
    <label>Phone<input name="phone" pattern="[0-9]{10}" placeholder="10 digits" required></label>
    <label>Address<textarea name="address" rows="3" required></textarea></label>
    <p class="total">Total <strong>₹${total}</strong></p><p>Cash or UPI on delivery.</p><button class="btn">Place order</button></form></div>`;
  $('#cart').onclick = (event) => {
    const { name, delta } = event.target.dataset;
    if (!name) return;
    setCart(name, Number(delta));
    cart(main);
  };
  $('#order').onsubmit = async (event) => {
    event.preventDefault();
    if (!state.user) {
      notify('Please sign in to place your order.');
      location.hash = 'account';
      return;
    }
    try {
      const order = await api('orders', { ...Object.fromEntries(new FormData(event.target)), items: state.cart });
      state.cart = {};
      save('cart3', state.cart);
      renderHeader();
      notify(`Order ${order.id} placed.`);
      location.hash = 'track';
    } catch (error) {
      notify(error.message);
    }
  };
}

function contact(main) {
  main.innerHTML = `<h1>Contact us</h1><form id="message"><input name="name" placeholder="Your name" maxlength="60" required>
    <input name="email" type="email" placeholder="Email" required><textarea name="message" placeholder="Message" maxlength="1000" required></textarea>
    <button class="btn">Send message</button></form>`;
  $('#message').onsubmit = async (event) => {
    event.preventDefault();
    try {
      await api('contact', Object.fromEntries(new FormData(event.target)));
      event.target.reset();
      notify('Thank you. Your message has been sent to our team.');
    } catch (error) {
      notify(error.message);
    }
  };
}

function credits(main) {
  main.innerHTML = `<h1>Photo credits</h1><p>Wikimedia Commons. Each link shows the author and licence.</p><ul>${state.menu
    .map((f) => `<li><a target="_blank" rel="noopener" href="${COMMONS}File:${encodeURIComponent(f.photo)}">${f.name}</a></li>`).join('')}</ul>`;
}

export const views = { home, menu, finder, cart, account, profile, track, kitchen, delivery, owner, admin, orders, people, inbox, contact, credits };

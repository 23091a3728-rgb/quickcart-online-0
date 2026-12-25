const val = id => document.getElementById(id).value.trim();

function say(text) {
  const box = document.getElementById('message');
  box.textContent = text;
  box.classList.toggle('d-none', !text);
}

// GET when there is no body, POST when there is one.
async function api(url, body, token, method) {
  const headers = body ? {'Content-Type': 'application/json'} : {};
  if (token) headers.Authorization = 'Bearer ' + token;
  const res = await fetch(url, {method: method || (body ? 'POST' : 'GET'), headers, body: body && JSON.stringify(body)});
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.detail || 'Request failed (' + res.status + ')');
  return data;
}

function onSubmit(id, action) {
  document.getElementById(id).addEventListener('submit', async event => {
    event.preventDefault();
    say('');
    try { await action(); } catch (e) { say(e.message); }
  });
}

(async () => {
  const box = document.getElementById('account');
  const link = document.createElement('a');
  link.className = 'btn btn-light btn-sm';
  link.href = '/login.html';
  link.textContent = 'Log in';
  box.append(link);
  const token = sessionStorage.getItem('token');
  if (!token) return;
  try {
    const me = await api('/api/customers/profile', null, token);
    const orders = Object.assign(document.createElement('a'),
        {href: '/my-orders.html', className: 'btn btn-light btn-sm me-1', textContent: 'My orders'});
    const cart = Object.assign(document.createElement('a'),
        {href: '/cart.html', id: 'cart-link', className: 'btn btn-warning btn-sm me-1', textContent: '🛒 Cart'});
    box.prepend(cart, orders);
    refreshCart();
    link.textContent = 'Log out ' + me.name;
    link.onclick = async event => {
      event.preventDefault();
      await fetch('/api/auth/logout', {method: 'POST', headers: {Authorization: 'Bearer ' + token}});
      sessionStorage.removeItem('token');
      location.href = '/login.html';
    };
  } catch (e) {
    sessionStorage.removeItem('token');
  }
})();

async function refreshCart() {
  const link = document.getElementById('cart-link');
  if (!link) return;
  try {
    const cart = await api('/api/cart', null, sessionStorage.getItem('token'));
    link.textContent = '🛒 Cart (' + cart.items.reduce((n, i) => n + i.quantity, 0) + ')';
  } catch (e) { /* the badge is optional */ }
}

// Hearts burst from any button or button-style link that is clicked.
document.addEventListener('click', event => {
  const target = event.target.closest('button, .btn');
  if (!target) return;
  const box = target.getBoundingClientRect();
  const x = event.clientX || box.x + box.width / 2;
  const y = event.clientY || box.y + box.height / 2;
  const symbols = ['❤️', '💖', '💜', '💛', '💚', '💙', '✨'];
  for (let i = 0; i < 12; i++) {
    const heart = document.createElement('span');
    heart.className = 'heart';
    heart.textContent = symbols[i % symbols.length];
    heart.setAttribute('aria-hidden', 'true');
    heart.style.left = x + 'px';
    heart.style.top = y + 'px';
    heart.style.setProperty('--x', (Math.random() * 180 - 90) + 'px');
    heart.style.setProperty('--y', (-Math.random() * 150 - 20) + 'px');
    document.body.append(heart);
    setTimeout(() => heart.remove(), 1000);
  }
  // Give the hearts a moment to show before a link opens the next page.
  if (target.tagName === 'A' && target.href && !target.target && target.id !== 'account'
      && !target.onclick && !event.ctrlKey && !event.metaKey) {
    event.preventDefault();
    setTimeout(() => location.href = target.href, 350);
  }
});

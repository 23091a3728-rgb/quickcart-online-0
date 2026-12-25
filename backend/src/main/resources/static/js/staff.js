let token;
const byId = id => document.getElementById(id);

function add(parent, tag, text, cls) {
  return parent.appendChild(Object.assign(document.createElement(tag), {textContent: text || '', className: cls || ''}));
}

function action(parent, text, run, after) {
  const b = add(parent, 'button', text, 'btn btn-success btn-sm me-2 mt-2');
  b.onclick = async () => {
    b.disabled = true;
    say('');
    try { await run(); } catch (e) { say(e.message); }
    await after().catch(e => say(e.message));
  };
  return b;
}

function orderCard(o) {
  const card = add(byId('orders'), 'div', '', 'card p-3 mb-3');
  add(card, 'h2', o.orderNumber, 'h5');
  add(card, 'div', `${o.customerName} · ${o.customerPhone} · ${new Date(o.createdAt).toLocaleString()}`);
  add(card, 'div', `${o.status.replaceAll('_', ' ')} · ₹${o.total}` + (o.employeeName ? ` · ${o.employeeName}` : ''));
  return card;
}

function start(role, load) {
  onSubmit('login', async () => {
    token = (await api(`/api/${role}/login`, {phone: val('phone'), password: val('password')})).token;
    byId('login').classList.add('d-none');
    byId('work').classList.remove('d-none');
    live(token, () => load().catch(e => say(e.message)));
  });
  byId('refresh').onclick = () => { say(''); load().catch(e => say(e.message)); };
}

// Reloads the page data when the server reports a change; reconnects if the link drops.
function live(token, reload) {
  const socket = new WebSocket(location.origin.replace(/^http/, 'ws') + '/ws');
  socket.onopen = () => { socket.send(token); reload(); };
  socket.onmessage = event => {
    say(event.data);
    reload();
  };
  socket.onclose = () => setTimeout(() => live(token, reload), 5000);
}

async function notices(token) {
  let box = document.getElementById('notices');
  if (!box) {
    box = Object.assign(document.createElement('div'), {id: 'notices', className: 'alert alert-info'});
    document.getElementById('message').after(box);
  }
  const list = await api('/api/notifications', null, token);
  box.classList.toggle('d-none', !list.length);
  box.replaceChildren(...list.map(n => Object.assign(document.createElement('div'),
      {textContent: `${new Date(n.createdAt).toLocaleTimeString()} · ${n.message}`})));
}

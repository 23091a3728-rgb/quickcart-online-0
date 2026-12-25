// Draggable 3D stand-in (box, can, bottle, bag) used when a product has no .glb model.
function shape3d(shape, imageUrl) {
  const stage = document.createElement('div');
  stage.style.cssText = 'perspective:600px;height:180px;position:relative;touch-action:none;cursor:grab';
  const obj = document.createElement('div');
  obj.style.cssText = 'position:absolute;left:50%;top:50%;transform-style:preserve-3d';
  stage.append(obj);
  function face(w, h, turn, depth, y) {
    const f = document.createElement('div');
    f.style.cssText = `position:absolute;width:${w}px;height:${h}px;left:${-w / 2}px;top:${y - h / 2}px;` +
        `background:#7bbf8e;border:1px solid #5a9c6d;transform:rotateY(${turn}deg) translateZ(${depth}px)`;
    obj.append(f);
    return f;
  }
  const picture = imageUrl && `url("${encodeURI(imageUrl)}")`;
  if (shape === 'CAN' || shape === 'BOTTLE') {
    const n = 16, r = 38, w = Math.ceil(2 * r * Math.tan(Math.PI / n));
    const h = shape === 'CAN' ? 110 : 100;
    for (let i = 0; i < n; i++) {
      const f = face(w, h, i * 360 / n, r, 10);
      f.style.border = '0';
      f.style.filter = `brightness(${0.8 + 0.2 * Math.cos(i * 2 * Math.PI / n)})`;
      if (picture) Object.assign(f.style, {backgroundImage: picture, backgroundSize: `${w * n}px 100%`,
          backgroundPosition: `${-i * w}px 0`});
      if (shape === 'BOTTLE') face(7, 35, i * 360 / n, 16, -57);
    }
  } else {
    const w = 100, h = shape === 'BAG' ? 130 : 120, d = shape === 'BAG' ? 30 : 56;
    [[w, 0, d], [d, 90, w], [w, 180, d], [d, 270, w]].forEach(([width, turn, depth]) => {
      const f = face(width, h, turn, depth / 2, 0);
      if (shape === 'BAG') f.style.borderRadius = '18px 18px 4px 4px';
      if (picture && width === w) Object.assign(f.style, {backgroundImage: picture, backgroundSize: 'cover'});
    });
  }
  let angle = -25, last = null;
  const draw = () => obj.style.transform = `rotateX(-12deg) rotateY(${angle}deg)`;
  stage.onpointerdown = e => { last = e.clientX; stage.setPointerCapture(e.pointerId); };
  stage.onpointerup = stage.onpointercancel = () => last = null;
  stage.onpointermove = e => {
    if (last === null) return;
    angle += e.clientX - last;
    last = e.clientX;
    draw();
  };
  draw();
  return stage;
}

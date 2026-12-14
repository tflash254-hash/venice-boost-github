(function () {
  if (window.__vb) return; window.__vb = true;

  const css = document.createElement('style');
  css.textContent = `
    .vb-btn{position:absolute;right:10px;bottom:150px;z-index:99999;
      background:linear-gradient(135deg,#fe2c55,#8a2be2);color:#fff;border:0;
      border-radius:22px;padding:9px 16px;font:600 13px -apple-system,sans-serif;
      box-shadow:0 4px 14px rgba(0,0,0,.45);letter-spacing:.2px}`;
  document.head.appendChild(css);

  let rafPending = false;
  function tag() {
    rafPending = false;
    const nodes = document.querySelectorAll('[data-e2e="recommend-list-item-container"]:not([data-vb]), article:not([data-vb])');
    for (let i = 0; i < nodes.length; i++) {
      const el = nodes[i];
      el.setAttribute('data-vb', '1');
      if (!el.style.position) el.style.position = 'relative';
      const b = document.createElement('button');
      b.className = 'vb-btn';
      b.textContent = 'Boost';
      b.onclick = e => {
        e.stopPropagation(); e.preventDefault();
        const a = el.querySelector('a[href*="/video/"]');
        BoostBridge.onBoost(a ? a.href : location.href);
      };
      el.appendChild(b);
    }
  }

  function scheduleTag() {
    if (!rafPending) {
      rafPending = true;
      requestAnimationFrame(tag);
    }
  }

  new MutationObserver(scheduleTag).observe(document.body, { childList: true, subtree: true });
  setInterval(scheduleTag, 2500);
  tag();
})();

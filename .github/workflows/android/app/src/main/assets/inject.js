(function () {
  if (window.__vb) return; window.__vb = true;

  const css = document.createElement('style');
  css.textContent = `
    .vb-btn{position:absolute;right:10px;bottom:150px;z-index:99999;
      background:linear-gradient(135deg,#fe2c55,#8a2be2);color:#fff;border:0;
      border-radius:22px;padding:9px 16px;font:600 13px -apple-system,sans-serif;
      box-shadow:0 4px 14px rgba(0,0,0,.45);letter-spacing:.2px}`;
  document.head.appendChild(css);

  const seen = new WeakSet();
  function tag() {
    document.querySelectorAll('[data-e2e="recommend-list-item-container"], article').forEach(el => {
      if (seen.has(el) || el.querySelector('.vb-btn')) return;
      seen.add(el);
      const cs = getComputedStyle(el);
      if (cs.position === 'static') el.style.position = 'relative';
      const b = document.createElement('button');
      b.className = 'vb-btn';
      b.textContent = 'Boost';
      b.onclick = e => {
        e.stopPropagation(); e.preventDefault();
        const a = el.querySelector('a[href*="/video/"]');
        BoostBridge.onBoost(a ? a.href : location.href);
      };
      el.appendChild(b);
    });
  }

  new MutationObserver(tag).observe(document.body, { childList: true, subtree: true });
  setInterval(tag, 1200);
  tag();
})();

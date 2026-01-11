(function(){
    const hamburger = document.getElementById('hamburgerBtn');
    const sidebar = document.getElementById('sidebar-wrapper');
    const mobileOverlay = document.getElementById('mobile-overlay');

    if (!hamburger || !sidebar) { console.warn('Missing sidebar or hamburger element'); return; }

    const isMobile = () => window.matchMedia('(max-width: 767.98px)').matches;
    const KEY = 'rams_sidebar_open';

    function openSidebar(store = true) {
      sidebar.classList.add('open');
      document.body.classList.add('sidebar-open'); // used for hamburger move
      if (isMobile() && mobileOverlay) mobileOverlay.classList.add('show');
      if (store) localStorage.setItem(KEY, 'true');
    }
    function closeSidebar(store = true) {
      sidebar.classList.remove('open');
      document.body.classList.remove('sidebar-open');
      if (mobileOverlay) mobileOverlay.classList.remove('show');
      if (store) localStorage.setItem(KEY, 'false');
    }
    function toggleSidebar() { sidebar.classList.contains('open') ? closeSidebar() : openSidebar(); }

    hamburger.addEventListener('click', (e) => { e.preventDefault(); toggleSidebar(); });

    const hideBtn = document.getElementById('sidebar-hide-btn');
    if (hideBtn) hideBtn.addEventListener('click', (e) => { e.preventDefault(); closeSidebar(); });

    if (mobileOverlay) mobileOverlay.addEventListener('click', closeSidebar);
    document.addEventListener('keydown', (ev) => { if (ev.key === 'Escape') closeSidebar(); });

    // restore state on load
    document.addEventListener('DOMContentLoaded', () => {
      const v = localStorage.getItem(KEY);
      if (v === 'true') openSidebar(false); else closeSidebar(false);
	  requestAnimationFrame(() => {
	     // use a tiny delay to ensure CSS layout has applied
	     setTimeout(() => document.body.classList.remove('no-transition'), 1);
	   });
    });

    // tidy overlay when resizing
    window.addEventListener('resize', () => { if (!isMobile() && mobileOverlay) mobileOverlay.classList.remove('show'); });

  })();

(function() {
  const nav = document.createElement('nav');
  nav.className = 'navbar';
  nav.innerHTML = `
    <a href="/" class="navbar-brand">
      <img src="/images/logo.png" alt="Logo" onerror="this.style.display='none'">
      Online Voting System
    </a>
    <div class="navbar-links">
      <div id="auth-nav-links">
        <a href="/">Home</a>
        <a href="/pages/results.html">Results</a>
        <a href="/pages/admin-login.html">Admin</a>
        <a href="/pages/voter-login.html">Voter Login</a>
      </div>
      <div id="admin-nav-links" class="hidden" style="display:contents">
        <a href="/">Home</a>
        <a href="/pages/admin-dashboard.html">Dashboard</a>
        <a href="/pages/admin-candidates.html">Candidates</a>
        <a href="/pages/admin-voters.html">Voters</a>
        <a href="/pages/results.html">Results</a>
      </div>
      <div id="voter-nav-links" class="hidden" style="display:contents">
        <a href="/">Home</a>
        <a href="/pages/voter-dashboard.html">My Dashboard</a>
        <a href="/pages/voter-vote.html">Vote</a>
        <a href="/pages/results.html">Results</a>
      </div>
      <button id="logout-btn" class="hidden">Sign Out</button>
    </div>
  `;
  document.body.insertBefore(nav, document.body.firstChild);


  if (typeof renderNavbar === 'function') renderNavbar();
})();

const API = {
  async request(method, path, body) {
    const opts = { method, credentials: 'include', headers: { 'Content-Type': 'application/json' } };
    if (body) opts.body = JSON.stringify(body);
    const res = await fetch('/api' + path, opts);
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.message || 'Request failed');
    return data;
  },
  get: (path) => API.request('GET', path),
  post: (path, body) => API.request('POST', path, body),
  put: (path, body) => API.request('PUT', path, body),
  del: (path) => API.request('DELETE', path),
};


function showToast(message, type = 'default', duration = 3500) {
  let container = document.getElementById('toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toast-container';
    container.className = 'toast-container';
    document.body.appendChild(container);
  }
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.textContent = message;
  container.appendChild(toast);
  setTimeout(() => { toast.style.opacity = '0'; toast.style.transform = 'translateX(20px)'; toast.style.transition = 'all .3s'; setTimeout(() => toast.remove(), 300); }, duration);
}


async function getSession() {
  try { return await API.get('/auth/session'); } catch { return { authenticated: false }; }
}

async function requireAdmin() {
  const s = await getSession();
  if (!s.authenticated || s.role !== 'admin') { window.location.href = '/pages/admin-login.html'; return null; }
  return s;
}

async function requireVoter() {
  const s = await getSession();
  if (!s.authenticated || s.role !== 'voter') { window.location.href = '/pages/voter-login.html'; return null; }
  return s;
}


async function renderNavbar() {
  const s = await getSession();
  const logoutBtn = document.getElementById('logout-btn');
  const adminLinks = document.getElementById('admin-nav-links');
  const voterLinks = document.getElementById('voter-nav-links');
  const authLinks = document.getElementById('auth-nav-links');

  if (s.authenticated && s.role === 'admin') {
    if (adminLinks) adminLinks.classList.remove('hidden');
    if (authLinks) authLinks.classList.add('hidden');
    if (logoutBtn) { logoutBtn.classList.remove('hidden'); logoutBtn.onclick = () => logout('admin'); }
  } else if (s.authenticated && s.role === 'voter') {
    if (voterLinks) voterLinks.classList.remove('hidden');
    if (authLinks) authLinks.classList.add('hidden');
    if (logoutBtn) { logoutBtn.classList.remove('hidden'); logoutBtn.onclick = () => logout('voter'); }
  } else {
    if (logoutBtn) logoutBtn.classList.add('hidden');
  }

  document.querySelectorAll('.navbar-links a').forEach(a => {
    if (a.href && window.location.pathname.startsWith(new URL(a.href, location).pathname.replace(/\/$/, ''))) a.classList.add('active');
  });
}

async function logout(role) {
  try {
    await API.post(`/auth/${role}/logout`);
    window.location.href = '/';
  } catch { window.location.href = '/'; }
}


function openModal(id) { document.getElementById(id).classList.add('open'); }
function closeModal(id) { document.getElementById(id).classList.remove('open'); }
document.addEventListener('click', e => {
  if (e.target.classList.contains('modal-overlay')) e.target.classList.remove('open');
});


function fmtDate(iso) {
  if (!iso) return '';
  return new Date(iso).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
}


function statusBadge(status) {
  const map = { active: 'badge-active', not_started: 'badge-warning', ended: 'badge-muted' };
  const labels = { active: 'Active', not_started: 'Not Started', ended: 'Ended' };
  return `<span class="badge ${map[status] || 'badge-muted'}">${labels[status] || status}</span>`;
}

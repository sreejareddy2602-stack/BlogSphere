/* ═══════════════════════════════════════
   BlogSphere — script.js
   Works for: index.html, login.html,
              signup.html, post.html
═══════════════════════════════════════ */

/* ── Backend API URL (change when Tomcat runs) ── */
const API = 'http://localhost:8080/BlogSphere';

/* ── Current logged-in user ── */
const currentUser = JSON.parse(localStorage.getItem('bs_user') || 'null');

/* ════════════════════════════════
   ON PAGE LOAD
════════════════════════════════ */
document.addEventListener('DOMContentLoaded', () => {
  syncNavAuth();

  const page = window.location.pathname;

  if (page.includes('login'))   initLogin();
  else if (page.includes('signup')) initSignup();
  else if (page.includes('post'))   initPostPage();
  else                              initIndex();
});

/* ════════════════════════════════
   NAVBAR AUTH SYNC
════════════════════════════════ */
function syncNavAuth() {
  const signinLink = document.getElementById('signinLink');
  const userPill   = document.getElementById('userPill');
  if (!signinLink || !userPill) return;

  if (currentUser) {
    signinLink.style.display = 'none';
    userPill.classList.add('show');
    document.getElementById('userAv').textContent      = currentUser.name[0].toUpperCase();
    document.getElementById('userNameNav').textContent = currentUser.name.split(' ')[0];
    userPill.onclick = logout;
  }
}

function logout() {
  if (!confirm('Sign out?')) return;
  localStorage.removeItem('bs_user');
  showToast('Signed out');
  setTimeout(() => window.location.href = 'index.html', 800);
}

/* ════════════════════════════════
   INDEX PAGE
════════════════════════════════ */
function initIndex() {
  loadPosts();
}

/* Load posts saved in localStorage (real published posts only) */
function loadPosts() {
  const saved = JSON.parse(localStorage.getItem('bs_posts') || '[]');

  /* Also try backend API */
  fetch(API + '/api/posts')
    .then(r => r.json())
    .then(apiPosts => {
      /* Merge API posts with local, remove duplicates by id */
      const all = [...apiPosts, ...saved];
      const unique = all.filter((p, i, arr) =>
        arr.findIndex(x => String(x.id) === String(p.id)) === i
      );
      renderGrid(unique);
    })
    .catch(() => {
      /* Backend offline — show only locally published posts */
      renderGrid(saved);
    });
}

/* Render blog cards */
function renderGrid(posts) {
  const grid       = document.getElementById('blogs');
  const emptyState = document.getElementById('emptyState');
  if (!grid) return;

  if (!posts || posts.length === 0) {
    /* Show empty message — no cards */
    if (emptyState) emptyState.style.display = 'block';
    return;
  }

  /* Hide empty message */
  if (emptyState) emptyState.style.display = 'none';

  /* Build cards */
  const cards = posts.map(p => {
    const name    = p.author || p.authorName || 'Unknown';
    const date    = p.createdAt || p.created_at || '';
    const imgSrc  = p.imgUrl || 'https://images.unsplash.com/photo-1499750310107-5fef28a66643?w=800&q=80';
    const fallback = 'https://images.unsplash.com/photo-1499750310107-5fef28a66643?w=800&q=80';
    return `
      <a class="blog-card" href="post.html?id=${p.id}" data-cat="${p.category}">
        <img class="card-img" src="${imgSrc}" alt="${esc(p.title)}"
             onerror="this.src='${fallback}'" />
        <div class="card-body">
          <div class="card-author">
            <div class="avatar">${name[0].toUpperCase()}</div>
            <div>
              <span class="author-name">${esc(name)}</span>
              <span class="post-date">Posted on ${esc(date)}</span>
            </div>
          </div>
          <h2 class="card-title">${esc(p.title)}</h2>
          <p class="card-excerpt">${esc(p.excerpt || '')}</p>
          <div class="card-footer">
            <span class="cat-tag">${esc(p.category)}</span>
            <span class="read-more">Read more →</span>
          </div>
        </div>
      </a>`;
  }).join('');

  /* Keep empty state in DOM but replace card area */
  const existing = grid.querySelectorAll('.blog-card');
  existing.forEach(c => c.remove());
  grid.insertAdjacentHTML('beforeend', cards);
}

/* ── Category filter ── */
function filterCat(cat, btn) {
  document.querySelectorAll('.cat-pill').forEach(b => b.classList.remove('active'));
  btn.classList.add('active');
  document.getElementById('searchInput').value = '';

  const cards = document.querySelectorAll('.blog-card');
  let visible = 0;
  cards.forEach(c => {
    const show = cat === 'All' || c.dataset.cat === cat;
    c.style.display = show ? 'block' : 'none';
    if (show) visible++;
  });

  /* Show / hide empty state */
  const emptyState = document.getElementById('emptyState');
  if (emptyState) emptyState.style.display = visible === 0 ? 'block' : 'none';
}

/* ── Search filter ── */
function filterBlogs() {
  const q = document.getElementById('searchInput').value.toLowerCase().trim();
  document.querySelectorAll('.cat-pill').forEach(b => b.classList.remove('active'));
  document.querySelector('.cat-pill').classList.add('active');

  const cards = document.querySelectorAll('.blog-card');
  let visible = 0;
  cards.forEach(c => {
    const show = !q || c.innerText.toLowerCase().includes(q);
    c.style.display = show ? 'block' : 'none';
    if (show) visible++;
  });

  const emptyState = document.getElementById('emptyState');
  if (emptyState) emptyState.style.display = visible === 0 ? 'block' : 'none';
}

/* ════════════════════════════════
   CREATE / PUBLISH POST
════════════════════════════════ */
function openCreateModal() {
  if (!currentUser) {
    showToast('Please sign in to write a blog');
    setTimeout(() => window.location.href = 'login.html', 1000);
    return;
  }
  document.getElementById('createOverlay').classList.add('open');
}

function closeModal() {
  document.getElementById('createOverlay').classList.remove('open');
  document.getElementById('createErr').classList.remove('show');
}

function publishPost() {
  const title   = document.getElementById('postTitle').value.trim();
  const cat     = document.getElementById('postCat').value;
  const img     = document.getElementById('postImg').value.trim();
  const content = document.getElementById('postContent').value.trim();
  const errEl   = document.getElementById('createErr');

  /* Validation */
  if (!title || !cat || !content) {
    errEl.textContent = 'Please fill Title, Category and Content.';
    errEl.classList.add('show');
    return;
  }
  errEl.classList.remove('show');

  /* Build post object */
  const now    = new Date();
  const hour   = now.getHours();
  const ampm   = hour >= 12 ? 'pm' : 'am';
  const h12    = String(hour % 12 || 12).padStart(2, '0');
  const mins   = String(now.getMinutes()).padStart(2, '0');
  const day    = String(now.getDate()).padStart(2, '0');
  const month  = String(now.getMonth() + 1).padStart(2, '0');
  const year   = now.getFullYear();
  const dateStr = `${day}/${month}/${year} ${h12}:${mins} ${ampm}`;

  const newPost = {
    id:        'local_' + Date.now(),
    author:    currentUser.name,
    createdAt: dateStr,
    category:  cat,
    title:     title,
    excerpt:   content.replace(/<[^>]*>/g, '').slice(0, 140) + '…',
    imgUrl:    img || '',
    content:   '<p>' + content.replace(/\n\n/g, '</p><p>').replace(/\n/g, '<br>') + '</p>',
  };

  /* Save to localStorage */
  const saved = JSON.parse(localStorage.getItem('bs_posts') || '[]');
  saved.unshift(newPost);
  localStorage.setItem('bs_posts', JSON.stringify(saved));

  /* Try sending to backend */
  fetch(API + '/api/posts', {
    method:  'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      userId:   currentUser.id,
      category: cat,
      title:    title,
      excerpt:  newPost.excerpt,
      content:  newPost.content,
      imgUrl:   newPost.imgUrl,
    }),
  })
  .then(r => r.json())
  .then(data => {
    /* Update the id with backend's real id */
    if (data.id) {
      newPost.id = data.id;
      saved[0].id = data.id;
      localStorage.setItem('bs_posts', JSON.stringify(saved));
    }
  })
  .catch(() => { /* backend offline, saved locally */ });

  /* Add card immediately to grid without reload */
  const emptyState = document.getElementById('emptyState');
  if (emptyState) emptyState.style.display = 'none';

  const fallback = 'https://images.unsplash.com/photo-1499750310107-5fef28a66643?w=800&q=80';
  const imgSrc   = newPost.imgUrl || fallback;

  const card = document.createElement('a');
  card.className   = 'blog-card';
  card.dataset.cat = cat;
  card.href        = `post.html?id=${newPost.id}`;
  card.innerHTML   = `
    <img class="card-img" src="${imgSrc}" alt="${esc(title)}"
         onerror="this.src='${fallback}'" />
    <div class="card-body">
      <div class="card-author">
        <div class="avatar">${currentUser.name[0].toUpperCase()}</div>
        <div>
          <span class="author-name">${esc(currentUser.name)}</span>
          <span class="post-date">Posted on ${dateStr}</span>
        </div>
      </div>
      <h2 class="card-title">${esc(title)}</h2>
      <p class="card-excerpt">${esc(newPost.excerpt)}</p>
      <div class="card-footer">
        <span class="cat-tag">${esc(cat)}</span>
        <span class="read-more">Read more →</span>
      </div>
    </div>`;

  document.getElementById('blogs').prepend(card);

  /* Reset form & close modal */
  document.getElementById('postTitle').value   = '';
  document.getElementById('postCat').value     = '';
  document.getElementById('postImg').value     = '';
  document.getElementById('postContent').value = '';
  closeModal();
  showToast('Blog published! 🚀');
}

/* Modal close on overlay click or Escape */
document.addEventListener('click', e => {
  const overlay = document.getElementById('createOverlay');
  if (overlay && e.target === overlay) closeModal();
});
document.addEventListener('keydown', e => {
  if (e.key === 'Escape') closeModal();
});

/* ════════════════════════════════
   POST DETAIL PAGE (post.html)
════════════════════════════════ */
function initPostPage() {
  const id = new URLSearchParams(window.location.search).get('id');
  if (!id) { showError(); return; }

  /* Try backend first */
  fetch(API + '/api/posts?id=' + id)
    .then(r => r.json())
    .then(p => { if (p && p.id) renderPost(p); else tryLocal(id); })
    .catch(() => tryLocal(id));
}

function tryLocal(id) {
  const saved = JSON.parse(localStorage.getItem('bs_posts') || '[]');
  const post  = saved.find(p => String(p.id) === String(id));
  if (post) renderPost(post);
  else showError();
}

function renderPost(p) {
  const name    = p.author || p.authorName || 'Unknown';
  const date    = p.createdAt || p.created_at || '';
  const fallback = 'https://images.unsplash.com/photo-1499750310107-5fef28a66643?w=800&q=80';

  document.title = p.title + ' — BlogSphere';

  document.getElementById('postCat').textContent    = p.category;
  document.getElementById('postTitle').textContent  = p.title;
  document.getElementById('postAuthor').textContent = name;
  document.getElementById('postDate').textContent   = 'Posted on ' + date;
  document.getElementById('postAvatar').textContent = name[0].toUpperCase();
  document.getElementById('postBody').innerHTML     = p.content || '';

  const img = document.getElementById('postImg');
  img.src = p.imgUrl || fallback;
  img.onerror = () => { img.src = fallback; };

  document.getElementById('loadingState').style.display = 'none';
  document.getElementById('postDetail').style.display   = 'block';
}

function showError() {
  document.getElementById('loadingState').style.display = 'none';
  document.getElementById('errorState').style.display   = 'block';
}

/* ════════════════════════════════
   LOGIN PAGE
════════════════════════════════ */
function initLogin() {
  if (currentUser) { window.location.href = 'index.html'; return; }

  const form = document.getElementById('loginForm');
  if (form) form.addEventListener('submit', handleLogin);
}

async function handleLogin(e) {
  e.preventDefault();
  const email  = document.getElementById('email').value.trim();
  const pass   = document.getElementById('password').value;
  const errEl  = document.getElementById('loginErr');
  const sucEl  = document.getElementById('loginSuc');
  const btn    = document.getElementById('loginBtn');

  errEl.classList.remove('show');
  sucEl.classList.remove('show');
  btn.disabled = true;
  btn.textContent = 'Signing in…';

  /* Try backend */
  try {
    const res  = await fetch(API + '/api/auth?action=login', {
      method:  'POST',
      headers: { 'Content-Type': 'application/json' },
      body:    JSON.stringify({ email, password: pass }),
    });
    const data = await res.json();
    if (res.ok) { doLogin(data, sucEl); return; }
    errEl.textContent = data.error || 'Wrong email or password';
    errEl.classList.add('show');
  } catch {
    /* Offline fallback — check localStorage users */
    const users = JSON.parse(localStorage.getItem('bs_users') || '[]');
    const user  = users.find(u => u.email === email && u.password === pass);
    if (user) {
      doLogin({ id: user.id, name: user.name, email: user.email }, sucEl);
      return;
    }
    errEl.textContent = 'Wrong email or password';
    errEl.classList.add('show');
  }

  btn.disabled = false;
  btn.textContent = 'Sign In';
}

function doLogin(user, sucEl) {
  localStorage.setItem('bs_user', JSON.stringify(user));
  sucEl.textContent = 'Login successful! Redirecting…';
  sucEl.classList.add('show');
  setTimeout(() => window.location.href = 'index.html', 800);
}

/* ════════════════════════════════
   SIGNUP PAGE
════════════════════════════════ */
function initSignup() {
  if (currentUser) { window.location.href = 'index.html'; return; }

  const form = document.getElementById('signupForm');
  if (form) form.addEventListener('submit', handleSignup);
}

async function handleSignup(e) {
  e.preventDefault();
  const name    = document.getElementById('fullName').value.trim();
  const email   = document.getElementById('email').value.trim();
  const pass    = document.getElementById('password').value;
  const confirm = document.getElementById('confirmPassword').value;
  const errEl   = document.getElementById('signupErr');
  const sucEl   = document.getElementById('signupSuc');
  const btn     = document.getElementById('signupBtn');

  errEl.classList.remove('show');
  sucEl.classList.remove('show');

  if (pass !== confirm) {
    errEl.textContent = 'Passwords do not match';
    errEl.classList.add('show');
    return;
  }
  if (pass.length < 6) {
    errEl.textContent = 'Password must be at least 6 characters';
    errEl.classList.add('show');
    return;
  }

  btn.disabled = true;
  btn.textContent = 'Creating account…';

  /* Try backend */
  try {
    const res  = await fetch(API + '/api/auth?action=register', {
      method:  'POST',
      headers: { 'Content-Type': 'application/json' },
      body:    JSON.stringify({ name, email, password: pass }),
    });
    const data = await res.json();
    if (res.ok) { doLogin({ id: data.id, name, email }, sucEl); return; }
    errEl.textContent = data.error || 'Registration failed';
    errEl.classList.add('show');
  } catch {
    /* Offline fallback — save in localStorage */
    const users = JSON.parse(localStorage.getItem('bs_users') || '[]');
    if (users.find(u => u.email === email)) {
      errEl.textContent = 'Email already registered';
      errEl.classList.add('show');
      btn.disabled = false;
      btn.textContent = 'Create Account';
      return;
    }
    const newUser = { id: Date.now(), name, email, password: pass };
    users.push(newUser);
    localStorage.setItem('bs_users', JSON.stringify(users));
    doLogin({ id: newUser.id, name, email }, sucEl);
    return;
  }

  btn.disabled = false;
  btn.textContent = 'Create Account';
}

/* ════════════════════════════════
   UTILITY
════════════════════════════════ */
function esc(s) {
  if (!s) return '';
  return String(s)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

let toastTimer;
function showToast(msg) {
  const t = document.getElementById('toast');
  if (!t) return;
  t.textContent = msg;
  t.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.remove('show'), 3000);
}
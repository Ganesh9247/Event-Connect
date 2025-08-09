// Firebase config (replace with your project's config)
const firebaseConfig = {
  apiKey: "YOUR_API_KEY",
  authDomain: "YOUR_PROJECT.firebaseapp.com",
  projectId: "YOUR_PROJECT_ID",
  // ...
};
firebase.initializeApp(firebaseConfig);
const auth = firebase.auth();

const API_BASE = "http://localhost:8080/api"; // change for production

// UI helpers
const btnLogin = document.getElementById('btn-login');
const btnLogout = document.getElementById('btn-logout');

btnLogin?.addEventListener('click', () => {
  const email = prompt("Email:");
  const pwd = prompt("Password:");
  if (!email || !pwd) return;
  auth.signInWithEmailAndPassword(email, pwd)
    .catch(err => {
      if (err.code === 'auth/user-not-found') {
        if (confirm("User not found. Create account?")) {
          auth.createUserWithEmailAndPassword(email, pwd)
            .catch(e => alert(e.message));
        }
      } else alert(err.message)
    });
});

btnLogout?.addEventListener('click', () => auth.signOut());

auth.onAuthStateChanged(async user => {
  if (user) {
    btnLogin.style.display = 'none';
    btnLogout.style.display = 'inline-block';
    // fetch my registrations if on index
    if (document.getElementById('my-registrations')) {
      const token = await user.getIdToken();
      fetch(`${API_BASE}/users/registrations`, {
        headers: { Authorization: `Bearer ${token}` }
      }).then(r => r.json()).then(list => {
        const ul = document.getElementById('my-registrations');
        ul.innerHTML = '';
        list.forEach(reg => {
          const li = document.createElement('li');
          li.className = 'list-group-item';
          li.innerText = `Event ID ${reg.eventId} — ${reg.userEmail}`;
          ul.appendChild(li);
        });
      });
    }
  } else {
    btnLogin.style.display = 'inline-block';
    btnLogout.style.display = 'none';
  }
});

// Helper to call API with token
async function apiFetch(path, opts={}) {
  const user = auth.currentUser;
  const headers = opts.headers || {};
  if (user) {
    const token = await user.getIdToken();
    headers['Authorization'] = `Bearer ${token}`;
  }
  headers['Content-Type'] = 'application/json';
  return fetch(`${API_BASE}${path}`, { ...opts, headers });
}

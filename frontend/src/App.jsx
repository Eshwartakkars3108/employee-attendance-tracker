import { useState, useEffect } from 'react';
import { createRoot } from 'react-dom/client';
import './style.css';

function App() {
  const [auth, setAuth] = useState('');
  const [me, setMe] = useState(null);
  const [days, setDays] = useState([]);
  const [leaves, setLeaves] = useState([]);
  const [error, setError] = useState('');

  async function api(path, method = 'GET', body, header = auth) {
    const res = await fetch('/api' + path, {
      method,
      headers: { Authorization: header, 'Content-Type': 'application/json' },
      body: body && JSON.stringify(body),
    });
    if (!res.ok) {
      const messages = { 401: 'Wrong username or password', 409: 'Already done, or check in first', 400: 'Check the dates and reason' };
      throw new Error(messages[res.status] || 'Request failed (' + res.status + ')');
    }
    return res.json();
  }
  const run = (fn) => async (e) => {
    e?.preventDefault();
    try { setError(''); await fn(e); } catch (err) { setError(err.message); }
  };
  const load = async () => {
    setDays(await api('/attendance'));
    setLeaves(await api('/leaves'));
  };
  useEffect(() => { if (me) run(load)(); }, [me]);

  const login = run(async (e) => {
    const f = Object.fromEntries(new FormData(e.target));
    const header = 'Basic ' + btoa(f.username + ':' + f.password);
    setMe(await api('/me', 'GET', null, header));
    setAuth(header);
  });
  const act = (path, method, body) => run(async () => { await api(path, method, body); await load(); });

  if (!me) return (
    <main>
      <h1>Attendance and leave</h1>
      <form onSubmit={login}>
        <input name="username" placeholder="Username" required />
        <input name="password" type="password" placeholder="Password" required />
        <button>Log in</button>
      </form>
      <p role="alert">{error}</p>
    </main>
  );

  return (
    <main>
      <h1>Attendance and leave</h1>
      <p>Signed in as {me.username} ({me.role.toLowerCase()}) <button onClick={() => location.reload()}>Log out</button></p>
      <p role="alert">{error}</p>

      <h2>Attendance</h2>
      <button onClick={act('/attendance/check-in', 'POST')}>Check in</button>{' '}
      <button onClick={act('/attendance/check-out', 'POST')}>Check out</button>
      <table><thead><tr><th>Name</th><th>Date</th><th>In</th><th>Out</th></tr></thead>
        <tbody>{days.map((d) => <tr key={d.id}><td>{d.user.username}</td><td>{d.workDate}</td><td>{d.checkIn}</td><td>{d.checkOut || 'Not yet'}</td></tr>)}</tbody></table>

      <h2>Leave</h2>
      <form onSubmit={run(async (e) => {
        const form = e.target;
        await api('/leaves', 'POST', Object.fromEntries(new FormData(form)));
        form.reset();
        await load();
      })}>
        <label>From <input name="fromDate" type="date" required /></label>
        <label>To <input name="toDate" type="date" required /></label>
        <input name="reason" placeholder="Reason" required />
        <button>Request leave</button>
      </form>
      <table><thead><tr><th>Name</th><th>Dates</th><th>Reason</th><th>Status</th></tr></thead>
        <tbody>{leaves.map((l) => <tr key={l.id}>
          <td>{l.user.username}</td><td>{l.fromDate} to {l.toDate}</td><td>{l.reason}</td>
          <td>{l.status.toLowerCase()}{' '}
            {me.role !== 'EMPLOYEE' && l.status === 'PENDING' && l.user.id !== me.id && <>
              <button onClick={act('/leaves/' + l.id, 'PATCH', { status: 'APPROVED' })}>Approve</button>{' '}
              <button onClick={act('/leaves/' + l.id, 'PATCH', { status: 'REJECTED' })}>Reject</button>
            </>}
          </td></tr>)}</tbody></table>
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);

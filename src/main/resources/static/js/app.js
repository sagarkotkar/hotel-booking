// Hotel Booking frontend — talks to the Spring Boot REST API using HTTP Basic auth.
// Credentials are kept in sessionStorage, so closing the tab logs you out.

const state = { auth: null, user: null, rooms: [], bookingRoom: null, authMode: 'login' };

const $ = (sel) => document.querySelector(sel);
const money = (n) => '₹' + Number(n).toLocaleString('en-IN');
const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

// ---------- API ----------
async function api(path, { method = 'GET', body, auth = state.auth } = {}) {
    const headers = {
        Accept: 'application/json',
        // Makes Spring Security answer 401 without the browser's native login popup.
        'X-Requested-With': 'XMLHttpRequest',
    };
    if (auth) headers.Authorization = 'Basic ' + auth;
    if (body !== undefined) headers['Content-Type'] = 'application/json';

    const res = await fetch(path, { method, headers, body: body !== undefined ? JSON.stringify(body) : undefined });
    const text = await res.text();
    const data = text ? JSON.parse(text) : null;
    if (!res.ok) {
        const msg = data?.detail || data?.message || data?.error ||
            ({ 401: 'Wrong username or password', 403: 'You are not allowed to do that' }[res.status]) ||
            `Request failed (${res.status})`;
        throw Object.assign(new Error(msg), { status: res.status });
    }
    return data;
}

// ---------- Auth ----------
function saveAuth(auth) {
    state.auth = auth;
    try { auth ? sessionStorage.setItem('auth', auth) : sessionStorage.removeItem('auth'); } catch { /* ignore */ }
}

async function loadUser() {
    if (!state.auth) { state.user = null; return; }
    try {
        state.user = await api('/api/auth/me');
    } catch {
        saveAuth(null);
        state.user = null;
    }
}

const isAdmin = () => state.user?.roles.includes('ROLE_ADMIN');

function renderSession() {
    const loggedIn = !!state.user;
    $('#whoami').textContent = loggedIn ? `${state.user.username}${isAdmin() ? ' (admin)' : ''}` : '';
    $('#loginBtn').hidden = loggedIn;
    $('#logoutBtn').hidden = !loggedIn;
    document.querySelectorAll('[data-auth]').forEach((el) => {
        el.hidden = el.dataset.auth === 'admin' ? !isAdmin() : !loggedIn;
    });
}

function openAuth(mode = 'login') {
    setAuthMode(mode);
    $('#authForm').reset();
    $('#authError').hidden = true;
    $('#authDialog').showModal();
}

function setAuthMode(mode) {
    state.authMode = mode;
    document.querySelectorAll('.dialog-tabs button').forEach((b) =>
        b.classList.toggle('active', b.dataset.mode === mode));
    $('#authSubmit').textContent = mode === 'login' ? 'Log in' : 'Create account';
}

async function submitAuth(e) {
    e.preventDefault();
    const f = new FormData(e.target);
    const username = f.get('username').trim();
    const password = f.get('password');
    const err = $('#authError');
    err.hidden = true;
    try {
        if (state.authMode === 'register') {
            await api('/api/auth/register', { method: 'POST', body: { username, password }, auth: null });
        }
        const auth = btoa(unescape(encodeURIComponent(`${username}:${password}`)));
        state.user = await api('/api/auth/me', { auth });
        saveAuth(auth);
        $('#authDialog').close();
        renderSession();
        toast(state.authMode === 'register' ? `Welcome, ${username}!` : `Logged in as ${username}`);
        refresh();
    } catch (ex) {
        err.textContent = ex.message;
        err.hidden = false;
    }
}

function logout() {
    saveAuth(null);
    state.user = null;
    renderSession();
    showView('rooms');
    toast('Logged out');
}

// ---------- Views ----------
function showView(name) {
    document.querySelectorAll('.view').forEach((v) => (v.hidden = v.id !== `view-${name}`));
    document.querySelectorAll('#tabs button').forEach((b) => b.classList.toggle('active', b.dataset.view === name));
    state.view = name;
    refresh();
}

function refresh() {
    if (state.view === 'bookings') loadMyBookings();
    else if (state.view === 'admin') { loadAdminRooms(); loadAllBookings(); }
    else loadRooms();
}

// Rooms
async function loadRooms() {
    const grid = $('#roomGrid');
    try {
        state.rooms = await api('/api/rooms', { auth: null });
    } catch (ex) {
        grid.innerHTML = `<div class="empty">Could not load rooms: ${esc(ex.message)}</div>`;
        return;
    }
    if (!state.rooms.length) {
        grid.innerHTML = '<div class="empty">No rooms yet.</div>';
        return;
    }
    grid.innerHTML = state.rooms.map((r) => `
        <div class="room">
            <div class="type">${esc(r.type)}</div>
            <div class="number">Room ${esc(r.roomNumber)}</div>
            <div class="price">${money(r.pricePerNight)} <small>/ night</small></div>
            <button class="btn" data-book="${r.id}">Book</button>
        </div>`).join('');
}

function openBooking(roomId) {
    if (!state.user) { openAuth('login'); return; }
    const room = state.rooms.find((r) => r.id === roomId);
    state.bookingRoom = room;
    const today = new Date().toISOString().slice(0, 10);
    const tomorrow = new Date(Date.now() + 864e5).toISOString().slice(0, 10);
    const f = $('#bookForm');
    f.checkIn.min = today; f.checkIn.value = today;
    f.checkOut.min = tomorrow; f.checkOut.value = tomorrow;
    $('#bookTitle').textContent = `Book room ${room.roomNumber} (${room.type})`;
    $('#bookError').hidden = true;
    updateTotal();
    $('#bookDialog').showModal();
}

function updateTotal() {
    const f = $('#bookForm');
    const nights = (new Date(f.checkOut.value) - new Date(f.checkIn.value)) / 864e5;
    $('#bookTotal').textContent = nights > 0
        ? `${nights} night${nights > 1 ? 's' : ''} × ${money(state.bookingRoom.pricePerNight)} = ${money(nights * state.bookingRoom.pricePerNight)}`
        : 'Check-out must be after check-in';
}

async function submitBooking(e) {
    e.preventDefault();
    const f = e.target;
    const err = $('#bookError');
    err.hidden = true;
    try {
        await api('/api/bookings', {
            method: 'POST',
            body: { roomId: state.bookingRoom.id, checkIn: f.checkIn.value, checkOut: f.checkOut.value },
        });
        $('#bookDialog').close();
        toast(`Room ${state.bookingRoom.roomNumber} booked!`);
        showView('bookings');
    } catch (ex) {
        err.textContent = ex.message;
        err.hidden = false;
    }
}

// Bookings
function bookingTable(list, { showUser = false } = {}) {
    if (!list.length) return '<div class="empty">No bookings yet.</div>';
    return `<div class="table-wrap"><table>
        <thead><tr><th>#</th><th>Room</th>${showUser ? '<th>Guest</th>' : ''}
            <th>Check-in</th><th>Check-out</th><th>Status</th><th></th></tr></thead>
        <tbody>${list.map((b) => `
            <tr>
                <td>${b.id}</td>
                <td>${esc(b.roomNumber)}</td>
                ${showUser ? `<td>${esc(b.username)}</td>` : ''}
                <td>${b.checkIn}</td>
                <td>${b.checkOut}</td>
                <td><span class="badge ${b.status}">${b.status}</span></td>
                <td>${b.status === 'CONFIRMED'
                    ? `<button class="btn small danger" data-cancel="${b.id}">Cancel</button>` : ''}</td>
            </tr>`).join('')}
        </tbody></table></div>`;
}

async function loadMyBookings() {
    const box = $('#myBookings');
    try {
        const list = await api('/api/bookings/me');
        box.innerHTML = `<div class="card">${bookingTable(list)}</div>`;
    } catch (ex) {
        box.innerHTML = `<div class="empty">${esc(ex.message)}</div>`;
    }
}

async function cancelBooking(id) {
    if (!confirm(`Cancel booking #${id}?`)) return;
    try {
        await api(`/api/bookings/${id}/cancel`, { method: 'POST' });
        toast(`Booking #${id} cancelled`);
        refresh();
    } catch (ex) {
        toast(ex.message, true);
    }
}

// Admin
async function loadAdminRooms() {
    const box = $('#adminRooms');
    try {
        state.rooms = await api('/api/rooms', { auth: null });
    } catch (ex) {
        box.innerHTML = `<div class="empty">${esc(ex.message)}</div>`;
        return;
    }
    box.innerHTML = `<div class="table-wrap"><table>
        <thead><tr><th>Room</th><th>Type</th><th>Price / night</th><th></th></tr></thead>
        <tbody>${state.rooms.map((r) => `
            <tr data-room="${r.id}">
                <td><strong>${esc(r.roomNumber)}</strong></td>
                <td><select name="type">${['SINGLE', 'DOUBLE', 'SUITE'].concat(
                    ['SINGLE', 'DOUBLE', 'SUITE'].includes(r.type) ? [] : [r.type]).map((t) =>
                    `<option ${t === r.type ? 'selected' : ''}>${esc(t)}</option>`).join('')}</select></td>
                <td><input name="pricePerNight" type="number" min="1" step="0.01" value="${r.pricePerNight}"></td>
                <td><button class="btn small" data-save="${r.id}">Save</button></td>
            </tr>`).join('')}
        </tbody></table></div>`;
}

async function saveRoom(id) {
    const row = document.querySelector(`tr[data-room="${id}"]`);
    const room = state.rooms.find((r) => r.id === id);
    try {
        await api(`/api/rooms/${id}`, {
            method: 'PUT',
            body: {
                type: row.querySelector('[name=type]').value,
                pricePerNight: Number(row.querySelector('[name=pricePerNight]').value),
                version: room.version, // optimistic locking
            },
        });
        toast(`Room ${room.roomNumber} updated`);
    } catch (ex) {
        toast(ex.message, true);
    }
    loadAdminRooms();
}

async function addRoom(e) {
    e.preventDefault();
    const f = new FormData(e.target);
    try {
        const r = await api('/api/rooms', {
            method: 'POST',
            body: { roomNumber: f.get('roomNumber').trim(), type: f.get('type'), pricePerNight: Number(f.get('pricePerNight')) },
        });
        e.target.reset();
        toast(`Room ${r.roomNumber} added`);
        loadAdminRooms();
    } catch (ex) {
        toast(ex.message, true);
    }
}

async function loadAllBookings() {
    const box = $('#allBookings');
    try {
        box.innerHTML = bookingTable(await api('/api/admin/bookings'), { showUser: true });
    } catch (ex) {
        box.innerHTML = `<div class="empty">${esc(ex.message)}</div>`;
    }
}

// ---------- Toast ----------
let toastTimer;
function toast(msg, isError = false) {
    const t = $('#toast');
    t.textContent = msg;
    t.classList.toggle('error', isError);
    t.hidden = false;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => (t.hidden = true), 3000);
}

// ---------- Wiring ----------
document.addEventListener('click', (e) => {
    const t = e.target.closest('button');
    if (!t) return;
    if (t.dataset.view) showView(t.dataset.view);
    else if (t.dataset.book) openBooking(Number(t.dataset.book));
    else if (t.dataset.cancel) cancelBooking(Number(t.dataset.cancel));
    else if (t.dataset.save) saveRoom(Number(t.dataset.save));
    else if (t.dataset.mode) setAuthMode(t.dataset.mode);
});
$('#loginBtn').addEventListener('click', () => openAuth('login'));
$('#logoutBtn').addEventListener('click', logout);
$('#authCancel').addEventListener('click', () => $('#authDialog').close());
$('#authForm').addEventListener('submit', submitAuth);
$('#bookCancel').addEventListener('click', () => $('#bookDialog').close());
$('#bookForm').addEventListener('submit', submitBooking);
$('#bookForm').addEventListener('input', updateTotal);
$('#addRoomForm').addEventListener('submit', addRoom);

(async function init() {
    try { state.auth = sessionStorage.getItem('auth'); } catch { state.auth = null; }
    await loadUser();
    renderSession();
    showView('rooms');
})();

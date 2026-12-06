'use strict';

/* =====================================================================
 * Marriage Hall Booking - front end (Bootstrap 5 + vanilla JavaScript)
 * Talks to the Spring Boot REST API with fetch():
 *   /api/v1/hall-bookings   CRUD + reports
 *   /api/v1/halls           hall catalogue for the dropdown (name, capacity, rent)
 * All form checking is done here in JavaScript (the <form> has "novalidate").
 * ===================================================================== */

const BOOKINGS_API = '/api/v1/hall-bookings';
const HALLS_API = '/api/v1/halls';
const STATUSES = ['CONFIRMED', 'PENDING', 'CANCELLED'];
const MIN_CAPACITY_EXCLUSIVE = 50;

const state = {
    halls: [],             // catalogue loaded from the database
    advancePercent: 25,    // overwritten by /api/v1/halls/payment-config
    deleteId: null,
    view: { label: 'Showing all bookings', url: BOOKINGS_API }   // what the table currently shows
};

const $ = (id) => document.getElementById(id);
const rupees = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' });

/* ------------------------------------------------------------------ */
/* Small helpers                                                       */
/* ------------------------------------------------------------------ */

class ApiError extends Error {
    constructor(status, message, fieldErrors) {
        super(message);
        this.status = status;
        this.fieldErrors = fieldErrors || null;
    }
}

/** fetch() wrapper: handles 204 No Content, JSON error bodies and an unreachable server. */
async function apiFetch(url, options = {}) {
    let response;
    try {
        response = await fetch(url, {
            ...options,
            headers: { 'Accept': 'application/json', 'Content-Type': 'application/json', ...(options.headers || {}) }
        });
    } catch (networkError) {
        throw new ApiError(0, 'Cannot reach the server. Is the Spring Boot application running?');
    }

    if (response.status === 204) {          // DELETE returns no body - never call response.json() here
        return null;
    }

    let body = null;
    const text = await response.text();
    if (text) {
        try { body = JSON.parse(text); } catch (parseError) { body = null; }
    }

    if (!response.ok) {
        throw new ApiError(response.status,
            (body && body.message) || `Request failed (HTTP ${response.status})`,
            body && body.fieldErrors);
    }
    return body;
}

function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, (c) =>
        ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

function todayIso() {
    const d = new Date();
    const mm = String(d.getMonth() + 1).padStart(2, '0');
    const dd = String(d.getDate()).padStart(2, '0');
    return `${d.getFullYear()}-${mm}-${dd}`;
}

function isRealDate(iso) {
    if (!/^\d{4}-\d{2}-\d{2}$/.test(iso)) return false;
    const [y, m, d] = iso.split('-').map(Number);
    const dt = new Date(y, m - 1, d);
    return dt.getFullYear() === y && dt.getMonth() === m - 1 && dt.getDate() === d;
}

function formatDate(iso) {
    if (!isRealDate(iso)) return iso || '';
    const [y, m, d] = iso.split('-').map(Number);
    return new Date(y, m - 1, d).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

/* ------------------------------------------------------------------ */
/* Alerts and field errors (JavaScript validation messages)            */
/* ------------------------------------------------------------------ */

function showAlert(type, message) {
    const box = $('alertBox');
    const div = document.createElement('div');
    div.className = `alert alert-${type} alert-dismissible fade show`;
    div.setAttribute('role', 'alert');
    div.textContent = message;
    const close = document.createElement('button');
    close.type = 'button';
    close.className = 'btn-close';
    close.setAttribute('data-bs-dismiss', 'alert');
    close.setAttribute('aria-label', 'Close');
    div.appendChild(close);
    box.prepend(div);
    setTimeout(() => div.remove(), 6000);
}

function errorElement(name) {
    return document.querySelector(`[data-error-for="${name}"]`);
}

function setFieldError(name, message) {
    const input = $(name);
    const err = errorElement(name);
    if (input) input.classList.toggle('is-invalid', Boolean(message));
    if (err) {
        err.textContent = message || '';
        err.classList.toggle('show', Boolean(message));
    }
}

function clearErrors(names) {
    names.forEach((n) => setFieldError(n, ''));
}

const FORM_FIELDS = ['customerName', 'hallName', 'eventDate', 'hallCapacity', 'rentAmount', 'bookingStatus', 'paymentType'];

function showFormAlert(message) {
    const a = $('formAlert');
    a.textContent = message;
    a.classList.toggle('d-none', !message);
}

/* ------------------------------------------------------------------ */
/* Validation (client side)                                            */
/* ------------------------------------------------------------------ */

function selectedHall() {
    const name = $('hallName').value;
    return state.halls.find((h) => h.hallName === name) || null;
}

function selectedPaymentType() {
    const r = document.querySelector('input[name="paymentType"]:checked');
    return r ? r.value : '';
}

/** Returns an object { fieldId: message } - empty when the form is valid. */
function validateBookingForm() {
    const errors = {};

    const name = $('customerName').value.trim();
    if (!name) {
        errors.customerName = 'Customer name is required.';
    } else if (name.length < 2 || name.length > 100) {
        errors.customerName = 'Customer name must be 2 to 100 characters long.';
    } else if (!/^\p{L}[\p{L} .'-]*$/u.test(name)) {
        errors.customerName = 'Use letters, spaces, . \' and - only (no digits or symbols).';
    }

    const hall = selectedHall();
    if (!$('hallName').value) {
        errors.hallName = 'Please select a marriage hall from the list.';
    } else if (!hall) {
        errors.hallName = 'The selected hall is not available. Please choose again.';
    } else if (hall.capacity <= MIN_CAPACITY_EXCLUSIVE) {
        errors.hallName = `This hall is too small - capacity must be greater than ${MIN_CAPACITY_EXCLUSIVE}.`;
    } else if (!(Number(hall.rentAmount) > 0)) {
        errors.hallName = 'This hall has no valid rent configured.';
    }

    const date = $('eventDate').value;
    if (!date) {
        errors.eventDate = 'Event date is required.';
    } else if (!isRealDate(date)) {
        errors.eventDate = 'Enter a valid date.';
    } else if (date <= todayIso()) {
        errors.eventDate = 'Event date must be a future date.';
    }

    if (!STATUSES.includes($('bookingStatus').value)) {
        errors.bookingStatus = 'Please select a booking status.';
    }

    if (!selectedPaymentType()) {
        errors.paymentType = 'Please choose Full payment or Advance only.';
    }

    return errors;
}

function validateDateReport() {
    const start = $('repStart').value;
    const end = $('repEnd').value;
    if (!start || !end) return 'Select both a start date and an end date.';
    if (!isRealDate(start) || !isRealDate(end)) return 'Enter valid dates.';
    if (start > end) return 'Start date must not be after the end date.';
    return '';
}

function validateCapacityReport() {
    const raw = $('repMinCapacity').value.trim();
    if (!raw) return 'Enter a minimum capacity.';
    if (!/^\d+$/.test(raw)) return 'Capacity must be a whole number (digits only).';
    if (Number(raw) > 100000) return 'Capacity is too large.';
    return '';
}

function validateStatusReport() {
    return STATUSES.includes($('repStatus').value) ? '' : 'Please select a status.';
}

/* ------------------------------------------------------------------ */
/* Hall dropdown, automatic price and payment summary                  */
/* ------------------------------------------------------------------ */

function fillHallDropdown() {
    const select = $('hallName');
    select.length = 1;                                   // keep the "-- Select a hall --" option
    state.halls.forEach((h) => {
        const opt = document.createElement('option');
        opt.value = h.hallName;
        opt.textContent = `${h.hallName} (${h.capacity} guests)`;
        select.appendChild(opt);
    });
}

/** Called whenever the hall or the payment option changes. */
function updateHallDetails() {
    const hall = selectedHall();
    $('hallCapacity').value = hall ? hall.capacity : '';
    $('rentAmount').value = hall ? rupees.format(Number(hall.rentAmount)) : '';
    updatePaymentSummary();
}

function updatePaymentSummary() {
    const hall = selectedHall();
    const type = selectedPaymentType();
    if (!hall) {
        ['sumRent', 'sumPayNow', 'sumBalance'].forEach((id) => { $(id).textContent = '—'; });
        return;
    }
    const rent = Number(hall.rentAmount);
    let payNow = null;
    if (type === 'FULL') payNow = rent;
    if (type === 'ADVANCE') payNow = Math.round(rent * state.advancePercent) / 100;   // same rounding as the server

    $('sumRent').textContent = rupees.format(rent);
    $('sumPayNow').textContent = payNow === null ? '—' : rupees.format(payNow);
    $('sumBalance').textContent = payNow === null ? '—' : rupees.format(rent - payNow);
}

/* ------------------------------------------------------------------ */
/* Table rendering                                                     */
/* ------------------------------------------------------------------ */

function statusBadge(status) {
    const cls = { CONFIRMED: 'text-bg-success', PENDING: 'text-bg-warning', CANCELLED: 'text-bg-danger' }[status] || 'text-bg-secondary';
    return `<span class="badge ${cls}">${escapeHtml(status)}</span>`;
}

function paymentCell(b) {
    const full = b.paymentType === 'FULL';
    const badge = full
        ? '<span class="badge text-bg-success">Full payment</span>'
        : '<span class="badge text-bg-info">Advance</span>';
    return `${badge}
        <span class="small-muted">Paid ${escapeHtml(rupees.format(Number(b.amountPaid)))}${
            full ? '' : ` &middot; Due ${escapeHtml(rupees.format(Number(b.balanceAmount)))}`}</span>`;
}

function renderBookings(bookings) {
    const tbody = $('bookingRows');
    if (!bookings.length) {
        tbody.innerHTML = '<tr><td colspan="9" class="text-center text-muted py-4">No bookings found.</td></tr>';
        return;
    }
    tbody.innerHTML = bookings
        .sort((a, b) => a.eventDate.localeCompare(b.eventDate) || a.bookingId - b.bookingId)
        .map((b) => `
        <tr>
            <td>${b.bookingId}</td>
            <td>${escapeHtml(b.customerName)}</td>
            <td>${escapeHtml(b.hallName)}</td>
            <td>${escapeHtml(formatDate(b.eventDate))}</td>
            <td class="text-end">${b.hallCapacity}</td>
            <td class="text-end">${escapeHtml(rupees.format(Number(b.rentAmount)))}</td>
            <td>${paymentCell(b)}</td>
            <td>${statusBadge(b.bookingStatus)}</td>
            <td class="text-end text-nowrap">
                <button type="button" class="btn btn-sm btn-outline-primary" data-action="edit" data-id="${b.bookingId}">
                    <i class="bi bi-pencil-square"></i> Edit
                </button>
                <button type="button" class="btn btn-sm btn-outline-danger" data-action="cancel" data-id="${b.bookingId}"
                        data-label="${escapeHtml(`#${b.bookingId} - ${b.customerName}, ${b.hallName} on ${formatDate(b.eventDate)}`)}">
                    <i class="bi bi-x-circle"></i> Cancel
                </button>
            </td>
        </tr>`).join('');
}

async function loadBookings(view) {
    if (view) state.view = view;
    $('viewLabel').textContent = state.view.label;
    try {
        renderBookings(await apiFetch(state.view.url));
    } catch (e) {
        $('bookingRows').innerHTML =
            '<tr><td colspan="9" class="text-center text-danger py-4">Could not load bookings.</td></tr>';
        showAlert('danger', e.message);
    }
}

/* ------------------------------------------------------------------ */
/* Reports (query strings built with URLSearchParams)                  */
/* ------------------------------------------------------------------ */

function runReport(path, params, label) {
    const query = new URLSearchParams(params).toString();
    return loadBookings({ label, url: `${BOOKINGS_API}/reports/${path}?${query}` });
}

function setupReports() {
    $('btnRepDates').addEventListener('click', () => {
        const msg = validateDateReport();
        setFieldError('repDates', msg);
        if (msg) return;
        const start = $('repStart').value, end = $('repEnd').value;
        runReport('dates', { start, end }, `Events from ${formatDate(start)} to ${formatDate(end)}`);
    });

    $('btnRepCapacity').addEventListener('click', () => {
        const msg = validateCapacityReport();
        setFieldError('repMinCapacity', msg);
        if (msg) return;
        const minCapacity = $('repMinCapacity').value.trim();
        runReport('capacity', { minCapacity }, `Halls with capacity of ${minCapacity} or more`);
    });

    $('btnRepStatus').addEventListener('click', () => {
        const msg = validateStatusReport();
        setFieldError('repStatus', msg);
        if (msg) return;
        const status = $('repStatus').value;
        runReport('status', { status }, `Bookings with status ${status}`);
    });

    $('btnRepClear').addEventListener('click', () => {
        ['repStart', 'repEnd', 'repMinCapacity', 'repStatus'].forEach((id) => { $(id).value = ''; });
        clearErrors(['repDates', 'repMinCapacity', 'repStatus']);
        loadBookings({ label: 'Showing all bookings', url: BOOKINGS_API });
    });

    // typing again removes the old message
    ['repStart', 'repEnd'].forEach((id) => $(id).addEventListener('input', () => setFieldError('repDates', '')));
    $('repMinCapacity').addEventListener('input', () => setFieldError('repMinCapacity', ''));
    $('repStatus').addEventListener('change', () => setFieldError('repStatus', ''));
}

/* ------------------------------------------------------------------ */
/* Add / edit form                                                     */
/* ------------------------------------------------------------------ */

let bookingModal;
let deleteModal;

function resetForm() {
    $('bookingForm').reset();
    $('bookingId').value = '';
    clearErrors(FORM_FIELDS);
    $('paymentType').classList.remove('is-invalid');
    showFormAlert('');
    updateHallDetails();
}

function openNewBooking() {
    resetForm();
    $('bookingModalTitle').textContent = 'New Booking';
    $('bookingStatus').value = 'CONFIRMED';
    bookingModal.show();
}

async function openEditBooking(id) {
    try {
        const b = await apiFetch(`${BOOKINGS_API}/${id}`);
        resetForm();
        $('bookingModalTitle').textContent = `Edit Booking #${b.bookingId}`;
        $('bookingId').value = b.bookingId;
        $('customerName').value = b.customerName;
        $('hallName').value = b.hallName;
        $('eventDate').value = b.eventDate;
        $('bookingStatus').value = b.bookingStatus;
        const radio = document.querySelector(`input[name="paymentType"][value="${b.paymentType}"]`);
        if (radio) radio.checked = true;
        updateHallDetails();
        bookingModal.show();
    } catch (e) {
        showAlert('danger', e.message);
    }
}

function showFieldErrors(errors) {
    clearErrors(FORM_FIELDS);
    Object.entries(errors).forEach(([field, msg]) => setFieldError(field, msg));
    $('paymentType').classList.toggle('is-invalid', Boolean(errors.paymentType));
    const count = Object.keys(errors).length;
    showFormAlert(count ? `Please correct the ${count} highlighted field${count > 1 ? 's' : ''} and try again.` : '');
    const first = FORM_FIELDS.find((f) => errors[f]);
    if (first) {
        const target = first === 'paymentType' ? $('payFull') : $(first);
        target.focus();
    }
}

async function submitBooking(event) {
    event.preventDefault();

    const errors = validateBookingForm();
    if (Object.keys(errors).length) {
        showFieldErrors(errors);
        return;
    }
    showFieldErrors({});

    const id = $('bookingId').value;
    // rentAmount / capacity are NOT sent: the server looks them up from the selected hall.
    const payload = {
        customerName: $('customerName').value.trim(),
        hallName: $('hallName').value,
        eventDate: $('eventDate').value,
        bookingStatus: $('bookingStatus').value,
        paymentType: selectedPaymentType()
    };

    const saveBtn = $('btnSave');
    saveBtn.disabled = true;
    try {
        await apiFetch(id ? `${BOOKINGS_API}/${id}` : BOOKINGS_API, {
            method: id ? 'PUT' : 'POST',
            body: JSON.stringify(payload)
        });
        bookingModal.hide();
        showAlert('success', id ? 'Booking updated successfully.' : 'Booking created successfully.');
        await loadBookings();
    } catch (e) {
        if (e.fieldErrors) {
            showFieldErrors(e.fieldErrors);
        } else {
            // 409 = hall already booked that day, 400 = business rule - show it next to the date and in the banner
            if (e.status === 409) setFieldError('eventDate', e.message);
            showFormAlert(e.message);
        }
    } finally {
        saveBtn.disabled = false;
    }
}

function setupForm() {
    $('bookingForm').addEventListener('submit', submitBooking);
    $('btnNewBooking').addEventListener('click', openNewBooking);

    $('hallName').addEventListener('change', () => { setFieldError('hallName', ''); updateHallDetails(); });
    document.querySelectorAll('input[name="paymentType"]').forEach((r) =>
        r.addEventListener('change', () => {
            setFieldError('paymentType', '');
            $('paymentType').classList.remove('is-invalid');
            updatePaymentSummary();
        }));
    $('customerName').addEventListener('input', () => setFieldError('customerName', ''));
    $('eventDate').addEventListener('input', () => setFieldError('eventDate', ''));
    $('bookingStatus').addEventListener('change', () => setFieldError('bookingStatus', ''));
}

/* ------------------------------------------------------------------ */
/* Table actions: edit / cancel                                        */
/* ------------------------------------------------------------------ */

function setupTableActions() {
    $('bookingRows').addEventListener('click', (event) => {
        const btn = event.target.closest('button[data-action]');
        if (!btn) return;
        const id = btn.dataset.id;
        if (btn.dataset.action === 'edit') {
            openEditBooking(id);
        } else {
            state.deleteId = id;
            $('deleteModalBody').textContent = `Booking ${btn.dataset.label} will be removed. This cannot be undone.`;
            deleteModal.show();
        }
    });

    $('btnConfirmDelete').addEventListener('click', async () => {
        const id = state.deleteId;
        if (!id) return;
        const btn = $('btnConfirmDelete');
        btn.disabled = true;
        try {
            await apiFetch(`${BOOKINGS_API}/${id}`, { method: 'DELETE' });     // 204 - no body
            deleteModal.hide();
            showAlert('success', `Booking #${id} cancelled.`);
            await loadBookings();
        } catch (e) {
            deleteModal.hide();
            showAlert('danger', e.message);
        } finally {
            btn.disabled = false;
            state.deleteId = null;
        }
    });
}

/* ------------------------------------------------------------------ */
/* Start-up                                                            */
/* ------------------------------------------------------------------ */

async function init() {
    bookingModal = new bootstrap.Modal($('bookingModal'));
    deleteModal = new bootstrap.Modal($('deleteModal'));
    setupForm();
    setupReports();
    setupTableActions();
    $('bookingModal').addEventListener('hidden.bs.modal', resetForm);

    try {
        const [halls, config] = await Promise.all([
            apiFetch(HALLS_API),
            apiFetch(`${HALLS_API}/payment-config`)
        ]);
        state.halls = halls;
        state.advancePercent = Number(config.advancePercent);
        $('advancePercentLabel').textContent = state.advancePercent;
        fillHallDropdown();
    } catch (e) {
        showAlert('danger', e.message);
    }
    await loadBookings();
}

document.addEventListener('DOMContentLoaded', init);

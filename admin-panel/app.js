// Wait for Firebase to initialize
let db, auth, currentUser = null;

function initFirebase() {
    return new Promise((resolve) => {
        const checkFirebase = setInterval(() => {
            if (window.db && window.auth) {
                db = window.db;
                auth = window.auth;
                clearInterval(checkFirebase);
                resolve();
            }
        }, 100);
    });
}

// Initialize app
async function init() {
    await initFirebase();
    
    // Check auth state
    window.onAuthStateChanged(auth, (user) => {
        if (user) {
            currentUser = user;
            showAdminPanel();
            loadData();
        } else {
            showLoginScreen();
        }
    });

    setupEventListeners();
}

// Show/Hide screens
function showLoginScreen() {
    document.getElementById('loginScreen').style.display = 'flex';
    document.getElementById('adminPanel').style.display = 'none';
}

function showAdminPanel() {
    document.getElementById('loginScreen').style.display = 'none';
    document.getElementById('adminPanel').style.display = 'block';
}

// Setup event listeners
function setupEventListeners() {
    // Login
    document.getElementById('loginForm').addEventListener('submit', handleLogin);
    document.getElementById('logoutBtn').addEventListener('click', handleLogout);

    // Tabs
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const tab = e.target.dataset.tab;
            switchTab(tab);
        });
    });

}

// Authentication
async function handleLogin(e) {
    e.preventDefault();
    const email = document.getElementById('loginEmail').value;
    const password = document.getElementById('loginPassword').value;
    const errorDiv = document.getElementById('loginError');

    errorDiv.textContent = '';

    try {
        await window.signInWithEmailAndPassword(auth, email, password);
        // Auth state change will handle showing admin panel
    } catch (error) {
        errorDiv.textContent = error.message || 'Login failed. Please check your credentials.';
    }
}

async function handleLogout() {
    try {
        await window.signOut(auth);
        showLoginScreen();
    } catch (error) {
        alert('Error logging out: ' + error.message);
    }
}

// Tab switching
function switchTab(tab) {
    document.querySelectorAll('.tab-btn').forEach(btn => btn.classList.remove('active'));
    document.querySelectorAll('.tab-content').forEach(content => content.classList.remove('active'));

    document.querySelector(`[data-tab="${tab}"]`).classList.add('active');
    document.getElementById(`${tab}Tab`).classList.add('active');

    if (tab === 'bookings') {
        loadBookings();
    } else if (tab === 'events') {
        loadEvents();
    } else if (tab === 'offers') {
        loadOffers();
    }
}

// Bookings functions
async function loadBookings() {
    const listDiv = document.getElementById('bookingsList');
    listDiv.innerHTML = '<div class="loading">Loading bookings...</div>';

    try {
        const snapshot = await window.getDocs(window.collection(db, 'bookings'));
        const bookings = [];

        snapshot.forEach((doc) => {
            const data = doc.data();
            // Filter out event bookings (those with hallId or event-specific fields)
            if (!data.hallId && !data.hallName && !data.eventType) {
                bookings.push({ id: doc.id, ...data });
            }
        });

        // Sort by date (newest first)
        bookings.sort((a, b) => {
            const dateA = a.createdAt || a.bookingDate || 0;
            const dateB = b.createdAt || b.bookingDate || 0;
            return dateB - dateA;
        });

        window.bookingsList = bookings;
        displayBookings(bookings);
    } catch (error) {
        listDiv.innerHTML = `<div class="error-message">Error loading bookings: ${error.message}</div>`;
    }
}

function displayBookings(bookings) {
    const listDiv = document.getElementById('bookingsList');
    const statusFilter = document.getElementById('bookingStatusFilter')?.value || 'all';
    
    // Filter by status
    let filteredBookings = bookings;
    if (statusFilter !== 'all') {
        filteredBookings = bookings.filter(b => b.status === statusFilter);
    }

    if (filteredBookings.length === 0) {
        listDiv.innerHTML = `
            <div class="empty-state">
                <h3>No bookings found</h3>
                <p>No table bookings available.</p>
            </div>
        `;
        return;
    }

    listDiv.innerHTML = filteredBookings.map((booking, index) => {
        // Format date properly
        let date = 'N/A';
        if (booking.date) {
            if (typeof booking.date === 'string') {
                // If it's already a formatted string, use it
                date = booking.date;
            } else if (booking.date.toDate) {
                // If it's a Firestore Timestamp
                date = booking.date.toDate().toLocaleDateString();
            } else {
                // If it's a number (timestamp)
                date = new Date(booking.date).toLocaleDateString();
            }
        }
        const time = booking.time || 'N/A';
        const status = booking.status || 'pending';
        const statusColor = getStatusColor(status);

        return `
            <div class="data-card">
                <div class="data-card-header">
                    <div>
                        <div class="data-card-title">${escapeHtml(booking.restaurantName || 'Unknown Restaurant')}</div>
                        <div class="data-card-subtitle">
                            📅 ${date} • 🕐 ${time} • 👥 ${booking.numberOfGuests || 'N/A'} guests
                        </div>
                    </div>
                    <div class="data-card-actions">
                        <select class="status-select" onchange="updateBookingStatus('${booking.id}', this.value)" style="margin-right: 10px;">
                            <option value="pending" ${status === 'pending' ? 'selected' : ''}>Pending</option>
                            <option value="confirmed" ${status === 'confirmed' ? 'selected' : ''}>Confirmed</option>
                            <option value="completed" ${status === 'completed' ? 'selected' : ''}>Completed</option>
                            <option value="cancelled" ${status === 'cancelled' ? 'selected' : ''}>Cancelled</option>
                        </select>
                        <button class="btn btn-danger" onclick="deleteBooking('${booking.id}')">Delete</button>
                    </div>
                </div>
                <div class="data-card-body">
                    ${booking.specialRequests ? `<p><strong>Special Requests:</strong> ${escapeHtml(booking.specialRequests)}</p>` : ''}
                    <p><strong>Table Type:</strong> ${escapeHtml(booking.tableId || booking.tableType || 'Standard')}</p>
                    ${booking.phoneNumber ? `<p><strong>Phone Number:</strong> ${escapeHtml(booking.phoneNumber)}</p>` : ''}
                    <p><strong>Booking ID:</strong> ${booking.id}</p>
                    ${booking.userId ? `<p><strong>User ID:</strong> ${booking.userId.substring(0, 8)}...</p>` : ''}
                </div>
                <div class="data-card-footer">
                    <span class="badge" style="background-color: ${statusColor}">${status.toUpperCase()}</span>
                    <span>📝 Created: ${booking.createdAt ? new Date(booking.createdAt).toLocaleString() : 'N/A'}</span>
                </div>
            </div>
        `;
    }).join('');
}

function filterBookings() {
    if (window.bookingsList) {
        displayBookings(window.bookingsList);
    }
}

async function updateBookingStatus(bookingId, newStatus) {
    try {
        const docRef = window.doc(window.collection(db, 'bookings'), bookingId);
        await window.updateDoc(docRef, {
            status: newStatus,
            updatedAt: Date.now()
        });
        showMessage('Booking status updated successfully!', 'success');
        loadBookings();
    } catch (error) {
        showMessage('Error updating booking status: ' + error.message, 'error');
    }
}

async function deleteBooking(id) {
    if (!confirm('Are you sure you want to delete this booking?')) return;

    try {
        await window.deleteDoc(window.doc(window.collection(db, 'bookings'), id));
        showMessage('Booking deleted successfully!', 'success');
        loadBookings();
    } catch (error) {
        showMessage('Error deleting booking: ' + error.message, 'error');
    }
}

// Events functions
async function loadEvents() {
    const listDiv = document.getElementById('eventsList');
    listDiv.innerHTML = '<div class="loading">Loading events...</div>';

    try {
        const snapshot = await window.getDocs(window.collection(db, 'bookings'));
        const events = [];

        snapshot.forEach((doc) => {
            const data = doc.data();
            // Filter event bookings (those with hallId, hallName, or eventType)
            if (data.hallId || data.hallName || data.eventType) {
                events.push({ id: doc.id, ...data });
            }
        });

        // Sort by date (newest first)
        events.sort((a, b) => {
            const dateA = a.createdAt || a.bookingDate || 0;
            const dateB = b.createdAt || b.bookingDate || 0;
            return dateB - dateA;
        });

        window.eventsList = events;
        displayEvents(events);
    } catch (error) {
        listDiv.innerHTML = `<div class="error-message">Error loading events: ${error.message}</div>`;
    }
}

function displayEvents(events) {
    const listDiv = document.getElementById('eventsList');
    const statusFilter = document.getElementById('eventStatusFilter')?.value || 'all';
    
    // Filter by status
    let filteredEvents = events;
    if (statusFilter !== 'all') {
        filteredEvents = events.filter(e => e.status === statusFilter);
    }

    if (filteredEvents.length === 0) {
        listDiv.innerHTML = `
            <div class="empty-state">
                <h3>No events found</h3>
                <p>No event bookings available.</p>
            </div>
        `;
        return;
    }

    listDiv.innerHTML = filteredEvents.map((event, index) => {
        const date = event.date ? new Date(event.date).toLocaleDateString() : 'N/A';
        const startTime = event.startTime || event.time || 'N/A';
        const endTime = event.endTime || 'N/A';
        const status = event.status || 'pending';
        const statusColor = getStatusColor(status);

        return `
            <div class="data-card">
                <div class="data-card-header">
                    <div>
                        <div class="data-card-title">${escapeHtml(event.hallName || event.eventType || 'Event Booking')}</div>
                        <div class="data-card-subtitle">
                            📅 ${date} • 🕐 ${startTime}${endTime !== 'N/A' ? ' - ' + endTime : ''} • 👥 ${event.numberOfGuests || event.guestCount || 'N/A'} guests
                        </div>
                    </div>
                    <div class="data-card-actions">
                        <select class="status-select" onchange="updateEventStatus('${event.id}', this.value)" style="margin-right: 10px;">
                            <option value="pending" ${status === 'pending' ? 'selected' : ''}>Pending</option>
                            <option value="confirmed" ${status === 'confirmed' ? 'selected' : ''}>Confirmed</option>
                            <option value="completed" ${status === 'completed' ? 'selected' : ''}>Completed</option>
                            <option value="cancelled" ${status === 'cancelled' ? 'selected' : ''}>Cancelled</option>
                        </select>
                        <button class="btn btn-danger" onclick="deleteEvent('${event.id}')">Delete</button>
                    </div>
                </div>
                <div class="data-card-body">
                    <p><strong>Event Type:</strong> ${escapeHtml(event.eventType || 'N/A')}</p>
                    ${event.hallName ? `<p><strong>Hall Name:</strong> ${escapeHtml(event.hallName)}</p>` : ''}
                    ${event.packageType ? `<p><strong>Package:</strong> ${escapeHtml(event.packageType)}</p>` : ''}
                    ${event.specialRequirements ? `<p><strong>Requirements:</strong> ${escapeHtml(event.specialRequirements)}</p>` : ''}
                    ${event.phoneNumber ? `<p><strong>Phone Number:</strong> ${escapeHtml(event.phoneNumber)}</p>` : ''}
                    <p><strong>Booking ID:</strong> ${event.id}</p>
                    ${event.userId ? `<p><strong>User ID:</strong> ${event.userId.substring(0, 8)}...</p>` : ''}
                </div>
                <div class="data-card-footer">
                    <span class="badge" style="background-color: ${statusColor}">${status.toUpperCase()}</span>
                    <span>📝 Created: ${event.createdAt ? new Date(event.createdAt).toLocaleString() : 'N/A'}</span>
                </div>
            </div>
        `;
    }).join('');
}

function filterEvents() {
    if (window.eventsList) {
        displayEvents(window.eventsList);
    }
}

async function updateEventStatus(eventId, newStatus) {
    try {
        const docRef = window.doc(window.collection(db, 'bookings'), eventId);
        await window.updateDoc(docRef, {
            status: newStatus,
            updatedAt: Date.now()
        });
        showMessage('Event status updated successfully!', 'success');
        loadEvents();
    } catch (error) {
        showMessage('Error updating event status: ' + error.message, 'error');
    }
}

async function deleteEvent(id) {
    if (!confirm('Are you sure you want to delete this event booking?')) return;

    try {
        await window.deleteDoc(window.doc(window.collection(db, 'bookings'), id));
        showMessage('Event deleted successfully!', 'success');
        loadEvents();
    } catch (error) {
        showMessage('Error deleting event: ' + error.message, 'error');
    }
}

function getStatusColor(status) {
    switch(status) {
        case 'pending': return '#ffc107';
        case 'confirmed': return '#28a745';
        case 'completed': return '#17a2b8';
        case 'cancelled': return '#dc3545';
        default: return '#6c757d';
    }
}

// Utility functions
function loadData() {
    // Load bookings by default when admin panel opens
    loadBookings();
}

function showMessage(message, type = 'success') {
    // Create a temporary message element
    const messageDiv = document.createElement('div');
    messageDiv.className = type === 'success' ? 'success-message' : 'error-message';
    messageDiv.textContent = message;
    messageDiv.style.position = 'fixed';
    messageDiv.style.top = '20px';
    messageDiv.style.right = '20px';
    messageDiv.style.padding = '16px 24px';
    messageDiv.style.borderRadius = '8px';
    messageDiv.style.boxShadow = '0 4px 12px rgba(0,0,0,0.15)';
    messageDiv.style.zIndex = '10000';
    messageDiv.style.maxWidth = '400px';
    messageDiv.style.background = type === 'success' ? '#d4edda' : '#f8d7da';
    messageDiv.style.color = type === 'success' ? '#155724' : '#721c24';
    messageDiv.style.border = `2px solid ${type === 'success' ? '#c3e6cb' : '#f5c6cb'}`;

    document.body.appendChild(messageDiv);

    setTimeout(() => {
        messageDiv.style.opacity = '0';
        messageDiv.style.transition = 'opacity 0.3s';
        setTimeout(() => messageDiv.remove(), 300);
    }, 3000);
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// Offers functions
async function loadOffers() {
    const listDiv = document.getElementById('offersList');
    listDiv.innerHTML = '<div class="loading">Loading offers...</div>';

    try {
        const snapshot = await window.getDocs(window.collection(db, 'offers'));
        const offers = [];

        snapshot.forEach((doc) => {
            offers.push({ id: doc.id, ...doc.data() });
        });

        // Sort by createdAt (newest first)
        offers.sort((a, b) => {
            const dateA = a.createdAt || 0;
            const dateB = b.createdAt || 0;
            return dateB - dateA;
        });

        window.offersList = offers;
        displayOffers(offers);
    } catch (error) {
        listDiv.innerHTML = `<div class="error-message">Error loading offers: ${error.message}</div>`;
    }
}

function displayOffers(offers) {
    const listDiv = document.getElementById('offersList');

    if (offers.length === 0) {
        listDiv.innerHTML = `
            <div class="empty-state">
                <h3>No offers found</h3>
                <p>Click "Add New Offer" to create your first offer.</p>
            </div>
        `;
        return;
    }

    listDiv.innerHTML = offers.map((offer) => {
        return `
            <div class="data-card">
                <div class="data-card-header">
                    <div>
                        <div class="data-card-title">
                            <span style="font-size: 24px; margin-right: 10px;">${escapeHtml(offer.icon || '%')}</span>
                            ${escapeHtml(offer.title || 'Untitled Offer')}
                        </div>
                        <div class="data-card-subtitle">
                            ${escapeHtml(offer.description || 'No description')}
                        </div>
                    </div>
                    <div class="data-card-actions">
                        <button class="btn btn-primary" onclick="editOffer('${offer.id}')">Edit</button>
                        <button class="btn btn-danger" onclick="deleteOffer('${offer.id}')">Delete</button>
                    </div>
                </div>
                <div class="data-card-footer">
                    <span>📝 Created: ${offer.createdAt ? new Date(offer.createdAt).toLocaleString() : 'N/A'}</span>
                    ${offer.updatedAt ? `<span style="margin-left: 15px;">✏️ Updated: ${new Date(offer.updatedAt).toLocaleString()}</span>` : ''}
                </div>
            </div>
        `;
    }).join('');
}

function openOfferModal(offerId = null) {
    const modal = document.getElementById('offerModal');
    const form = document.getElementById('offerForm');
    const titleField = document.getElementById('offerModalTitle');
    const offerIdField = document.getElementById('offerId');

    if (offerId) {
        // Edit mode
        const offer = window.offersList?.find(o => o.id === offerId);
        if (offer) {
            titleField.textContent = 'Edit Offer';
            document.getElementById('offerTitle').value = offer.title || '';
            document.getElementById('offerDescription').value = offer.description || '';
            document.getElementById('offerIcon').value = offer.icon || '';
            offerIdField.value = offerId;
        }
    } else {
        // Add mode
        titleField.textContent = 'Add New Offer';
        form.reset();
        offerIdField.value = '';
    }

    modal.style.display = 'flex';
}

function closeOfferModal() {
    document.getElementById('offerModal').style.display = 'none';
    document.getElementById('offerForm').reset();
    document.getElementById('offerId').value = '';
}

async function handleOfferSubmit(e) {
    e.preventDefault();

    const offerId = document.getElementById('offerId').value;
    const title = document.getElementById('offerTitle').value.trim();
    const description = document.getElementById('offerDescription').value.trim();
    const icon = document.getElementById('offerIcon').value.trim();

    if (!title || !description || !icon) {
        showMessage('Please fill in all fields', 'error');
        return;
    }

    try {
        const offerData = {
            title: title,
            description: description,
            icon: icon,
            updatedAt: Date.now()
        };

        if (offerId) {
            // Update existing offer
            const docRef = window.doc(window.collection(db, 'offers'), offerId);
            await window.updateDoc(docRef, offerData);
            showMessage('Offer updated successfully!', 'success');
        } else {
            // Create new offer
            offerData.createdAt = Date.now();
            await window.addDoc(window.collection(db, 'offers'), offerData);
            showMessage('Offer created successfully!', 'success');
        }

        closeOfferModal();
        loadOffers();
    } catch (error) {
        showMessage('Error saving offer: ' + error.message, 'error');
    }
}

async function editOffer(offerId) {
    openOfferModal(offerId);
}

async function deleteOffer(offerId) {
    if (!confirm('Are you sure you want to delete this offer?')) return;

    try {
        await window.deleteDoc(window.doc(window.collection(db, 'offers'), offerId));
        showMessage('Offer deleted successfully!', 'success');
        loadOffers();
    } catch (error) {
        showMessage('Error deleting offer: ' + error.message, 'error');
    }
}

// Setup offer form listener
document.addEventListener('DOMContentLoaded', () => {
    const offerForm = document.getElementById('offerForm');
    if (offerForm) {
        offerForm.addEventListener('submit', handleOfferSubmit);
    }
});

// Make functions globally available for onclick handlers
window.updateBookingStatus = updateBookingStatus;
window.deleteBooking = deleteBooking;
window.filterBookings = filterBookings;
window.updateEventStatus = updateEventStatus;
window.deleteEvent = deleteEvent;
window.filterEvents = filterEvents;
window.openOfferModal = openOfferModal;
window.closeOfferModal = closeOfferModal;
window.editOffer = editOffer;
window.deleteOffer = deleteOffer;

// Initialize when DOM is ready
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
} else {
    init();
}


// Admin Dashboard JavaScript Functions

// Global variables
let currentUser = null;

// Initialize admin dashboard
document.addEventListener('DOMContentLoaded', function() {
    checkAdminAuth();
    loadDashboardData();
    setupEventListeners();
});

// Setup event listeners
function setupEventListeners() {
    // Navigation
    document.querySelectorAll('.nav-link').forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            navigateToSection(this.getAttribute('data-section'));
        });
    });
}

// Navigation function
function navigateToSection(section) {
    // Remove active class from all links and sections
    document.querySelectorAll('.nav-link').forEach(l => l.classList.remove('active'));
    document.querySelectorAll('.content-section').forEach(s => s.classList.remove('active'));
    
    // Add active class to clicked link
    document.querySelector(`[data-section="${section}"]`).classList.add('active');
    
    // Show corresponding section
    document.getElementById(section).classList.add('active');
    
    // Load section data
    loadSectionData(section);
}

// Check admin authentication
async function checkAdminAuth() {
    const token = localStorage.getItem('accessToken');
    if (!token) {
        window.location.href = '/';
        return;
    }

    try {
        const response = await fetch('/api/user/profile', {
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (response.ok) {
            const user = await response.json();
            if (user.role !== 'ADMIN') {
                alert('Bạn không có quyền truy cập trang admin!');
                window.location.href = '/';
                return;
            }
            currentUser = user;
            document.getElementById('admin-name').textContent = user.name;
        } else {
            window.location.href = '/';
        }
    } catch (error) {
        console.error('Lỗi xác thực:', error);
        window.location.href = '/';
    }
}

// Load dashboard data
async function loadDashboardData() {
    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch('/api/admin/dashboard', {
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (response.ok) {
            const data = await response.json();
            document.getElementById('total-users').textContent = data.totalUsers || 0;
            document.getElementById('total-trips').textContent = data.totalTrips || 0;
            document.getElementById('total-bookings').textContent = data.totalBookings || 0;
            document.getElementById('total-revenue').textContent = formatCurrency(data.totalRevenue || 0);
        }
    } catch (error) {
        console.error('Lỗi tải dashboard:', error);
    }
}

// Load section data
function loadSectionData(section) {
    switch(section) {
        case 'users':
            loadUsers();
            break;
        case 'trips':
            loadTrips();
            break;
        case 'bookings':
            loadBookings();
            break;
        case 'vehicles':
            loadVehicles();
            break;
        case 'drivers':
            loadDrivers();
            break;
    }
}

// ==================== USER MANAGEMENT ====================

async function loadUsers() {
    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch('/api/admin/users', {
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (response.ok) {
            const users = await response.json();
            displayUsers(users);
        }
    } catch (error) {
        console.error('Lỗi tải users:', error);
    }
}

function displayUsers(users) {
    const tbody = document.querySelector('#users-table tbody');
    tbody.innerHTML = '';

    users.forEach(user => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${user.id}</td>
            <td>${user.name}</td>
            <td>${user.phone}</td>
            <td>${user.role}</td>
            <td>${user.status}</td>
            <td>
                <button class="action-btn edit-btn" onclick="editUser(${user.id})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="action-btn delete-btn" onclick="deleteUser(${user.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

async function editUser(id) {
    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch(`/api/admin/users/${id}`, {
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (response.ok) {
            const user = await response.json();
            showEditUserModal(user);
        }
    } catch (error) {
        console.error('Lỗi tải thông tin user:', error);
    }
}

function showEditUserModal(user) {
    const modal = document.createElement('div');
    modal.className = 'modal';
    modal.innerHTML = `
        <div class="modal-content">
            <div class="modal-header">
                <h3>Chỉnh sửa người dùng</h3>
                <span class="close" onclick="closeModal(this)">&times;</span>
            </div>
            <div class="modal-body">
                <form id="edit-user-form">
                    <div class="form-group">
                        <label>Tên:</label>
                        <input type="text" id="edit-user-name" value="${user.name}" required>
                    </div>
                    <div class="form-group">
                        <label>Số điện thoại:</label>
                        <input type="text" id="edit-user-phone" value="${user.phone}" required>
                    </div>
                    <div class="form-group">
                        <label>Vai trò:</label>
                        <select id="edit-user-role">
                            <option value="PASSENGER" ${user.role === 'PASSENGER' ? 'selected' : ''}>PASSENGER</option>
                            <option value="ADMIN" ${user.role === 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                        </select>
                    </div>
                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary">Lưu</button>
                        <button type="button" class="btn btn-secondary" onclick="closeModal(this)">Hủy</button>
                    </div>
                </form>
            </div>
        </div>
    `;

    document.body.appendChild(modal);

    // Handle form submission
    document.getElementById('edit-user-form').addEventListener('submit', async function(e) {
        e.preventDefault();
        await updateUser(user.id);
    });
}

async function updateUser(id) {
    try {
        const token = localStorage.getItem('accessToken');
        const updateData = {
            name: document.getElementById('edit-user-name').value,
            phone: document.getElementById('edit-user-phone').value,
            role: document.getElementById('edit-user-role').value
        };

        const response = await fetch(`/api/admin/users/${id}`, {
            method: 'PUT',
            headers: {
                'Authorization': 'Bearer ' + token,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(updateData)
        });

        if (response.ok) {
            alert('Cập nhật thành công!');
            closeModal(document.querySelector('.modal'));
            loadUsers();
        } else {
            alert('Lỗi cập nhật!');
        }
    } catch (error) {
        console.error('Lỗi cập nhật user:', error);
        alert('Lỗi cập nhật!');
    }
}

async function deleteUser(id) {
    if (!confirm('Bạn có chắc muốn xóa người dùng này?')) {
        return;
    }

    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch(`/api/admin/users/${id}`, {
            method: 'DELETE',
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (response.ok) {
            alert('Xóa thành công!');
            loadUsers();
        } else {
            alert('Lỗi xóa!');
        }
    } catch (error) {
        console.error('Lỗi xóa user:', error);
        alert('Lỗi xóa!');
    }
}

// ==================== TRIP MANAGEMENT ====================

async function loadTrips() {
    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch('/api/admin/trips', {
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (response.ok) {
            const trips = await response.json();
            displayTrips(trips);
        }
    } catch (error) {
        console.error('Lỗi tải trips:', error);
    }
}

function displayTrips(trips) {
    const tbody = document.querySelector('#trips-table tbody');
    tbody.innerHTML = '';

    trips.forEach(trip => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${trip.id}</td>
            <td>${trip.departure}</td>
            <td>${trip.destination}</td>
            <td>${formatDateTime(trip.departureTime)}</td>
            <td>${formatCurrency(trip.price)}</td>
            <td>${trip.status}</td>
            <td>
                <button class="action-btn edit-btn" onclick="editTrip(${trip.id})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="action-btn delete-btn" onclick="deleteTrip(${trip.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

function showAddTripForm() {
    const modal = document.createElement('div');
    modal.className = 'modal';
    modal.innerHTML = `
        <div class="modal-content">
            <div class="modal-header">
                <h3>Thêm chuyến xe mới</h3>
                <span class="close" onclick="closeModal(this)">&times;</span>
            </div>
            <div class="modal-body">
                <form id="add-trip-form">
                    <div class="form-group">
                        <label>Điểm đi:</label>
                        <input type="text" id="trip-departure" required>
                    </div>
                    <div class="form-group">
                        <label>Điểm đến:</label>
                        <input type="text" id="trip-destination" required>
                    </div>
                    <div class="form-group">
                        <label>Thời gian khởi hành:</label>
                        <input type="datetime-local" id="trip-departure-time" required>
                    </div>
                    <div class="form-group">
                        <label>Giá vé:</label>
                        <input type="number" id="trip-price" required>
                    </div>
                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary">Thêm</button>
                        <button type="button" class="btn btn-secondary" onclick="closeModal(this)">Hủy</button>
                    </div>
                </form>
            </div>
        </div>
    `;

    document.body.appendChild(modal);

    // Handle form submission
    document.getElementById('add-trip-form').addEventListener('submit', async function(e) {
        e.preventDefault();
        await createTrip();
    });
}

async function createTrip() {
    try {
        const token = localStorage.getItem('accessToken');
        const tripData = {
            departure: document.getElementById('trip-departure').value,
            destination: document.getElementById('trip-destination').value,
            departureTime: document.getElementById('trip-departure-time').value,
            price: document.getElementById('trip-price').value
        };

        const response = await fetch('/api/admin/trips', {
            method: 'POST',
            headers: {
                'Authorization': 'Bearer ' + token,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(tripData)
        });

        if (response.ok) {
            alert('Thêm chuyến xe thành công!');
            closeModal(document.querySelector('.modal'));
            loadTrips();
        } else {
            alert('Lỗi thêm chuyến xe!');
        }
    } catch (error) {
        console.error('Lỗi thêm trip:', error);
        alert('Lỗi thêm chuyến xe!');
    }
}

async function editTrip(id) {
    alert(`Chỉnh sửa chuyến xe ID: ${id} - Chức năng sẽ được implement sau`);
}

async function deleteTrip(id) {
    if (!confirm('Bạn có chắc muốn xóa chuyến xe này?')) {
        return;
    }

    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch(`/api/admin/trips/${id}`, {
            method: 'DELETE',
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (response.ok) {
            alert('Xóa thành công!');
            loadTrips();
        } else {
            alert('Lỗi xóa!');
        }
    } catch (error) {
        console.error('Lỗi xóa trip:', error);
        alert('Lỗi xóa!');
    }
}

// ==================== BOOKING MANAGEMENT ====================

async function loadBookings() {
    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch('/api/admin/bookings', {
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (response.ok) {
            const bookings = await response.json();
            displayBookings(bookings);
        }
    } catch (error) {
        console.error('Lỗi tải bookings:', error);
    }
}

function displayBookings(bookings) {
    const tbody = document.querySelector('#bookings-table tbody');
    tbody.innerHTML = '';

    bookings.forEach(booking => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${booking.id}</td>
            <td>${booking.userName}</td>
            <td>${booking.tripInfo}</td>
            <td>${booking.seatNumber}</td>
            <td>${formatDateTime(booking.bookingDate)}</td>
            <td>${booking.status}</td>
            <td>
                <button class="action-btn view-btn" onclick="viewBooking(${booking.id})">
                    <i class="fas fa-eye"></i>
                </button>
                <button class="action-btn edit-btn" onclick="editBooking(${booking.id})">
                    <i class="fas fa-edit"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

async function viewBooking(id) {
    alert(`Xem chi tiết đặt vé ID: ${id} - Chức năng sẽ được implement sau`);
}

async function editBooking(id) {
    alert(`Chỉnh sửa đặt vé ID: ${id} - Chức năng sẽ được implement sau`);
}

// ==================== VEHICLE MANAGEMENT ====================

async function loadVehicles() {
    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch('/api/admin/vehicles', {
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (response.ok) {
            const vehicles = await response.json();
            displayVehicles(vehicles);
        }
    } catch (error) {
        console.error('Lỗi tải vehicles:', error);
    }
}

function displayVehicles(vehicles) {
    const tbody = document.querySelector('#vehicles-table tbody');
    tbody.innerHTML = '';

    vehicles.forEach(vehicle => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${vehicle.id}</td>
            <td>${vehicle.licensePlate}</td>
            <td>${vehicle.type}</td>
            <td>${vehicle.seatCount}</td>
            <td>${vehicle.status}</td>
            <td>
                <button class="action-btn edit-btn" onclick="editVehicle(${vehicle.id})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="action-btn delete-btn" onclick="deleteVehicle(${vehicle.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

function showAddVehicleForm() {
    alert('Chức năng thêm xe sẽ được implement sau');
}

async function editVehicle(id) {
    alert(`Chỉnh sửa xe ID: ${id} - Chức năng sẽ được implement sau`);
}

async function deleteVehicle(id) {
    if (!confirm('Bạn có chắc muốn xóa xe này?')) {
        return;
    }

    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch(`/api/admin/vehicles/${id}`, {
            method: 'DELETE',
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (response.ok) {
            alert('Xóa thành công!');
            loadVehicles();
        } else {
            alert('Lỗi xóa!');
        }
    } catch (error) {
        console.error('Lỗi xóa vehicle:', error);
        alert('Lỗi xóa!');
    }
}

// ==================== DRIVER MANAGEMENT ====================

async function loadDrivers() {
    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch('/api/admin/drivers', {
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (response.ok) {
            const drivers = await response.json();
            displayDrivers(drivers);
        }
    } catch (error) {
        console.error('Lỗi tải drivers:', error);
    }
}

function displayDrivers(drivers) {
    const tbody = document.querySelector('#drivers-table tbody');
    tbody.innerHTML = '';

    drivers.forEach(driver => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${driver.id}</td>
            <td>${driver.name}</td>
            <td>${driver.phone}</td>
            <td>${driver.licenseNumber}</td>
            <td>${driver.status}</td>
            <td>
                <button class="action-btn edit-btn" onclick="editDriver(${driver.id})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="action-btn delete-btn" onclick="deleteDriver(${driver.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

function showAddDriverForm() {
    alert('Chức năng thêm tài xế sẽ được implement sau');
}

async function editDriver(id) {
    alert(`Chỉnh sửa tài xế ID: ${id} - Chức năng sẽ được implement sau`);
}

async function deleteDriver(id) {
    if (!confirm('Bạn có chắc muốn xóa tài xế này?')) {
        return;
    }

    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch(`/api/admin/drivers/${id}`, {
            method: 'DELETE',
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (response.ok) {
            alert('Xóa thành công!');
            loadDrivers();
        } else {
            alert('Lỗi xóa!');
        }
    } catch (error) {
        console.error('Lỗi xóa driver:', error);
        alert('Lỗi xóa!');
    }
}

// ==================== UTILITY FUNCTIONS ====================

function formatCurrency(amount) {
    return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND'
    }).format(amount);
}

function formatDateTime(dateTime) {
    return new Date(dateTime).toLocaleString('vi-VN');
}

function closeModal(element) {
    const modal = element.closest('.modal');
    if (modal) {
        modal.remove();
    }
}

function logout() {
    localStorage.removeItem('accessToken');
    window.location.href = '/';
}

// Add modal styles
const modalStyles = `
<style>
.modal {
    display: block;
    position: fixed;
    z-index: 1000;
    left: 0;
    top: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0,0,0,0.5);
}

.modal-content {
    background-color: white;
    margin: 5% auto;
    padding: 0;
    border-radius: 8px;
    width: 80%;
    max-width: 500px;
    box-shadow: 0 4px 6px rgba(0,0,0,0.1);
}

.modal-header {
    padding: 20px;
    border-bottom: 1px solid #ecf0f1;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.modal-header h3 {
    margin: 0;
    color: #2c3e50;
}

.close {
    color: #aaa;
    font-size: 28px;
    font-weight: bold;
    cursor: pointer;
}

.close:hover {
    color: #000;
}

.modal-body {
    padding: 20px;
}

.form-group {
    margin-bottom: 15px;
}

.form-group label {
    display: block;
    margin-bottom: 5px;
    font-weight: 500;
    color: #2c3e50;
}

.form-group input,
.form-group select {
    width: 100%;
    padding: 8px;
    border: 1px solid #ddd;
    border-radius: 4px;
    font-size: 14px;
}

.form-actions {
    display: flex;
    gap: 10px;
    justify-content: flex-end;
    margin-top: 20px;
}

.btn {
    padding: 8px 16px;
    border: none;
    border-radius: 4px;
    cursor: pointer;
    font-size: 14px;
}

.btn-primary {
    background: #3498db;
    color: white;
}

.btn-secondary {
    background: #95a5a6;
    color: white;
}
</style>
`;

// Inject modal styles
document.head.insertAdjacentHTML('beforeend', modalStyles);

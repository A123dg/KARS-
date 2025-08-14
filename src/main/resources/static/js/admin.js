document.addEventListener('DOMContentLoaded', function() {
    checkAdminAuth();
    loadDashboardData();
});

// Navigation
document.querySelectorAll('.nav-link').forEach(link => {
    link.addEventListener('click', function(e) {
        e.preventDefault();

        // Remove active class from all links and sections
        document.querySelectorAll('.nav-link').forEach(l => l.classList.remove('active'));
        document.querySelectorAll('.content-section').forEach(s => s.classList.remove('active'));

        // Add active class to clicked link
        this.classList.add('active');

        // Show corresponding section
        const sectionId = this.getAttribute('data-section');
        document.getElementById(sectionId).classList.add('active');
        loadSectionData(sectionId);
    });
});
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
            method: 'GET',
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

// Load users
async function loadUsers() {
    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch('/api/admin/users', {
            method:'GET',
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

// Display users
function displayUsers(users) {
    const tbody = document.querySelector('#users-table tbody');
    tbody.innerHTML = '';

    users.forEach(user => {
        const row = document.createElement('tr');
        row.innerHTML = `
                    <td>${user.userId}</td>
                    <td>${user.name}</td>
                    <td>${user.phone}</td>
                    <td>${user.role}</td>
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

// Load trips
async function loadTrips() {
    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch('/api/admin/trips', {
            method:'GET',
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

// Display trips
function displayTrips(trips) {
    const tbody = document.querySelector('#trips-table tbody');
    tbody.innerHTML = '';

    trips.forEach(trip => {
        const row = document.createElement('tr');
        row.innerHTML = `
                    <td>${trip.tripId}</td>
                    <td>${trip.departureLocation}</td>
                    <td>${trip.arrivalLocation}</td>
                    <td>${formatDateTime(trip.departureTime)}</td>
                    <td>${formatCurrency(trip.price)}</td>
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

// Load bookings
async function loadBookings() {
    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch('/api/admin/bookings', {
            method:'GET',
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

// Display bookings
function displayBookings(bookings) {
    const tbody = document.querySelector('#bookings-table tbody');
    tbody.innerHTML = '';

    bookings.forEach(booking => {
        const row = document.createElement('tr');
        row.innerHTML = `
                    <td>${booking.bookingId}</td>
                    <td>${booking.passenger.username}</td>
                    <td>${booking.tripInfor}</td>
                    <td>${booking.seatNumber}</td>
                    <td>${formatDateTime(booking.bookingTime)}</td>
                    <td>${booking.passengerStatus}</td>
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

// Load vehicles
async function loadVehicles() {
    try {
        const token = localStorage.getItem('accessToken');
        const response = await fetch('/api/admin/vehicles', {
            method:'GET',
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

// Display vehicles
function displayVehicles(vehicles) {
    const tbody = document.querySelector('#vehicles-table tbody');
    tbody.innerHTML = '';

    vehicles.forEach(vehicle => {
        const row = document.createElement('tr');
        row.innerHTML = `
                    <td>${vehicle.vehicleId}</td>
                    <td>${vehicle.licensePlate}</td>
                    <td>${vehicle.vehicleType}</td>
                    <td>${vehicle.seat}</td>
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

// Load drivers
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
                    <td>${driver.driverId}</td>
                    <td>${driver.user.name}</td>
                    <td>${driver.user.phone}</td>
                    <td>${driver.licenseNumber}</td>
                    <td>${driver.driverStatus}</td>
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

// Utility functions
function formatCurrency(amount) {
    return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND'
    }).format(amount);
}

function formatDateTime(dateTime) {
    return new Date(dateTime).toLocaleString('vi-VN');
}

// Logout
function logout() {
    localStorage.removeItem('accessToken');
    window.location.href = '/';
}

// Placeholder functions for CRUD operations
function showAddUserForm() {
    alert('Chức năng thêm người dùng sẽ được implement sau');
}

function showAddTripForm() {
    alert('Chức năng thêm chuyến xe sẽ được implement sau');
}

function showAddVehicleForm() {
    alert('Chức năng thêm xe sẽ được implement sau');
}

function showAddDriverForm() {
    alert('Chức năng thêm tài xế sẽ được implement sau');
}

function editUser(id) {
    alert(`Chỉnh sửa người dùng ID: ${id}`);
}

function deleteUser(id) {
    if (confirm('Bạn có chắc muốn xóa người dùng này?')) {
        alert(`Xóa người dùng ID: ${id}`);
    }
}

function editTrip(id) {
    alert(`Chỉnh sửa chuyến xe ID: ${id}`);
}

function deleteTrip(id) {
    if (confirm('Bạn có chắc muốn xóa chuyến xe này?')) {
        alert(`Xóa chuyến xe ID: ${id}`);
    }
}

function viewBooking(id) {
    alert(`Xem chi tiết đặt vé ID: ${id}`);
}

function editBooking(id) {
    alert(`Chỉnh sửa đặt vé ID: ${id}`);
}

function editVehicle(id) {
    alert(`Chỉnh sửa xe ID: ${id}`);
}

function deleteVehicle(id) {
    if (confirm('Bạn có chắc muốn xóa xe này?')) {
        alert(`Xóa xe ID: ${id}`);
    }
}

function editDriver(id) {
    alert(`Chỉnh sửa tài xế ID: ${id}`);
}

function deleteDriver(id) {
    if (confirm('Bạn có chắc muốn xóa tài xế này?')) {
        alert(`Xóa tài xế ID: ${id}`);
    }
}

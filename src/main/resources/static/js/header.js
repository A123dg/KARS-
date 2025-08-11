// === Không dùng DOMContentLoaded ở đây ===

// Toàn bộ xử lý modal, form
const loginModal = document.getElementById('login-modal');
const registerModal = document.getElementById('register-modal');
const openLoginBtns = document.querySelectorAll('.login, #open-login');
const openRegisterBtns = document.querySelectorAll('.register, #open-register');
const closeLogin = document.getElementById('close-login');
const closeRegister = document.getElementById('close-register');
const loginForm = document.getElementById('login-form');
const registerForm = document.getElementById('register-form');
const loginError = document.getElementById('login-error');
const registerError = document.getElementById('register-error');

openLoginBtns.forEach(btn => {
    btn.addEventListener('click', e => {
        e.preventDefault();
        registerModal.style.display = 'none';
        loginModal.style.display = 'flex';
    });
});

openRegisterBtns.forEach(btn => {
    btn.addEventListener('click', e => {
        e.preventDefault();
        loginModal.style.display = 'none';
        registerModal.style.display = 'flex';
        const role = btn.getAttribute('data-role') || 'PASSENGER';
        document.getElementById('register-role').value = role;
    });
});

closeLogin.onclick = () => loginModal.style.display = 'none';
closeRegister.onclick = () => registerModal.style.display = 'none';

window.onclick = e => {
    if (e.target === loginModal) loginModal.style.display = 'none';
    if (e.target === registerModal) registerModal.style.display = 'none';
};

loginForm.addEventListener('submit', async function(e) {
    e.preventDefault();
    loginError.innerText = "";

    const phone = document.getElementById('login-phone').value;
    const password = document.getElementById('login-password').value;

    try {
        const res = await fetch('/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ phone, password })
        });

        if (res.ok) {
            const data = await res.json();
            localStorage.setItem('accessToken', data.accessToken);
            loginModal.style.display = 'none';
            window.location.reload();
        } else {
            loginError.innerText = "Sai số điện thoại hoặc mật khẩu.";
        }
    } catch {
        loginError.innerText = "Lỗi kết nối server.";
    }
});

const otpForm = document.getElementById('otp-form');
const otpError = document.getElementById('otp-error');
let registeredPhone = "";

registerForm.addEventListener('submit', async function(e) {
    e.preventDefault();
    registerError.innerText = "";

    const name = document.getElementById('register-name').value;
    const phone = document.getElementById('register-phone').value;
    const password = document.getElementById('register-password').value;
    const confirm = document.getElementById('register-confirm').value;
    const sex = document.getElementById('register-sex').value;
    const role = document.getElementById('register-role').value;

    if (password !== confirm) {
        registerError.innerText = "Mật khẩu nhập lại không khớp.";
        return;
    }

    try {
        const res = await fetch('/api/auth/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name, phone, password, sex, role })
        });

        if (res.ok) {
            registeredPhone = phone;
            await fetch('/api/otp/send', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ phone })
            });

            registerForm.style.display = 'none';
            otpForm.style.display = 'block';
        } else if (res.status === 409) {
            registerError.innerText = "Số điện thoại đã được sử dụng.";
        } else {
            registerError.innerText = "Không thể đăng ký. Vui lòng thử lại.";
        }
    } catch {
        registerError.innerText = "Có lỗi xảy ra khi đăng ký.";
    }
});

setTimeout(() => {
    loadUserProfile();
}, 100);

async function loadUserProfile() {
    const token = localStorage.getItem('accessToken');
    if (!token || token === "null" || token === "undefined") return;

    try {
        const res = await fetch('/api/user/profile', {
            method: 'GET',
            headers: {
                'Authorization': 'Bearer ' + token,
                'Content-Type': 'application/json'
            }
        });

        if (res.ok) {
            const contentType = res.headers.get("content-type");
            if (contentType && contentType.includes("application/json")) {
                const user = await res.json();
                showUserInfo(user);
            } else {
                console.warn("Server trả về không phải JSON:", await res.text());
                localStorage.removeItem('accessToken');
            }
        } else if (res.status === 401 || res.status === 403) {
            localStorage.removeItem('accessToken');
        } else {
            const text = await res.text();
            console.error('Lỗi khi tải profile:', res.status, res.statusText, text);
        }
    } catch (error) {
        console.error('Lỗi khi tải profile:', error);
    }
}


function showUserInfo(user) {
    const authDiv = document.querySelector('.auth');
    authDiv.innerHTML = `
    <div class="user-info">
      <i class="fa fa-user"></i>
      <span class="username" id="open-user-sidebar">${user.name}</span>
      <button id="logout-btn">Đăng xuất</button>
    </div>
  `;

    // Đăng xuất
    document.getElementById('logout-btn').addEventListener('click', () => {
        localStorage.removeItem('accessToken');
        window.location.reload();
    });

    // Mở sidebar khi click username
    document.getElementById('open-user-sidebar').addEventListener('click', () => {
        document.getElementById('sidebar-name').textContent = user.name;
        document.getElementById('sidebar-phone').textContent = user.phone;
        document.getElementById('sidebar-sex').textContent = user.sex;
        document.getElementById('user-sidebar').classList.add('open');
    });

    // Đóng sidebar
    document.getElementById('close-sidebar').addEventListener('click', () => {
        document.getElementById('user-sidebar').classList.remove('open');
    });

    // Nút cập nhật thông tin
    document.getElementById('update-user-btn').addEventListener('click', () => {
        const modal = document.getElementById('update-user-modal');
        modal.style.display = 'flex';
        document.getElementById('update-name').value = user.name || '';
        document.getElementById('update-sex').value = user.sex || '';
        document.getElementById('update-password').value = '';
        document.getElementById('update-password-confirm').value = '';
    });

    document.getElementById('close-update-user').addEventListener('click', () => {
        document.getElementById('update-user-modal').style.display = 'none';
    });

    window.addEventListener('click', (e) => {
        const modal = document.getElementById('update-user-modal');
        if (e.target === modal) {
            modal.style.display = 'none';
        }
    });

    document.getElementById('update-user-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const name = document.getElementById('update-name').value.trim();
        const sex = document.getElementById('update-sex').value;
        const password = document.getElementById('update-password').value.trim();
        const confirm = document.getElementById('update-password-confirm').value.trim();

        if (password && password !== confirm) {
            alert("Mật khẩu không khớp.");
            return;
        }

        try {
            const token = localStorage.getItem("accessToken");
            const res = await fetch('/api/user/update', {
                method: 'PUT',
                headers: {
                    'Authorization': 'Bearer ' + token,
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    name: name,
                    sex: sex,
                    password: password || null
                })
            });

            if (res.ok) {
                alert("Cập nhật thành công!");
                window.location.reload();
            } else {
                alert("Cập nhật thất bại: " + await res.text());
            }
        } catch (err) {
            console.error(err);
            alert("Mất kết nối");
        }
    });

    // Nút xem lịch sử booking
    const viewBookingBtn = document.getElementById('view-history-btn');
    if (viewBookingBtn) {
        viewBookingBtn.addEventListener('click', () => {
            loadBookingHistory();
            document.getElementById("booking-history-modal").style.display = "flex";
        });
    }

    // Đóng modal booking history
    document.getElementById("close-booking-history").addEventListener("click", () => {
        document.getElementById("booking-history-modal").style.display = "none";
    });
}

// Hàm tải lịch sử booking
async function loadBookingHistory() {
    try {
        const token = localStorage.getItem("accessToken");
        const res = await fetch("/api/booking/history", {
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });
        if (!res.ok) throw new Error("Lỗi tải lịch sử");

        const bookings = await res.json();
        const tbody = document.querySelector("#booking-history-table tbody");
        tbody.innerHTML = "";
        bookings.forEach(b => {
            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td>${b.bookingId}</td>
                <td>${b.pickupLocation}</td>
                <td>${b.dropOffLocation}</td>
                <td>${new Date(b.bookingTime).toLocaleString()}</td>
                <td>${b.seatNumber}</td>
                <td>${b.totalPrice} đ</td>
                <td>${b.status}</td>
            `;
            tbody.appendChild(tr);
        });
    } catch (err) {
        console.error(err);
    }
}
function togglePassword(id) {
    const input = document.getElementById(id);
    const iconElement = input.nextElementSibling;
    const icon = iconElement.querySelector('i');
    if (input.type === "password") {
        input.type = "text";
        icon.classList.remove('fa-eye');
        icon.classList.add('fa-eye-slash');
    } else {
        input.type = "password";
        icon.classList.remove('fa-eye-slash');
        icon.classList.add('fa-eye');
    }
}

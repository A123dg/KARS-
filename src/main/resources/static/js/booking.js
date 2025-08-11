const params = new URLSearchParams(window.location.search);
const tripId = params.get("tripId");

if (!tripId) {
    alert("Không tìm thấy chuyến đi");
    window.location.href = "/";
}

(function checkAuth() {
    const token = localStorage.getItem('accessToken');

    if (!token || token === "null" || token === "undefined") {
        localStorage.setItem('redirectAfterLogin', window.location.href);
        // Mở modal login ở header
        document.getElementById('login-modal').style.display = 'flex';
        return;
    }
})();

// Tải thông tin chuyến đi
async function loadTrip() {
    try {
        const res = await fetch(`/api/trips/${tripId}`);
        if (!res.ok) {
            alert("Không tải được thông tin chuyến");
            return;
        }

        const trip = await res.json();

        document.getElementById("trip-dates").innerText = `${trip.departureDate} - ${trip.arrivalDate}`;
        document.getElementById("trip-time").innerText = `🕗 ${trip.departureTime}`;
        document.getElementById("trip-route").innerText = `${trip.departureLocation} → ${trip.arrivalLocation}`;
        document.getElementById("trip-price").innerText = trip.price.toLocaleString() + " VNĐ";
        document.getElementById("trip-image").src = trip.imageUrl || "https://via.placeholder.com/120";
        document.getElementById("trip-title").innerText = trip.name || "Tên chuyến";
    } catch (error) {
        console.error("Lỗi khi tải chuyến:", error);
    }
}

// Xử lý đặt vé
document.getElementById("bookingForm").addEventListener("submit", async function (e) {
    e.preventDefault();

    const token = localStorage.getItem('accessToken');
    if (!token) {
        localStorage.setItem('redirectAfterLogin', window.location.href);
        document.getElementById('login-modal').style.display = 'flex';
        return;
    }

    const data = {
        tripId: tripId,
        pickupLocation: e.target.pickupLocation.value,
        dropoffLocation: e.target.dropoffLocation.value,
        seatNumber: parseInt(e.target.seatNumber.value)
    };

    try {
        const token = localStorage.getItem('accessToken');

        if (!token) {
            localStorage.setItem('redirectAfterLogin', window.location.href);
            document.getElementById('login-modal').style.display = 'flex';
            return;
        }

        const res = await fetch("/api/booking/${tripId}", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${token}` // BẮT BUỘC CÓ
            },
            body: JSON.stringify(data)
        });


        if (res.ok) {
            alert("Đặt chỗ thành công!");
        } else if (res.status === 401 || res.status === 403) {
            // Token hết hạn hoặc chưa đăng nhập
            localStorage.setItem('redirectAfterLogin', window.location.href);
            document.getElementById('login-modal').style.display = 'flex';
        } else {
            alert("Có lỗi xảy ra khi đặt chỗ");
        }
    } catch (error) {
        console.error("Lỗi khi đặt chỗ:", error);
        alert("Không thể kết nối đến server");
    }
});
loadTrip();

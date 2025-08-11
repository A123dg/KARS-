document.getElementById("searchForm").addEventListener("submit", async function (e) {
    e.preventDefault();

    const data = {
        seat: parseInt(document.getElementById("seat").value),
        pickupLocation: document.getElementById("pickupLocation").value,
        arrivalLocation: document.getElementById("arrivalLocation").value,
        departureDate: document.getElementById("departureDate").value,
        departureTime: document.getElementById("departureTime").value
    };

    const token = localStorage.getItem("accessToken");
    const resultContainer = document.getElementById("tripResults");
    resultContainer.innerHTML = "";

    try {
        const res = await fetch("/api/trips/search", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify(data)
        });

        const trips = await res.json();

        if (trips.length === 0) {
            resultContainer.innerHTML = "<p class='text-center'>Không tìm thấy chuyến nào phù hợp.</p>";
        } else {
            resultContainer.classList.add("row", "row-cols-1", "row-cols-md-2", "row-cols-lg-3", "g-4");

            trips.forEach(trip => {
                const card = document.createElement('div');
                card.className = 'col';
                card.innerHTML = `
                    <div class="card h-100 shadow-sm">
                        <img src="${trip.imageUrl || '/img/default.jpg'}" class="card-img-top" alt="Trip Image">
                        <div class="card-body">
                            <h5 class="card-title">${trip.departureLocation} → ${trip.arrivalLocation}</h5>
                            <p class="card-subtitle text-muted mb-2">${trip.seat} chỗ</p>
                            <div class="d-flex justify-content-between mb-2">
                                <span>${trip.departureTime}</span>
                                <span>${trip.arrivalTime || "?"}</span>
                            </div>
                            <div class="d-flex justify-content-between">
                                <div>
                                    <strong>${trip.price.toLocaleString()} VNĐ</strong><br>
                                    <small class="text-muted">${trip.availableSeats} ghế trống</small>
                                </div>
                                <div class="text-end">
                                    ${trip.originalPrice && trip.originalPrice > trip.price ?
                    `<strong class="text-decoration-line-through text-muted">${trip.originalPrice.toLocaleString()} VNĐ</strong><br>` : ''}
                                    <a href="/booking.html?tripId=${trip.tripId}" class="btn btn-sm btn-primary mt-1">Đặt vé</a>
                                </div>
                            </div>
                        </div>
                    </div>
                `;
                resultContainer.appendChild(card);
            });
        }
    } catch (err) {
        console.error("Lỗi khi tìm chuyến:", err);
        alert("Có lỗi xảy ra. Vui lòng thử lại.");
    }
});


const API_URL = "/api/v1/hall-bookings";

// ==========================================
// LOAD BOOKINGS WHEN PAGE OPENS
// ==========================================

document.addEventListener("DOMContentLoaded", () => {
    loadBookings();
});


// ==========================================
// GET ALL BOOKINGS
// ==========================================

async function loadBookings() {

    try {

        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to load bookings");
        }

        const bookings = await response.json();

        displayBookings(bookings);
        updateDashboard(bookings);

    } catch (error) {

        alert(error.message);

    }
}


// ==========================================
// DISPLAY BOOKINGS IN TABLE
// ==========================================

function displayBookings(bookings) {

    const tableBody = document.getElementById("bookingTableBody");

    tableBody.innerHTML = "";

    if (bookings.length === 0) {

        tableBody.innerHTML = `
            <tr>
                <td colspan="8" class="text-center">
                    No bookings found
                </td>
            </tr>
        `;

        return;
    }

    bookings.forEach(booking => {

        const row = document.createElement("tr");

        const values = [
            booking.bookingId,
            booking.customerName,
            booking.hallName,
            booking.eventDate,
            booking.hallCapacity,
            Number(booking.rentAmount).toFixed(2)
        ];

        values.forEach(value => {

            const cell = document.createElement("td");

            cell.textContent = value;

            row.appendChild(cell);

        });


        // Booking Status

        const statusCell = document.createElement("td");

        const badge = document.createElement("span");

        badge.textContent = booking.bookingStatus;

        badge.className = "status-badge status-" +
            booking.bookingStatus.toLowerCase();

        statusCell.appendChild(badge);

        row.appendChild(statusCell);


        // Action Buttons

        const actionCell = document.createElement("td");

        const editButton = document.createElement("button");

        editButton.textContent = "Edit";

        editButton.className = "btn btn-primary action-btn";

        editButton.addEventListener("click", () =>
            editBooking(booking)
        );


        const deleteButton = document.createElement("button");

        deleteButton.textContent = "Cancel";

        deleteButton.className = "btn btn-danger action-btn";

        deleteButton.addEventListener("click", () =>
            deleteBooking(booking.bookingId)
        );


        actionCell.appendChild(editButton);

        actionCell.appendChild(deleteButton);

        row.appendChild(actionCell);

        tableBody.appendChild(row);

    });

}


// ==========================================
// UPDATE DASHBOARD CARDS
// ==========================================

function updateDashboard(bookings) {

    document.getElementById("totalBookings").textContent =
        bookings.length;

    document.getElementById("confirmedBookings").textContent =
        bookings.filter(b =>
            b.bookingStatus === "CONFIRMED"
        ).length;

    document.getElementById("pendingBookings").textContent =
        bookings.filter(b =>
            b.bookingStatus === "PENDING"
        ).length;

}


// ==========================================
// CREATE OR UPDATE BOOKING
// ==========================================

document.getElementById("bookingForm").addEventListener(
    "submit",
    async function(event) {

        event.preventDefault();

        const bookingId =
            document.getElementById("bookingId").value;

        const booking = {

            customerName:
                document.getElementById("customerName").value,

            hallName:
                document.getElementById("hallName").value,

            eventDate:
                document.getElementById("eventDate").value,

            hallCapacity:
                Number(document.getElementById("hallCapacity").value),

            rentAmount:
                Number(document.getElementById("rentAmount").value),

            bookingStatus:
                document.getElementById("bookingStatus").value

        };


        const method = bookingId ? "PUT" : "POST";

        const url = bookingId
            ? `${API_URL}/${bookingId}`
            : API_URL;


        try {

            const response = await fetch(url, {

                method: method,

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(booking)

            });


            if (!response.ok) {

                const error = await response.json();

                throw new Error(
                    error.message ||
                    Object.values(error).join(", ") ||
                    "Unable to save booking"
                );

            }


            alert(bookingId
                ? "Booking updated successfully!"
                : "Booking created successfully!"
            );


            resetForm();

            await loadBookings();

        } catch (error) {

            alert(error.message);

        }

    }
);


// ==========================================
// EDIT BOOKING
// ==========================================

function editBooking(booking) {

    document.getElementById("bookingId").value =
        booking.bookingId;

    document.getElementById("customerName").value =
        booking.customerName;

    document.getElementById("hallName").value =
        booking.hallName;

    document.getElementById("eventDate").value =
        booking.eventDate;

    document.getElementById("hallCapacity").value =
        booking.hallCapacity;

    document.getElementById("rentAmount").value =
        booking.rentAmount;

    document.getElementById("bookingStatus").value =
        booking.bookingStatus;


    document.getElementById("formTitle").textContent =
        "Update Booking";


    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });

}


// ==========================================
// DELETE BOOKING
// ==========================================

async function deleteBooking(id) {

    const confirmDelete = confirm(
        "Are you sure you want to delete this booking?"
    );

    if (!confirmDelete) {
        return;
    }


    try {

        const response = await fetch(`${API_URL}/${id}`, {
            method: "DELETE"
        });


        if (!response.ok) {

            const error = await response.json();

            throw new Error(
                error.message || "Unable to delete booking"
            );

        }


        alert("Booking deleted successfully!");

        await loadBookings();

    } catch (error) {

        alert(error.message);

    }

}


// ==========================================
// RESET BOOKING FORM
// ==========================================

function resetForm() {

    document.getElementById("bookingForm").reset();

    document.getElementById("bookingId").value = "";

    document.getElementById("formTitle").textContent =
        "Add New Booking";

}


// Reset form when Clear button is clicked

document.getElementById("bookingForm").addEventListener("reset", () => {

    setTimeout(() => {

        document.getElementById("bookingId").value = "";

        document.getElementById("formTitle").textContent =
            "Add New Booking";

    }, 0);

});


// ==========================================
// SEARCH BOOKINGS BY EVENT DATE
// ==========================================

async function searchByDate() {

    const startDate =
        document.getElementById("startDate").value;

    const endDate =
        document.getElementById("endDate").value;


    if (!startDate || !endDate) {

        alert("Please select both start date and end date.");

        return;

    }


    if (startDate > endDate) {

        alert("Start date cannot be after end date.");

        return;

    }


    const params = new URLSearchParams({

        start: startDate,

        end: endDate

    });


    await fetchReport(
        `/reports/dates?${params.toString()}`
    );

}


// ==========================================
// SEARCH BOOKINGS BY HALL CAPACITY
// ==========================================

async function searchByCapacity() {

    const capacity =
        document.getElementById("minCapacity").value;


    if (!capacity || Number(capacity) < 51) {

        alert("Please enter a minimum capacity of 51 or more.");

        return;

    }


    const params = new URLSearchParams({

        minCapacity: capacity

    });


    await fetchReport(
        `/reports/capacity?${params.toString()}`
    );

}


// ==========================================
// SEARCH BOOKINGS BY STATUS
// ==========================================

async function searchByStatus() {

    const status =
        document.getElementById("reportStatus").value;


    const params = new URLSearchParams({

        status: status

    });


    await fetchReport(
        `/reports/status?${params.toString()}`
    );

}


// ==========================================
// COMMON REPORT FETCH FUNCTION
// ==========================================

async function fetchReport(endpoint) {

    try {

        const response = await fetch(API_URL + endpoint);


        if (!response.ok) {

            throw new Error("Unable to fetch report.");

        }


        const bookings = await response.json();

        displayBookings(bookings);


        alert(
            "Report generated successfully! Found " +
            bookings.length +
            " booking(s)."
        );


    } catch (error) {

        alert(error.message);

    }

}

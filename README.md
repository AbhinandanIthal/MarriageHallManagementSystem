
# Marriage Hall Booking Management System

A web-based Marriage Hall Booking Management System built with Spring Boot, MySQL, HTML, CSS, JavaScript and Bootstrap 5.
It supports booking CRUD, hall selection from a dropdown with automatic pricing, full or advance payment,
double-booking prevention, client-side and server-side validation, and booking reports.

## Features
- Add, view, update and delete (cancel) hall bookings
- Hall selection from a dropdown loaded from the database
- Rent and capacity filled in automatically after a hall is selected
- Full payment or advance-only payment, with payable-now and balance-due shown live
- Filter bookings by event date range, minimum hall capacity and booking status
- Prevent duplicate bookings of the same hall on the same date
- JavaScript form validation with clear messages (plus server-side validation and JSON error responses)
- Status badges, delete confirmation and a responsive Bootstrap 5 interface

## Technologies Used
- **Frontend:** HTML5, CSS3, JavaScript (fetch API), Bootstrap 5
- **Backend:** Java 21, Spring Boot, Spring MVC (REST), Spring Data JPA, Bean Validation
- **Database:** MySQL
- **Tools:** Maven, Git, GitHub, Eclipse / STS

## Booking Details
The system manages: Booking ID, Customer Name, Hall Name, Event Date, Hall Capacity, Rent Amount,
Booking Status, Payment Type (FULL / ADVANCE), Amount Paid and Balance Amount.

## Validation Rules
- Customer name is required (2-100 letters)
- A hall must be selected from the dropdown
- Event date must be in the future
- Hall capacity must be greater than 50
- Rent amount must be greater than 0 (taken from the selected hall)
- Booking status must be CONFIRMED, PENDING or CANCELLED
- A payment option (Full or Advance) must be chosen
- The same hall cannot be booked twice for the same date (HTTP 409)

## Database Setup
1. Install MySQL and make sure the server is running.
2. The database `marriage_hall_db` is created automatically on first start (`createDatabaseIfNotExist=true`).
   You can also create it manually: `CREATE DATABASE marriage_hall_db;`
3. Set your MySQL username in `src/main/resources/application.properties` (default `root`), or with the `DB_USERNAME` variable.
4. Set your database password with the `DB_PASSWORD` environment variable. **Never commit your password.**
   - Windows (PowerShell): `setx DB_PASSWORD "your_password"` (then restart Eclipse)
   - Eclipse: Run > Run Configurations > Environment tab > add `DB_PASSWORD`
   - Linux / macOS: `export DB_PASSWORD=your_password`
5. Tables `Halls` and `MarriageHallBookings` and five sample halls are created automatically.

## How to Run
1. Clone this repository:
   ```
   git clone https://github.com/<your-username>/Marriage-Hall-Booking-Management-System.git
   ```
2. Open the project in Eclipse / STS (File > Import > Maven > Existing Maven Projects).
3. Configure the MySQL database as described above.
4. Set the `DB_PASSWORD` environment variable.
5. Run `MarriageHallApplication` as a Spring Boot / Java application (or `./mvnw spring-boot:run`).
6. Open your browser and visit: `http://localhost:8080`

## API Endpoints
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/hall-bookings` | Get all bookings |
| GET | `/api/v1/hall-bookings/{id}` | Get booking by ID |
| POST | `/api/v1/hall-bookings` | Create a new booking |
| PUT | `/api/v1/hall-bookings/{id}` | Update a booking |
| DELETE | `/api/v1/hall-bookings/{id}` | Cancel (delete) a booking |
| GET | `/api/v1/hall-bookings/reports/dates?start=YYYY-MM-DD&end=YYYY-MM-DD` | Filter bookings by date range |
| GET | `/api/v1/hall-bookings/reports/capacity?minCapacity=VALUE` | Filter bookings by minimum capacity |
| GET | `/api/v1/hall-bookings/reports/status?status=STATUS` | Filter bookings by status |
| GET | `/api/v1/halls` | List halls for the dropdown |
| GET | `/api/v1/halls/payment-config` | Advance payment percentage |

Example request body (`POST` / `PUT`):
```json
{
  "customerName": "Asha Rao",
  "hallName": "Royal Palace Hall",
  "eventDate": "2027-02-14",
  "bookingStatus": "CONFIRMED",
  "paymentType": "ADVANCE"
}
```

## Live Demo
Deployed Website: <paste your Railway / Render URL here>

## Screenshots

### Home Page
<img width="1751" height="971" alt="Screenshot 2026-12-09 093152" src="https://github.com/user-attachments/assets/d3774603-9136-4415-bd24-7a877c59abb2" />

### Add Booking Form (hall dropdown, automatic rent, payment option)
<img width="1906" height="976" alt="image" src="https://github.com/user-attachments/assets/12ce49c8-2a6c-47ce-b386-1719cb452b35" />


### Validation Messages
![Validation](screenshots/validation.png)

### Booking Records
![Booking Records](screenshots/booking-records.png)

### Booking Reports
![Booking Reports](screenshots/booking-reports.png)

### Database (MySQL Workbench)
![Database](screenshots/database.png)

## Author
- **Name:** <your full name>
- **USN:** <your USN>
- **Semester & Section:** <your semester and section>
- **Institution:** Alva's Institute of Engineering and Technology, Mijar, Moodbidri

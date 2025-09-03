# Vehicle Booking System

A web-based Vehicle Booking System built with Java Servlets, JSP, MySQL, and Apache Tomcat.  
This system allows users to sign up, log in, book vehicles, and view their bookings and payments. Admins can manage bookings and payment records.

---

## Features

- User registration and login
- Vehicle booking with pickup location, destination, date, and weight
- Admin dashboard for viewing bookings and payments
- Payment page integration
- Responsive HTML front-end using Bootstrap

---

## Technologies Used

- **Backend:** Java Servlet
- **Frontend:** HTML, CSS, Bootstrap
- **Database:** MySQL
- **Server:** Apache Tomcat
- **Version Control:** Git & GitHub

---

## Project Structure

load-vehicle/
├── src/main/java/transpogo/
│ ├── AdminServlet.java
│ ├── BookingServlet.java
│ ├── LoginServlet.java
│ └── SignupServlet.java
├── src/main/webapp/
│ ├── WEB-INF/
│ │ ├── web.xml
│ │ └── lib/
│ ├── index.html
│ ├── loginpage.html
│ ├── booking.html
│ ├── payment.html
│ └── other HTML pages and images
└── README.md

yaml
Copy code

---

## How to Run

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-username/load-vehicle.git
Import the project into Eclipse or any Java IDE.

Set up MySQL database:

Create a database named vehicle_booking.

Create required tables: user, bookings, payments.

Update database credentials in:

AdminServlet.java

BookingServlet.java

LoginServlet.java

Run the project on Apache Tomcat server.

Open in browser:

bash
Copy code
http://localhost:8080/load-vehicle/loginpage.html
Notes
Ensure MySQL server is running before starting Tomcat.

Adjust JDBC URL, username, and password if your MySQL settings differ.

Admin functionalities require data in bookings and payments tables.

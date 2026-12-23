# Employee Attendance & Leave Tracker

Spring Boot, React and MySQL app with role-based access.

## Features
- Login with employee, manager and admin roles (BCrypt passwords)
- Daily check-in and check-out, one record per person per day
- Leave requests with manager or admin approval; no self-approval

## Run it
Needs Java 17+, Maven, Node 20+ and MySQL 8 on localhost.

    # terminal 1 (macOS or Linux)
    cd backend
    export DB_PASSWORD='your-mysql-password'
    export DEMO_PASSWORD='choose-a-password'
    mvn spring-boot:run

    # terminal 2
    cd frontend
    npm install
    npm run dev

Open http://localhost:5173 and log in as `employee`, `manager` or `admin` with your DEMO_PASSWORD.

## API
| Method | Path | Who |
|---|---|---|
| GET | /api/me | any user |
| GET | /api/attendance, /api/leaves | own records; managers and admins see all |
| POST | /api/attendance/check-in, /check-out | any user |
| POST | /api/leaves | any user |
| PATCH | /api/leaves/{id} | manager, admin |

This is a learning project. It uses HTTP Basic, so deploy only behind HTTPS.

# Hospital Management System

A comprehensive Hospital Management System built with JavaFX and MySQL. This system provides functionalities for patient registration, appointment scheduling, and staff management.

## Features

- **Patient Registration**: Register new patients with complete information
- **Appointment Scheduling**: Schedule appointments between patients and doctors
- **User Authentication**: Secure login system
- **Database Management**: MySQL database for data persistence

## Prerequisites

- **Java JDK 17** or higher
- **MySQL Server** (running on localhost:3306)
- **JavaFX 17** (included in the lib folder)

## Setup Instructions

### 1. Database Setup

Make sure MySQL is installed and running. Then execute the database setup script:

```bash
mysql -u root -p < database_setup.sql
```

Or manually import the database using MySQL Workbench or phpMyAdmin.

**Default Database Settings:**
- Host: localhost
- Port: 3306
- Database: hospital_db
- Username: root
- Password: Fawaz0901

**IMPORTANT:** If your MySQL root user has a password, you need to either:
1. Remove the password from the root user in MySQL, or
2. Update the password in `src/main/java/com/hospital/dao/DatabaseConnection.java` (line 10)

**Default Login Credentials:**
- Username: `admin`
- Password: `admin123`

### 2. Running the Application

Simply double-click `launch.bat` or `compile_and_run.bat` to start the application.

Alternatively, you can run from command line:

```bash
compile_and_run.bat
```

Or use the launcher:

```bash
launch.bat
```

## Project Structure

```
hospital-management-system/
├── src/main/java/com/hospital/
│   ├── controller/         # Controllers for UI logic
│   ├── dao/                # Data Access Objects
│   ├── model/              # Data models
│   ├── view/               # FXML UI files
│   └── MainApp.java        # Main application entry point
├── out/                    # Compiled classes
├── database_setup.sql      # Database schema and sample data
├── compile_and_run.bat     # Build and run script
└── launch.bat              # Application launcher
```

## Key Components

### Controllers
- **LoginController**: Handles user authentication
- **MainController**: Main dashboard navigation
- **PatientRegistrationController**: Patient registration logic
- **AppointmentSchedulerController**: Appointment management

### Models
- **User**: User authentication data
- **Patient**: Patient information
- **Doctor**: Doctor details
- **Appointment**: Appointment scheduling
- **Billing**: Billing information
- **Staff**: Staff management

### Database Tables
- `users`: User authentication
- `patients`: Patient records
- `doctors`: Doctor information
- `appointments`: Appointment scheduling
- `billing`: Billing records
- `staff`: Staff information

## Troubleshooting

### Application Won't Start

1. **Check MySQL is running:**
   ```bash
   tasklist | findstr mysqld
   ```

2. **Verify database exists:**
   ```sql
   SHOW DATABASES LIKE 'hospital_db';
   ```

3. **Check Java version:**
   ```bash
   java -version
   ```
   Should be Java 17 or higher.

### Database Connection Errors

- Ensure MySQL server is running on localhost:3306
- Check database credentials in `DatabaseConnection.java`
- Verify `hospital_db` database exists

### Compilation Errors

- Ensure all JavaFX JARs are in `src/main/java/com/hospital/lib/`
- Check Java version compatibility (Java 17)
- Recompile with `compile_and_run.bat`

## Future Enhancements

- Billing system implementation
- Medical records management
- Inventory management
- Report generation
- Email notifications
- Multi-user support

## License

This project is provided as-is for educational purposes.

## Support

For issues or questions, please check the troubleshooting section or review the code comments.


# COSC3110_Assignment2_PetCare_s4203654

# PetCare Management System

## 1. Project Overview

PetCare Management System is a Java console-based application designed to help a veterinary clinic manage owner records, pet information, and appointments.

The system provides CRUD operations, input validation, appointment priority management, wellness plan alerts, triage queue management, and file-based data persistence.

## 2. Technologies

- Programming Language: Java
- JDK Version: Java 17
- IDE: IntelliJ IDEA
- Data Storage: Text files (.txt)
- Java Libraries: Java Standard Library

No external libraries are required.

## 3. Main Features

### 3.1 Owner Management
- Add new owners.
- View all registered owners.
- Search owners by ID.
- Update owner information.
- Delete owners without registered pets.
- Validate owner IDs, names, and phone numbers.

### 3.2 Pet Management
- Register new pets.
- View all registered pets.
- Search pets by microchip number.
- Update pet information.
- Delete pets without active appointments.
- Link pets to existing owners.
- Validate microchip numbers and wellness plan expiry dates.

### 3.3 Appointment Management
- Create appointments for registered pets.
- View and search appointments.
- Add PDF document filenames to appointments.
- Update appointment status.
- Upgrade appointment priority.
- Calculate appointment fees based on priority.
- Delete active appointments while retaining discharged records.

### 3.4 Clinic Dashboard
- Display active appointments in a triage queue.
- Prioritise Emergency, Urgent, and Routine appointments.
- Sort appointments by appointment date within each priority.
- Identify wellness plans expiring within 30 days.
- Display expired wellness plans.

### 3.5 Data Persistence
- Load owner, pet, and appointment records when the application starts.
- Save updated records when the application exits.
- Validate records while reading data files.
- Prevent duplicate records.
- Restore appointment status, priority, fees, and associated document filenames.

## 4. Project Structure

```text
PetCare/
│
├── src/
│   └── petcare/
│       ├── app/
│       │   ├── Main.java
│       │   └── Test classes
│       │
│       ├── model/
│       │   ├── Owner.java
│       │   ├── Pet.java
│       │   └── Appointment.java
│       │
│       ├── manager/
│       │   └── ClinicManager.java
│       │
│       ├── persistence/
│       │   ├── OwnerFileHandler.java
│       │   ├── PetFileHandler.java
│       │   └── AppointmentFileHandler.java
│       │
│       └── ui/
│           └── ConsoleMenu.java
│
├── data/
│   ├── owners.txt
│   ├── pets.txt
│   └── appointments.txt
│
└── README.md
```

## 5. Setup and Execution

### Prerequisites
- Java Development Kit (JDK) 17 or later.
- IntelliJ IDEA or another Java IDE.

### Steps to Run

1. Clone or download the project repository.
2. Open the project in IntelliJ IDEA.
3. Configure the Project SDK to JDK 17.
4. Ensure the `src` directory is configured as the source root.
5. Ensure the `data` directory is located in the project root, alongside `src`.
6. Open `src/petcare/app/Main.java`.
7. Run the `Main.main()` method.

The application will load the existing records and display the main menu.

**Important:** The application uses relative paths to access the data files. Set the working directory to the project root when configuring the run configuration in IntelliJ IDEA.

## 6. Data File Format

The application uses three text files to store records.

### owners.txt

Format:

```text
ownerId|fullName|phoneNumber
```

### pets.txt

Format:

```text
microchipNumber|name|species|ownerId|wellnessPlanExpiryDate
```

### appointments.txt

Format:

```text
appointmentId|bookingDate|ownerId|microchipNumber|appointmentDate|priority|documents|baseFee|finalFee|status
```

Date and time values use the ISO LocalDateTime format:

```text
yyyy-MM-ddTHH:mm
```

## 7. Testing

The project includes standalone Java test classes to verify individual components and their integration.

| Test Class | Purpose |
|---|---|
| OwnerTest | Basic owner creation |
| PetTest | Pet creation and validation |
| AppointmentTest | Appointment validation and business rules |
| ClinicManagerTest | CRUD operations and management logic |
| OwnerFileHandlerTest | Owner file loading and saving |
| PetFileHandlerTest | Pet file loading and saving |
| AppointmentFileHandlerTest | Appointment file loading and saving |
| FilePersistenceIntegrationTest | Integration between file handlers and ClinicManager |
| DischargedAppointmentPersistenceTest | Historical appointment restoration |

### Running Tests

1. Open the required test class in IntelliJ IDEA.
2. Right-click the class.
3. Select Run.
4. Review the console output for test results.

**Note:** Persistence tests may read or modify files in the `data` directory. Back up the data files before running tests that write to them.

## 8. Data Initialization

The project includes sample records to support testing and demonstration.

The initial dataset contains at least:
- 15 owners.
- 15 pets.
- 15 appointments.

The application loads these records automatically when it starts.

## 9. Application Exit

Select option **5 – Save and Exit** from the main menu to save all current owner, pet, and appointment records before closing the application.

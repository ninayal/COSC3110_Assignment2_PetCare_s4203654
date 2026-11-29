# COSC3110_Assignment2_PetCare_s4203654
# PetCare Management System

## 1. Project Overview

PetCare Management System is a Java console application designed to manage veterinary clinic records, including pet owners, registered pets, and appointments.

The system provides record management, appointment processing, a triage queue, wellness plan alerts, and file-based data persistence.

## 2. Technologies

- Programming Language: Java
- Java Development Kit: JDK 17
- IDE: IntelliJ IDEA
- Data Storage: Text files (.txt)
- Java API: Java Standard Library

## 3. System Features

### 3.1 Owner Management
- Add new owner records.
- View registered owners.
- Search owners by ID.
- Update owner information.
- Delete owners when they have no registered pets.
- Validate owner IDs, names, and phone numbers.

### 3.2 Pet Management
- Register new pets.
- View registered pets.
- Search pets by microchip number.
- Update pet information.
- Delete pets when they have no active appointments.
- Associate pets with existing owners.
- Validate microchip numbers and wellness plan expiry dates.

### 3.3 Appointment Management
- Create appointments for registered pets.
- View and search appointments.
- Assign appointment priority and base fees.
- Automatically calculate fees based on priority.
- Add PDF document filenames to appointments.
- Update appointment status.
- Upgrade appointment priority.
- Delete eligible active appointments.

### 3.4 Clinic Dashboard
- Display the triage queue.
- Prioritise appointments in the order: Emergency, Urgent, and Routine.
- Sort appointments by appointment date within each priority.
- Identify wellness plans expiring within the next 30 days.
- Display expired wellness plans separately.

### 3.5 Data Persistence
- Load owner, pet, and appointment records from local text files at startup.
- Save updated records when the application exits.
- Prevent duplicate records.
- Preserve discharged appointments and their associated priority, base fees, and final fees.

## 4. Project Structure

```text
PetCare/
│
├── src/
│   └── petcare/
│       ├── app/
│       │   └── Main.java
│       ├── manager/
│       │   └── ClinicManager.java
│       ├── model/
│       │   ├── Owner.java
│       │   ├── Pet.java
│       │   └── Appointment.java
│       ├── persistence/
│       │   ├── OwnerFileHandler.java
│       │   ├── PetFileHandler.java
│       │   └── AppointmentFileHandler.java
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
- Java Development Kit (JDK) 17.
- IntelliJ IDEA or another Java IDE.

### Running the Application

1. Open the project in IntelliJ IDEA.
2. Configure the Project SDK to JDK 17.
3. Ensure that `src` is configured as the source root.
4. Ensure that the `data` directory is located in the project root, outside `src`.
5. Open `src/petcare/app/Main.java`.
6. Run the `Main.main()` method.

The application loads the existing records and displays the main console menu.

**Important:** The application's relative data file paths require the working directory to be set to the project root.

## 6. Data Files

The application uses three text files to store records:

- `owners.txt` – Stores owner information.
- `pets.txt` – Stores pet information and wellness plan expiry dates.
- `appointments.txt` – Stores appointment information, including booking details, priority, fees, documents, and status.

Each data file contains at least 15 sample records as required by the assignment.

Dates are represented using Java `LocalDateTime` and stored in ISO-8601 string format.

## 7. Application Exit

Select **5. Save and Exit** from the main menu to save all current owner, pet, and appointment records to their respective text files before terminating the application.

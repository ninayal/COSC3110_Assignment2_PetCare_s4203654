# 🐾 PetCare Management System

### A Java Console Application for Veterinary Clinic Management

![Java](https://img.shields.io/badge/Java-17-DB8BA5?style=for-the-badge&logo=openjdk&logoColor=white)
![Application](https://img.shields.io/badge/Application-Console-F1D7C8?style=for-the-badge)
![Storage](https://img.shields.io/badge/Storage-Local%20Text%20Files-C9A6B8?style=for-the-badge)
![Course](https://img.shields.io/badge/Course-COSC3110%20%2F%203111-E8B7C8?style=for-the-badge)

*A lightweight record management system designed to help veterinary
clinic staff manage owners, pets, appointments and daily clinic
priorities.*
:::

------------------------------------------------------------------------

## 🌸 Overview

PetCare Management System is a Java 17 console application developed for
the Java Programming assignment (COSC3110/COSC3111).

The application provides a simple way for veterinary clinic staff to
maintain owner profiles, register pets, process appointments and review
a clinic dashboard. It uses object-oriented programming, `ArrayList`
collections and local text-file storage to maintain records between
program runs.

The project focuses on the assignment's core requirements:

-   Managing owner, pet and appointment records.
-   Applying validation rules and maintaining relationships between
    records.
-   Processing appointment status and priority changes.
-   Displaying a triage queue and wellness plan alerts.
-   Loading records from local files at startup and saving them when the
    user exits.

> **Project scope:** This is a console-based academic prototype for the
> assignment. It is not a complete clinic administration platform.

## ✨ Features

  -----------------------------------------------------------------------
  Area                                Main functions
  ----------------------------------- -----------------------------------
  **Owner Directory**                 Add, view, search, update and
                                      delete owner profiles.

  **Pet Records**                     Register, view, search, update and
                                      delete pets; associate each pet
                                      with an existing owner.

  **Appointments**                    Create and search appointments,
                                      view records, attach PDF document
                                      filenames, update status, upgrade
                                      priority and review the calculated
                                      fee.

  **Clinic Dashboard**                Display the active triage queue and
                                      wellness plan alerts.

  **Data Persistence**                Load records from three local text
                                      files at startup and save current
                                      records when the user selects Save
                                      and Exit.
  -----------------------------------------------------------------------

### Appointment rules

-   New appointments begin with the `Scheduled` status.
-   Status can move forward one step at a time: `Scheduled` →
    `InTreatment` → `Discharged`.
-   Priority can only be upgraded: `Routine` → `Urgent` → `Emergency`.
-   Priority cannot be changed after an appointment is discharged.
-   The final fee is calculated from the original base fee:

  Priority      Fee calculation
  ----------- -----------------
  Routine              Base fee
  Urgent         Base fee + 25%
  Emergency      Base fee + 50%

The fee is recalculated from `baseFee` after a priority upgrade and
rounded to two decimal places.

### Clinic dashboard

-   **Triage Queue:** Includes appointments that have not been
    discharged. Appointments are ordered by priority (Emergency, Urgent,
    Routine), then by appointment date from earliest to latest.
-   **Wellness Plan Alerts:** Shows pets whose wellness plans expire
    within the next 30 days, ordered by expiry date.
-   **Expired Plans:** Displays pets whose wellness plans have already
    expired separately.


## 🧩 Application Structure

The source code is organised into packages so that each class has a
clear responsibility.

``` text
PetCare/
├── data/
│   ├── owners.txt
│   ├── pets.txt
│   └── appointments.txt
│
├── src/
│   └── petcare/
│       ├── app/
│       │   └── Main.java
│       │
│       ├── manager/
│       │   └── ClinicManager.java
│       │
│       ├── model/
│       │   ├── Owner.java
│       │   ├── Pet.java
│       │   └── Appointment.java
│       │
│       ├── persistence/
│       │   ├── OwnerFileHandler.java
│       │   ├── PetFileHandler.java
│       │   └── AppointmentFileHandler.java
│       │
│       └── ui/
│           ├── ConsoleMenu.java
│           ├── OwnerMenu.java
│           ├── PetMenu.java
│           ├── AppointmentMenu.java
│           ├── DashboardMenu.java
│           ├── ConsolePrompts.java
│           └── ConsoleColors.java
│
│
└── README.md
```

### Package responsibilities

  -----------------------------------------------------------------------
  Package                             Responsibility
  ----------------------------------- -----------------------------------
  `petcare.app`                       Starts the application and
                                      coordinates data loading, menu
                                      execution and saving.

  `petcare.model`                     Defines the Owner, Pet and
                                      Appointment entities and their own
                                      validation rules.

  `petcare.manager`                   Maintains the record collections
                                      and applies operations involving
                                      multiple records.

  `petcare.persistence`               Reads, parses, validates and writes
                                      each record type to its
                                      corresponding text file.

  `petcare.ui`                        Handles console menus, user input,
                                      prompts and display formatting.
  -----------------------------------------------------------------------

## 🏗️ Design and Data Relationships

The application uses three main entity classes:

-   **Owner:** Identified by a unique owner ID. Stores the owner's full
    name and phone number.
-   **Pet:** Identified by a unique 10-digit microchip number. Stores
    the pet's name, species, owner ID and wellness plan expiry date.
-   **Appointment:** Identified by a unique appointment ID. Connects an
    owner with a pet and stores booking details, priority, status,
    document filenames and fee information.

`ClinicManager` is responsible for managing the collections and checking
relationships between records. The user interface does not directly
manage the underlying collections or perform file operations.

### Record relationships

``` text
Owner
  │
  │ one owner can register multiple pets
  ▼
Pet
  │
  │ appointments refer to the owner and the pet
  ▼
Appointment
```

The application checks that a pet refers to an existing owner. An
appointment must reference an existing owner and a pet registered to
that owner.

## 💾 File Storage

PetCare uses three local text files:

  -------------------------------------------------------------------------------------------------------------------
  File                    Stored records          Record format
  ----------------------- ----------------------- -------------------------------------------------------------------
  `owners.txt`            Owner records           `id\|fullName\|phoneNumber`

  `pets.txt`              Pet records             `microchipNumber\|name\|species\|ownerId\|wellnessPlanExpiryDate`

  `appointments.txt`      Appointment records     Ten pipe-separated fields, including IDs, dates, priority,
                                                  documents, fees and status
  -------------------------------------------------------------------------------------------------------------------

Implementation details:

-   Records are stored one per line.
-   Fields are separated by the pipe character (`|`).
-   Files use UTF-8 encoding.
-   Dates are stored in ISO-8601 format and parsed into `LocalDateTime`
    objects.
-   Appointment document filenames are separated by semicolons (`;`); a
    dash (`-`) represents no attached document filenames.
-   Each file handler is responsible for its own record type.
-   Invalid records and duplicate identifiers are rejected during
    loading.
-   Current records are written back to their respective files when the
    user selects **Save and Exit**.

The project includes sample data to demonstrate file loading and the
dashboard. Each supplied data file should contain at least 15 valid
sample records, as required by the assignment.

## ▶️ Getting Started

### Prerequisites

-   Java Development Kit (JDK) 17 or later.
-   IntelliJ IDEA or another Java IDE.
-   Git, if you want to clone the repository.

Check your Java installation:

``` bash
java -version
javac -version
```

### Run with IntelliJ IDEA

1.  Clone or download the repository.
2.  Open the project in IntelliJ IDEA.
3.  Set the Project SDK to JDK 17.
4.  Check that the `src` directory is configured as the source root.
5.  Make sure the `data` folder is available in the project root and
    contains the three text files.
6.  Open `src/petcare/app/Main.java`.
7.  Run the `main()` method.

The program loads the records before displaying the main menu.

> **Important:** The application uses relative paths such as
> `data/owners.txt`. Run the application with the project root as its
> working directory so that the intended data files are used.

### Exit the application

Choose **5. Save and Exit** from the main menu. The application saves
the current owner, pet and appointment records before terminating.

Do not delete or replace the `data` folder if you need to retain the
supplied sample records.

## 🧪 Example Workflows to Verify

The following workflows can be used when checking the application:

1.  **Owner management:** Add an owner, search for the owner, update the
    profile and verify the saved record.
2.  **Pet registration:** Register a pet using an existing owner ID,
    then verify the pet record.
3.  **Appointment processing:** Create an appointment with a valid
    owner, pet, priority and base fee.
4.  **Priority upgrade:** Upgrade a Routine appointment and check that
    the fee is recalculated from the original base fee.
5.  **Status update:** Move an appointment from Scheduled to
    InTreatment, then to Discharged.
6.  **Dashboard:** Check the triage ordering and the upcoming and
    expired wellness plan sections.
7.  **Persistence:** Exit using Save and Exit, restart the application
    and check that the records remain available.


## 📚 Course Information

  Item          Details
  ------------- ---------------------------------------------------
  Course        COSC3110 / COSC3111 - Java Programming
  Project       Assignment 2 - Java Console Application (Part 1)
  Application   PetCare Management System
  Language      Java 17
  Storage       Local text files
  Student       Lam Thanh Yen Nhi
  Student ID    s4203654

Made for the Java Programming assignment\
**PetCare Management System** · 🐾
:::

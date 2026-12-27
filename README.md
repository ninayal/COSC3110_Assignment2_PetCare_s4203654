# 🐾 PetCare Management System

### A Java Console Application for Veterinary Clinic Management

![Java](https://img.shields.io/badge/Java-17-DB8BA5?style=for-the-badge&logo=openjdk&logoColor=white)
![Application](https://img.shields.io/badge/Application-Console-F1D7C8?style=for-the-badge)
![Storage](https://img.shields.io/badge/Storage-Local%20Text%20Files-C9A6B8?style=for-the-badge)
![Course](https://img.shields.io/badge/Course-COSC3110%20%2F%203111-E8B7C8?style=for-the-badge)

**Lam Thanh Yen Nhi - s4203654** · Assignment 2, Part 2 (Milestone 2)

------------------------------------------------------------------------

## 🌸 Overview

PetCare is a Java 17 console application for a veterinary clinic. Milestone 2
extends the Milestone 1 record system into a multi-user system with four roles,
loyalty pricing, soft delete, an audit trail and management reports.

The Milestone 1 version is kept under the `milestone1` tag.

## ✨ Features by role

| Role | What the user can do |
|---|---|
| **Clinic Manager** | Everything a receptionist and a veterinarian can do, plus manage staff accounts, deactivate and restore records, view the audit log and run reports |
| **Veterinarian** | View the triage queue, move their own appointments through treatment, attach PDF documents, search pets and appointments |
| **Receptionist** | Register and update owners and pets, book appointments, upgrade priority, view wellness plan alerts, search records |
| **Pet Owner** | View their own profile, loyalty tier, spending, pets and billing history (read only) |

Permissions are checked twice: the menu only lists what the role may do, and
each service method checks the role again.

## 📏 Business rules

### Fees and loyalty tiers

| Priority | Multiplier |
|---|---|
| Routine | 1.00 |
| Urgent | 1.25 |
| Emergency | 1.50 |

| Tier | Total discharged spending (VND) | Discount |
|---|---|---|
| Standard | 5,000,000 or less | 0% |
| Silver | more than 5,000,000 | 5% |
| Gold | more than 15,000,000 | 10% |
| Platinum | more than 35,000,000 | 15% |

The discount is applied at discharge, using the spending before that visit.
Tiers and discounts are calculated when needed and are never saved.

### Appointments

- Status moves one step at a time: `Scheduled` → `InTreatment` → `Discharged`.
- Priority can only go up, and never after discharge.
- The date must be on or after the booking day and before the wellness plan expires.
- An Emergency appointment must be on the booking day.
- Documents are named `AppointmentId_MicrochipNumber_DocName.pdf`.

### Soft delete

Records are marked inactive and are never removed. A pet, owner or veterinarian
cannot be deactivated while related records are still open. Appointments are
never deleted.

## 🧩 Design

![UML class diagram](docs/petcare-class-diagram.png)

A vector version is in [`docs/petcare-class-diagram.svg`](docs/petcare-class-diagram.svg), and the editable
draw.io file is [`docs/petcare-class-diagram.drawio`](docs/petcare-class-diagram.drawio).

```text
src/petcare/
├── app/          Main and the object wiring
├── ui/           Login screen and role menus
├── service/      Business rules, permissions, reports, audit
├── repository/   Storage interfaces and in-memory implementations
├── persistence/  Text file reading and writing
├── model/        Users, pets, appointments, log entries
└── exception/    Custom exceptions
```

- **Inheritance:** `User` → `Staff` / `Owner`, and `Pet` → `Dog` / `Cat` / `ExoticPet`.
- **Polymorphism:** `displayDashboard()` and `getCareComplexityFactor()` behave differently for each subclass.
- **Interfaces:** services depend on the repository interfaces, not on the file classes.
- **Enums:** `Priority`, `AppointmentStatus`, `Role`, `UserStatus` and `AuditAction` replace free text.
- **Factory methods:** the type tag in each file line decides which subclass is created.

## ▶️ Getting started

1. Install JDK 17 or later.
2. Open the project folder in IntelliJ IDEA and mark `src` as the sources root.
3. Check that the run configuration uses the project folder as the working directory, so `data/` is found.
4. Run `src/petcare/app/Main.java`.

Set the `NO_COLOR` environment variable if the console does not show colours.

### Sample logins

| Role | Username | Password |
|---|---|---|
| Clinic Manager | `manager` | `manager123` |
| Receptionist | `reception` | `front123` |
| Veterinarian | `vet.minh` or `vet.anna` | `vet123` |
| Pet Owner | `john.smith` | `owner123` |
| Inactive account (login is denied) | `vet.khoa` | `vet123` |

Passwords are stored as plain text, as the assignment allows.

## 💾 Data files

| File | Content |
|---|---|
| `data/users.txt` | All accounts |
| `data/owners.txt` | Owner ID and phone number |
| `data/pets.txt` | Dogs, cats and exotic pets |
| `data/appointments.txt` | Appointments |
| `data/logs.txt` | Audit log (append only) |

Fields are separated by `|` and list items by `;`. Data is saved after every
successful change and again on exit. A malformed line is reported and skipped, and it
stays at the end of its file so it can be corrected.

The sample wellness plan and appointment dates are set around **28 December 2026**.

------------------------------------------------------------------------

Made for the Java Programming assignment
**PetCare Management System** · 🐾

# Vehicle Rental Management System (VRMS)

A Java desktop application for the front counter of a small vehicle rental shop.
Staff can manage vehicles and customers, rent and return vehicles with the correct
fee, and see total income — all saved in a local SQLite database.

Built for the **Object Oriented Programming** coursework, Diploma in Software
Engineering 26.2, NIBM School of Computing.

## Team

| Name | Student ID |
|---|---|
| K M M Sandaruwan | CODSE262F-001 |
| U P J D Pathirana | CODSE262F-006 |
| D C K N Jayasinghe | CODSE262F-009 |

## Features

- **Staff login** with username and password
- **Vehicles** – add, view, edit and delete (a rented vehicle cannot be deleted)
- **Customers** – register, view, edit and delete, with NIC, phone and email validation
- **Rent & return** – correct fee for each vehicle type, optional 0–50% discount
- **Dashboard cards** – total income, active rentals and returned rentals
- **Saved data** – everything is stored in `rental_system.db`, so nothing is lost on close

## Vehicle types and extra charges

Fee = daily rate × days + extra charge (then minus any discount).

| Type | Extra charge |
|---|---|
| Car | Rs. 1,000 |
| Van | Rs. 2,500 |
| SUV | Rs. 3,500 |
| Bus | Rs. 5,000 |
| Truck | Rs. 5,000 |
| Three-wheeler | Rs. 750 |
| Motorbike | Rs. 500 |
| Scooter | Rs. 400 |

## Technology

| Part | Technology |
|---|---|
| Language | Java 17 or newer |
| User interface | Java Swing + FlatLaf 3.7.2 |
| Database | SQLite via JDBC (sqlite-jdbc 3.47.1.0) |
| Build | `javac` / `java`, libraries in `lib/` |

## Project structure

```
src/
├── Main.java              Starts the app and opens the login window
├── ui/                    Presentation layer (screens, no SQL)
│   ├── LoginFrame.java
│   └── DashboardFrame.java
├── model/                 Domain layer (classes and business rules)
│   ├── Billable.java      Interface: anything that can be charged for
│   ├── Vehicle.java       Abstract parent of all vehicle types
│   ├── Car.java, Van.java, SUV.java, Bus.java,
│   │   Truck.java, ThreeWheeler.java, Motorbike.java, Scooter.java
│   ├── Customer.java
│   └── Rental.java
└── db/                    Data layer (the only code that talks to SQLite)
    └── DatabaseHelper.java
lib/
├── flatlaf-3.7.2.jar
└── sqlite-jdbc-3.47.1.0.jar
```

## OOP concepts used

| Concept | Where |
|---|---|
| Encapsulation | Private fields with validating setters in `Customer`, `Vehicle`, `Rental` |
| Inheritance | 8 vehicle classes `extend Vehicle`; `LoginFrame extends JFrame` |
| Polymorphism (overriding) | Each vehicle type overrides `calculateRentalFee(int days)` and `getType()` |
| Polymorphism (overloading) | `calculateRentalFee(days)` and `calculateRentalFee(days, discount)`; multiple constructors in `Rental` and `Customer` |
| Abstraction | `abstract class Vehicle`, `interface Billable`, `DatabaseHelper` hides SQL from the UI |
| Aggregation | `Rental` holds a `Customer` and a `Vehicle` |
| Static factory | `Vehicle.create(type, ...)` builds the right subclass from the database |

## How to run

1. Install **JDK 17 or newer** and check it with `java -version`.
2. Download or clone this repository and open a terminal in the project folder.
3. Compile and run:

**Windows (Command Prompt or PowerShell)**
```
javac -cp "lib/*" -d bin src/Main.java src/ui/*.java src/model/*.java src/db/*.java
java -cp "bin;lib/*" Main
```

**macOS / Linux**
```
javac -cp "lib/*" -d bin src/Main.java src/ui/*.java src/model/*.java src/db/*.java
java -cp "bin:lib/*" Main
```

You can also open the folder in **VS Code** with the Java Extension Pack and press **Run** on `Main.java`.

The database file `rental_system.db` is created automatically on first run.

### Demo login

| Username | Password |
|---|---|
| admin | 1234 |
| staff1 | 1234 |
| staff2 | 1234 |

## Known limitations

- Staff logins are written in the code, not stored in the database.
- Rentals store a number of days, not real dates, so late returns are not charged.
- Only one computer can use the database at a time.
- Tables have no search or filter.

## Future improvements

- Staff table with hashed passwords, and an abstract `Person` class for `Customer` and `Staff`
- Start, due and return dates with an automatic late fee
- Enums for status values instead of text
- Search boxes, printable receipts and monthly income reports
- JUnit tests for every fee and validation rule
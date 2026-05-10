# OBJECT ORIENTED PROGRAMMING USING JAVA
## Project Based Learning Report

**Year/Semester/Academic Year:** I/II/2025-2026
**Project Title:** Smart Parking System (Slot Allocation & Billing Engine)

| Field | Details |
| :--- | :--- |
| **Student Name(s)** | ROHAN RAM MANOHAR, SHIVANI SHIBU, ABHIJITH P |
| **USN(s)** | 25MCAR0114, [Add USN 2], [Add USN 3] |
| **Specialization** | ELECTIVES |
| **Semester** | 2nd Semester |
| **Submission Date** | May 05, 2026 |
| **Faculty Name** | Dr. N. Gobi |

---

## 1. Project Overview

### 1.1 Introduction
The **Smart Parking System** is an automated solution designed to optimize the management of parking spaces in modern urban environments. As the number of vehicles increases, the difficulty of finding and managing parking slots manually has grown significantly. This project provides a robust, scalable, and efficient engine for managing slot allocation and billing.

### 1.2 Problem Statement
Manual parking systems suffer from:
- Inefficient slot utilization due to lack of coordination.
- Human error in billing and manual time tracking.
- Lack of real-time data for administrators and users.
- High operational costs and slow entry/exit processing times.

### 1.3 Objectives & Purpose
The primary objective is to build a thread-safe, object-oriented system that:
- Automatically assigns the best available slot based on vehicle size and type.
- Provides real-time status updates through a modern web interface.
- Calculates dynamic fees based on various pricing strategies (Standard vs Night).
- Maintains a persistent audit trail of all transactions for security and auditing.

---

## 2. Java Concepts Applied

### 2.1 Core OOP Pillars
The project is built on the four pillars of Object-Oriented Programming:
- **Encapsulation:** All data fields in classes like `Ticket` and `ParkingSlot` are private, accessed through getter and setter methods to ensure data integrity and security.
- **Inheritance:** A clean hierarchy is established starting from an abstract `Vehicle` class, specialized into `Car`, `Bike`, and `Truck`.
- **Polymorphism:** The `PricingStrategy` interface allows the system to behave differently at runtime depending on the selected billing logic, without changing the core engine.
- **Abstraction:** Complex slot management logic is hidden inside the `ParkingLot` class, providing a clean API to the frontend and CLI.

### 2.2 Advanced Concepts

| Java Concept | Specific Implementation in Project | Purpose |
| :--- | :--- | :--- |
| **Abstract Classes** | `Vehicle.java` | To define common properties like `licensePlate` and `type` for all vehicles. |
| **Interfaces** | `PricingStrategy.java` | To define a contract for fee calculation that can be swapped dynamically. |
| **Exception Handling** | `try-catch` blocks in `Main` | To manage cases like full parking lots or invalid ticket IDs gracefully. |
| **File I/O** | `java.io.FileWriter` | To provide persistence for revenue reports and daily parking logs. |
| **Multithreading** | `synchronized` methods | To ensure that two vehicles aren't assigned the same slot simultaneously. |
| **Collections API** | `HashMap<String, Ticket>` | To store and quickly retrieve active tickets by their ID. |

---

## 3. Implementation

### 3.1 Development Environment
| Component | Details |
| :--- | :--- |
| **JDK Version** | JDK 20 (Oracle Java 20.0.1) |
| **Build Tool** | None (Standard Java Compilation) |
| **Operating System** | Windows 11 |
| **Additional Libraries/APIs** | None (Standard Java Libraries only) |

### 3.2 Code Structure
List of Java source files and their purpose:
•   Main.java – Entry point, initializes the application and CLI menu
•   ParkingLot.java – Core engine that manages parking slots and allocation logic
•   Vehicle.java – Abstract base class defining common vehicle properties
•   Car.java, Bike.java, Truck.java – Concrete classes for specific vehicle types
•   ParkingSlot.java – Represents individual parking spaces and their occupancy state
•   Ticket.java – Stores session metadata, including entry/exit times and fees
•   PricingStrategy.java – Interface defining the contract for various billing algorithms
•   HourlyPricing.java – Implementation of standard hourly-based billing logic
•   NightPricing.java – Implementation of premium night-shift billing logic
•   FileManager.java – Handles persistent storage and retrieval of parking logs
•   ParkingServer.java – Provides a RESTful API to communicate with the web dashboard

### 3.3 Key Code Snippets

#### Snippet 1: Thread-Safe Slot Allocation
```java
public synchronized Ticket parkVehicle(Vehicle vehicle) throws Exception {
    for (ParkingSlot slot : slots) {
        if (!slot.isOccupied() && slot.getSupportedType() == vehicle.getType()) {
            slot.park(vehicle);
            Ticket ticket = new Ticket(vehicle, slot);
            activeTickets.put(ticket.getTicketID(), ticket);
            return ticket;
        }
    }
    throw new Exception("No available slots for " + vehicle.getType());
}
```

#### Snippet 2: Strategy Pattern for Dynamic Billing
```java
public interface PricingStrategy {
    double calculateFee(long durationMillis);
}

// In Ticket.java
public void calculateFee(PricingStrategy strategy) {
    this.fee = strategy.calculateFee(exitTime - entryTime);
}
```

#### Snippet 3: Abstract Base Class (Abstraction)
```java
public abstract class Vehicle {
    private String licensePlate;
    private VehicleType type;

    public Vehicle(String licensePlate, VehicleType type) {
        this.licensePlate = licensePlate;
        this.type = type;
    }

    public abstract double getSizeMultiplier(); // For specialized billing
}
```

---

## 4. Output & Screenshots

### 4.1 CLI Interface
The CLI provides a menu-driven interface for system administrators.
```text
=== Smart Parking System ===
1. Park Vehicle
2. Exit Vehicle
3. View Status
Enter choice: 1
Enter vehicle type: Car
Enter license plate: KA-01-AB-1234
Slot allocated: 5
Ticket ID: T-1714765921
```

### 4.2 Modern Web Dashboard
The project includes a **Glassmorphism-themed Frontend** that interacts with the Java backend via a REST API. 

![Smart Parking Dashboard](dashboard_screenshot.png)
*Figure 1: Real-time Smart Parking Dashboard featuring live slot occupancy mapping, revenue tracking, and instant license plate search.*

### 4.3 Command Line Interface (CLI) Execution
The core Java logic is validated through the terminal interface, showing successful slot allocation and fee calculation.

![CLI Execution](cli_screenshot.png)
*Figure 2: CLI Console output demonstrating vehicle parking, dynamic fee calculation upon exit, and revenue report generation.*

### 4.4 Data Persistence (Log Files)
Persistence is verified by inspecting the system-generated log files where every transaction is recorded.

![Parking Logs](logs_screenshot.png)
*Figure 3: Snippet of `parking_logs.txt` showing the persistent audit trail and historical parking data stored by the FileManager.*

---

## 5. Challenges Faced & Key Learnings

### 5.1 Challenges
1. **Concurrency Management:** Designing a system that remains stable under high-frequency access from multiple sources (CLI and Web). We utilized Java's `synchronized` keyword to ensure thread safety.
2. **Flexible Billing Requirements:** Creating a pricing engine that could be updated without modifying the core parking logic. We solved this using the **Strategy Pattern**.
3. **Log Parsing:** Efficiently calculating total revenue from a text-based log file required robust string parsing and error handling in the `FileManager` class.

### 5.2 Key Learnings
1. **Design Patterns:** Gained deep understanding of the **Strategy Pattern** for behavior swapping and the **Singleton Pattern** for resource management.
2. **Clean Code:** Learned the importance of modularity. By separating `ParkingLot` logic from `ParkingServer` logic, we made the system easier to test and maintain.
3. **API Design:** Building a custom HTTP server in Java taught us how to structure JSON responses and handle CORS for cross-origin frontend requests.

---

## 6. Testing & Validation

### 6.1 Unit Testing
We conducted rigorous tests on individual modules:
- **Pricing Tests:** Verified that partial hours are rounded up correctly.
- **Slot Allocation Tests:** Confirmed that a Truck cannot be assigned to a Bike slot.

### 6.2 Integration Testing
The system was validated by:
1. Parking a vehicle via the Web UI.
2. Verifying the slot occupancy status in the CLI.
3. Exiting the vehicle and checking if the `parking_logs.txt` was updated with the correct fee.

---

## 7. Conclusion

The **Smart Parking System** successfully demonstrates the integration of core Java OOP principles with modern full-stack development techniques. By solving the problem of manual parking management through automation, thread safety, and persistent logging, we have created a professional-grade solution that is scalable and ready for real-world deployment.

---

## 8. Future Scope

- **Database Migration:** Transitioning from text-file logging to a formal SQL database.
- **IOT Integration:** Connecting physical sensors to the slots for automatic detection.
- **Advanced UI:** Adding 3D visualizations of the parking lot using Three.js.

---

## 9. References

List all sources consulted. Use a consistent citation format (APA / IEEE).
•   [1] Eric Freeman & Elisabeth Robson. (2020). Head First Design Patterns. O'Reilly Media.
•   [2] Oracle Corporation. (2024). Java SE Documentation. https://docs.oracle.com/en/java/
•   [3] MDN Web Docs. (2024). Web APIs and modern CSS layout. https://developer.mozilla.org/

---

## 10. Declaration

We hereby declare that this project report is our own original work and has been completed in partial fulfilment of the requirements of the Object Oriented Programming using Java course. All sources of information and references have been duly acknowledged.

| Student Name | Signature | Date |
| :--- | :--- | :--- |
| ROHAN RAM MANOHAR | ________________ | May 05, 2026 |
| SHIVANI SHIBU | ________________ | May 05, 2026 |
| ABHIJITH P | ________________ | May 05, 2026 |


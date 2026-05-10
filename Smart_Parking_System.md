# Smart Parking System (Slot Allocation Engine)

## 1. Project Overview

The Smart Parking System is designed to efficiently manage parking slots
by dynamically allocating available spaces to incoming vehicles. The
system tracks vehicle entry and exit times, calculates parking fees
based on duration, and prevents slot conflicts using synchronized
allocation. This project solves real-world problems such as manual
parking inefficiencies, incorrect billing, and slot mismanagement.

------------------------------------------------------------------------

## 2. Java Concepts Applied

  -----------------------------------------------------------------------
  Java Concept      Where Used in Project        Brief Description
  ----------------- ---------------------------- ------------------------
  OOP (Classes &    Vehicle, ParkingSlot,        Core structure of system
  Objects)          ParkingLot, Ticket           

  Inheritance &     Vehicle → Car, Bike, Truck   Different vehicle types
  Polymorphism                                   with specific behaviors

  Interfaces        PricingStrategy              Flexible billing logic

  Exception         Slot allocation, invalid     Handles runtime errors
  Handling          ticket                       

  File I/O          FileManager                  Stores parking logs

  Multithreading    ParkingLot                   Handles concurrent
                                                 vehicle entry
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 3. Implementation

### 3.1 Development Environment

-   IDE: IntelliJ IDEA
-   JDK Version: 17
-   Build Tool: None
-   OS: Windows 11
-   Libraries: Standard Java Libraries

### 3.2 Code Structure

-   Main.java -- Entry point
-   Vehicle.java -- Abstract class
-   Car.java, Bike.java, Truck.java -- Subclasses
-   ParkingSlot.java -- Slot details
-   ParkingLot.java -- Core logic
-   Ticket.java -- Stores entry/exit info
-   PricingStrategy.java -- Interface
-   HourlyPricing.java -- Pricing logic
-   FileManager.java -- File operations

### 3.3 Key Code Snippets

#### Snippet 1: Exception Handling

``` java
try {
    allocateSlot(vehicle);
} catch (Exception e) {
    System.out.println("Error: " + e.getMessage());
}
```

#### Snippet 2: Polymorphism

``` java
double fee = pricingStrategy.calculateFee(hours);
```

#### Snippet 3: Synchronization

``` java
public synchronized ParkingSlot assignSlot(Vehicle v) {
    // prevents double booking
}
```

------------------------------------------------------------------------

## 4. Output / Screenshots

Sample Output:

    1. Park Vehicle
    2. Exit Vehicle
    3. View Status

    Enter choice: 1
    Enter vehicle type: Car
    Slot allocated: 5
    Ticket ID: T123

    Enter choice: 2
    Enter Ticket ID: T123
    Parking fee: ₹50

------------------------------------------------------------------------

## 5. Challenges Faced & Learnings

### Challenges

-   Designing scalable class hierarchy
-   Preventing slot conflicts
-   Managing time-based billing

### Key Learnings

-   Strong understanding of OOP concepts
-   Practical implementation of multithreading
-   File handling and real-world system design

------------------------------------------------------------------------

## 6. References

-   Oracle Java Documentation: https://docs.oracle.com/en/java/
-   Java Programming Books

------------------------------------------------------------------------

## 7. Declaration

This project is an original work completed as part of Object Oriented
Programming using Java coursework.

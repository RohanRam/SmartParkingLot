# Smart Parking System

[![Java](https://img.shields.io/badge/Java-17%2B-orange)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-MIT-green)](LICENSE)

A comprehensive Smart Parking System built with Java that efficiently manages parking slots through dynamic allocation, real-time monitoring, and flexible billing strategies. This project demonstrates advanced Object-Oriented Programming concepts including inheritance, polymorphism, multithreading, and design patterns.

## 🚀 Features

### Core Functionality
- **Dynamic Slot Allocation**: Automatically assigns optimal parking slots based on vehicle type and availability
- **Real-time Monitoring**: Live dashboard showing parking lot status and occupancy
- **Thread-Safe Operations**: Synchronized slot allocation prevents conflicts in concurrent environments
- **Flexible Billing**: Multiple pricing strategies (Hourly, Night) with dynamic fee calculation
- **Persistent Logging**: Complete audit trail of all parking transactions
- **Web Dashboard**: Modern glassmorphism-themed interface for easy management

### Vehicle Support
- Cars (standard slots)
- Bikes (compact slots)
- Trucks (large slots)

### Advanced Features
- RESTful API for integration
- Revenue tracking and reporting
- Search functionality by license plate
- Exception handling for robust error management
- File I/O for data persistence

## 🏗️ Architecture

The system follows SOLID principles and clean architecture:

```
Smart Parking System
├── Backend (Java)
│   ├── Core Engine
│   │   ├── ParkingLot.java - Main allocation logic
│   │   ├── ParkingSlot.java - Individual slot management
│   │   └── Ticket.java - Session tracking
│   ├── Vehicle Hierarchy
│   │   ├── Vehicle.java (Abstract)
│   │   ├── Car.java
│   │   ├── Bike.java
│   │   └── Truck.java
│   ├── Pricing Strategies
│   │   ├── PricingStrategy.java (Interface)
│   │   ├── HourlyPricing.java
│   │   └── NightPricing.java
│   ├── Utilities
│   │   ├── FileManager.java - Persistence layer
│   │   └── ParkingServer.java - REST API server
│   └── Main.java - CLI entry point
└── Frontend (Web)
    ├── index.html - Dashboard interface
    ├── style.css - Glassmorphism styling
    └── script.js - Interactive functionality
```

## 🛠️ Technologies Used

- **Backend**: Java 17+
- **Frontend**: HTML5, CSS3, JavaScript (ES6+)
- **Server**: Built-in Java HTTP Server
- **Concurrency**: Java Multithreading with synchronization
- **Persistence**: File I/O with JSON/text formats
- **Design Patterns**: Strategy Pattern, Factory Pattern, Singleton

## 📋 Prerequisites

- Java Development Kit (JDK) 17 or higher
- Modern web browser (Chrome, Firefox, Safari, Edge)
- Windows/Linux/Mac OS

## 🚀 Installation & Setup

### 1. Clone the Repository
```bash
git clone https://github.com/your-username/smart-parking-system.git
cd smart-parking-system
```

### 2. Compile the Java Code
```bash
# Compile all Java files
javac *.java
```

### 3. Run the Application

#### Option A: Web Dashboard (Recommended)
```bash
# Start the web server
java ParkingServer
```
Then open your browser and navigate to: `http://localhost:8080`

#### Option B: Command Line Interface
```bash
# Run the CLI version
java Main
```

## 📖 Usage

### Web Dashboard
1. **Park a Vehicle**:
   - Select vehicle type from dropdown
   - Enter license plate number
   - Click "Park Vehicle"
   - System assigns optimal slot and generates ticket

2. **Exit a Vehicle**:
   - Enter ticket ID
   - Click "Exit Vehicle"
   - System calculates fee and frees the slot

3. **Monitor Status**:
   - View real-time parking lot map
   - Search vehicles by license plate
   - Track total revenue

### CLI Interface
Follow the menu prompts to:
- Park vehicles with type and license plate
- Exit vehicles using ticket ID
- View current parking status
- Generate revenue reports
- Switch pricing strategies

## 🔧 API Endpoints

The REST API provides programmatic access:

- `GET /api/status` - Get parking lot status
- `POST /api/park` - Park a vehicle
- `POST /api/unpark` - Exit a vehicle

## 📊 Sample Output

```
=== Smart Parking System ===

1. Park Vehicle
2. Exit Vehicle
3. View Status
4. Revenue Report
5. Change Pricing Strategy
6. Exit System

Enter choice: 1
Enter vehicle type (Car/Bike/Truck): Car
Enter license plate: KA-01-AB-1234

Slot allocated: 5
Ticket ID: T-1714765921
```

## 🎨 Screenshots

### Web Dashboard
![Dashboard Screenshot](dashboard_screenshot.png)

*Modern glassmorphism design with real-time slot monitoring*

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Development Guidelines
- Follow Java naming conventions
- Add unit tests for new features
- Update documentation for API changes
- Ensure thread safety for concurrent operations

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Authors

- **ROHAN RAM MANOHAR** - *Core Development*
- **SHIVANI SHIBU** - *Frontend Design*
- **ABHIJITH P** - *System Architecture*

## 🙏 Acknowledgments

- Dr. N. Gobi - Project Faculty Advisor
- Oracle Java Documentation
- Font Awesome for icons
- Modern CSS design inspiration

---

**Built with ❤️ using Java OOP principles**</content>
<parameter name="filePath">d:\00\JAIN\Java\ACT 2\README.md
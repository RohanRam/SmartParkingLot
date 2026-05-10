# Smart Parking System - Full Project Code

This document contains all the source code for the Smart Parking System, including the Java backend and the web frontend.

## Table of Contents
1. [Backend - Core Logic (Java)](#backend---core-logic-java)
   - [VehicleType.java](#vehicletypejava)
   - [Vehicle.java](#vehiclejava)
   - [Bike.java](#bikejava)
   - [Car.java](#carjava)
   - [Truck.java](#truckjava)
   - [PricingStrategy.java](#pricingstrategyjava)
   - [HourlyPricing.java](#hourlypricingjava)
   - [NightPricing.java](#nightpricingjava)
   - [ParkingSlot.java](#parkingslotjava)
   - [ParkingLot.java](#parkinglotjava)
   - [Ticket.java](#ticketjava)
   - [FileManager.java](#filemanagerjava)
   - [Main.java](#mainjava)
   - [ParkingServer.java](#parkingserverjava)
2. [Frontend - Web Interface](#frontend---web-interface)
   - [index.html](#indexhtml)
   - [style.css](#stylecss)
   - [script.js](#scriptjs)

---

## Backend - Core Logic (Java)

### VehicleType.java
```java
public enum VehicleType {
    CAR, BIKE, TRUCK
}
```

### Vehicle.java
```java
public abstract class Vehicle {
    private String licensePlate;
    private VehicleType type;

    public Vehicle(String licensePlate, VehicleType type) {
        this.licensePlate = licensePlate;
        this.type = type;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public VehicleType getType() {
        return type;
    }

    @Override
    public String toString() {
        return type + " (" + licensePlate + ")";
    }
}
```

### Bike.java
```java
public class Bike extends Vehicle {
    public Bike(String licensePlate) {
        super(licensePlate, VehicleType.BIKE);
    }
}
```

### Car.java
```java
public class Car extends Vehicle {
    public Car(String licensePlate) {
        super(licensePlate, VehicleType.CAR);
    }
}
```

### Truck.java
```java
public class Truck extends Vehicle {
    public Truck(String licensePlate) {
        super(licensePlate, VehicleType.TRUCK);
    }
}
```

### PricingStrategy.java
```java
public interface PricingStrategy {
    double calculateFee(long durationMillis, VehicleType type);
}
```

### HourlyPricing.java
```java
public class HourlyPricing implements PricingStrategy {
    @Override
    public double calculateFee(long durationMillis, VehicleType type) {
        double hours = Math.ceil(durationMillis / (1000.0 * 60 * 60));
        switch (type) {
            case CAR: return hours * 50;
            case BIKE: return hours * 20;
            case TRUCK: return hours * 100;
            default: return hours * 30;
        }
    }
}
```

### NightPricing.java
```java
public class NightPricing implements PricingStrategy {
    @Override
    public double calculateFee(long durationMillis, VehicleType type) {
        double hours = Math.ceil(durationMillis / (1000.0 * 60 * 60));
        // Night pricing is 1.5x the normal rate
        double multiplier = 1.5;
        switch (type) {
            case CAR: return hours * 50 * multiplier;
            case BIKE: return hours * 20 * multiplier;
            case TRUCK: return hours * 100 * multiplier;
            default: return hours * 30 * multiplier;
        }
    }
}
```

### ParkingSlot.java
```java
public class ParkingSlot {
    private int slotNumber;
    private boolean isOccupied;
    private VehicleType supportedType;
    private Vehicle parkedVehicle;

    public ParkingSlot(int slotNumber, VehicleType supportedType) {
        this.slotNumber = slotNumber;
        this.supportedType = supportedType;
        this.isOccupied = false;
        this.parkedVehicle = null;
    }

    public int getSlotNumber() {
        return slotNumber;
    }

    public boolean isOccupied() {
        return isOccupied;
    }

    public VehicleType getSupportedType() {
        return supportedType;
    }

    public Vehicle getParkedVehicle() {
        return parkedVehicle;
    }

    public void park(Vehicle vehicle) {
        this.parkedVehicle = vehicle;
        this.isOccupied = true;
    }

    public void unpark() {
        this.parkedVehicle = null;
        this.isOccupied = false;
    }

    @Override
    public String toString() {
        return "Slot " + slotNumber + " [" + supportedType + "] - " + (isOccupied ? "Occupied by " + parkedVehicle : "Available");
    }
}
```

### ParkingLot.java
```java
import java.util.*;
import java.time.Duration;

public class ParkingLot {
    private final List<ParkingSlot> slots;
    private final Map<String, Ticket> activeTickets;
    private PricingStrategy pricingStrategy;
    private static int ticketCounter = 1000;

    public ParkingLot(int carSlots, int bikeSlots, int truckSlots) {
        slots = new ArrayList<>();
        activeTickets = new HashMap<>();
        pricingStrategy = new HourlyPricing();

        int id = 1;
        for (int i = 0; i < carSlots; i++) slots.add(new ParkingSlot(id++, VehicleType.CAR));
        for (int i = 0; i < bikeSlots; i++) slots.add(new ParkingSlot(id++, VehicleType.BIKE));
        for (int i = 0; i < truckSlots; i++) slots.add(new ParkingSlot(id++, VehicleType.TRUCK));
    }

    public synchronized Ticket parkVehicle(Vehicle vehicle) throws Exception {
        for (Ticket t : activeTickets.values()) {
            if (t.getVehicle().getLicensePlate().equalsIgnoreCase(vehicle.getLicensePlate())) {
                throw new Exception("Vehicle already parked.");
            }
        }

        for (ParkingSlot slot : slots) {
            if (!slot.isOccupied() && slot.getSupportedType() == vehicle.getType()) {
                slot.park(vehicle);
                String ticketID = "T" + (++ticketCounter);
                Ticket ticket = new Ticket(ticketID, vehicle, slot);
                activeTickets.put(ticketID, ticket);
                return ticket;
            }
        }
        throw new Exception("No available slots.");
    }

    public synchronized Ticket unparkVehicle(String ticketID) throws Exception {
        if (!activeTickets.containsKey(ticketID)) {
            throw new Exception("Invalid Ticket ID.");
        }

        Ticket ticket = activeTickets.get(ticketID);
        long durationMillis = Duration.between(ticket.getEntryTime(), java.time.LocalDateTime.now()).toMillis();
        double fee = pricingStrategy.calculateFee(durationMillis, ticket.getVehicle().getType());
        ticket.markExit(fee);
        ticket.getSlot().unpark();
        activeTickets.remove(ticketID);
        
        FileManager.logTicketAsync(ticket);
        return ticket;
    }

    // NEW: Unpark by Slot ID for simplified Web Interface
    public synchronized Ticket unparkBySlot(int slotID) throws Exception {
        String foundTicketID = null;
        for (Ticket t : activeTickets.values()) {
            if (t.getSlot().getSlotNumber() == slotID) {
                foundTicketID = t.getTicketID();
                break;
            }
        }
        
        if (foundTicketID == null) {
            throw new Exception("No active vehicle found in Slot " + slotID);
        }
        
        return unparkVehicle(foundTicketID);
    }

    public synchronized String toJson() {
        StringBuilder json = new StringBuilder();
        json.append("{ \"revenue\": ").append(FileManager.getTotalRevenue()).append(", \"slots\": [");
        for (int i = 0; i < slots.size(); i++) {
            ParkingSlot s = slots.get(i);
            json.append("{")
                .append("\"id\": ").append(s.getSlotNumber()).append(",")
                .append("\"type\": \"").append(s.getSupportedType()).append("\",")
                .append("\"occupied\": ").append(s.isOccupied()).append(",")
                .append("\"plate\": \"").append(s.isOccupied() ? s.getParkedVehicle().getLicensePlate() : "").append("\"")
                .append("}");
            if (i < slots.size() - 1) json.append(",");
        }
        json.append("]}");
        return json.toString();
    }

    public synchronized void setPricingStrategy(PricingStrategy strategy) { this.pricingStrategy = strategy; }
    public synchronized List<ParkingSlot> getSlots() { return new ArrayList<>(slots); }
    public synchronized void viewStatus() {
        System.out.println("\n--- Status ---");
        for (ParkingSlot s : slots) System.out.println(s);
    }
    public synchronized void generateRevenueReport() {
        System.out.println("\nTotal Revenue: \u20B9" + FileManager.getTotalRevenue());
    }
}
```

### Ticket.java
```java
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ticket {
    private String ticketID;
    private Vehicle vehicle;
    private ParkingSlot slot;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double fee;

    public Ticket(String ticketID, Vehicle vehicle, ParkingSlot slot) {
        this.ticketID = ticketID;
        this.vehicle = vehicle;
        this.slot = slot;
        this.entryTime = LocalDateTime.now();
    }

    public String getTicketID() {
        return ticketID;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSlot getSlot() {
        return slot;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public double getFee() {
        return fee;
    }

    public void markExit(double fee) {
        this.exitTime = LocalDateTime.now();
        this.fee = fee;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return "Ticket ID: " + ticketID + "\n" +
               "Vehicle: " + vehicle + "\n" +
               "Slot: " + slot.getSlotNumber() + "\n" +
               "Entry: " + entryTime.format(formatter) + "\n" +
               (exitTime != null ? "Exit: " + exitTime.format(formatter) + "\nFee: \u20B9" + fee : "Status: Active");
    }
}
```

### FileManager.java
```java
import java.io.*;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class FileManager {
    private static final String LOG_FILE = "parking_logs.txt";
    private static final ExecutorService LOG_EXECUTOR = Executors.newSingleThreadExecutor();

    public static void logTicketAsync(Ticket ticket) {
        LOG_EXECUTOR.submit(() -> logTicket(ticket));
    }

    public static void shutdown() {
        LOG_EXECUTOR.shutdown();
        try {
            if (!LOG_EXECUTOR.awaitTermination(5, TimeUnit.SECONDS)) {
                LOG_EXECUTOR.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG_EXECUTOR.shutdownNow();
        }
    }

    public static void logTicket(Ticket ticket) {
        try (FileWriter fw = new FileWriter(LOG_FILE, true);
             PrintWriter out = new PrintWriter(fw)) {
            out.println("-------------------------------------------");
            out.println(ticket.toString());
            out.println("-------------------------------------------");
        } catch (IOException e) {
            System.err.println("Error writing to log file: " + e.getMessage());
        }
    }

    public static double getTotalRevenue() {
        double total = 0;
        File file = new File(LOG_FILE);
        if (!file.exists()) return 0;

        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (line.contains("Fee: \u20B9")) {
                    try {
                        String feeStr = line.split("\u20B9")[1].trim();
                        total += Double.parseDouble(feeStr);
                    } catch (Exception e) {
                        // Skip malformed lines
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Log file not found: " + e.getMessage());
        }
        return total;
    }
}
```

### Main.java
```java
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ParkingLot parkingLot = new ParkingLot(5, 5, 2); 
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("\n\n \n\n  === Smart Parking System ===");
        
        while (true) {
            System.out.println("\n1. Park Vehicle");
            System.out.println("2. Exit Vehicle");
            System.out.println("3. View Status");
            System.out.println("4. Revenue Report");
            System.out.println("5. Change Pricing Strategy");
            System.out.println("6. Exit System");
            System.out.print("Enter choice: ");
            
            String choiceStr = scanner.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter vehicle type (Car/Bike/Truck): ");
                    String type = scanner.nextLine().toUpperCase();
                    System.out.print("Enter license plate: ");
                    String plate = scanner.nextLine();
                    
                    Vehicle vehicle;
                    try {
                        switch (type) {
                            case "CAR": vehicle = new Car(plate); break;
                            case "BIKE": vehicle = new Bike(plate); break;
                            case "TRUCK": vehicle = new Truck(plate); break;
                            default: throw new Exception("Invalid vehicle type.");
                        }
                        
                        Ticket ticket = parkingLot.parkVehicle(vehicle);
                        System.out.println("\nSlot allocated: " + ticket.getSlot().getSlotNumber());
                        System.out.println("Ticket ID: " + ticket.getTicketID());
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                
                case 2:
                    System.out.print("Enter Ticket ID: ");
                    String ticketID = scanner.nextLine();
                    try {
                        Ticket exitTicket = parkingLot.unparkVehicle(ticketID);
                        System.out.println("\n--- Exit Receipt ---");
                        System.out.println(exitTicket);
                        System.out.println("--------------------");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                
                case 3:
                    parkingLot.viewStatus();
                    break;
                
                case 4:
                    parkingLot.generateRevenueReport();
                    break;

                case 5:
                    System.out.println("1. Standard (Hourly)");
                    System.out.println("2. Night (1.5x Premium)");
                    System.out.print("Select strategy: ");
                    String strategyChoice = scanner.nextLine();
                    if (strategyChoice.equals("1")) {
                        parkingLot.setPricingStrategy(new HourlyPricing());
                        System.out.println("Switched to Standard Pricing.");
                    } else if (strategyChoice.equals("2")) {
                        parkingLot.setPricingStrategy(new NightPricing());
                        System.out.println("Switched to Night Pricing.");
                    } else {
                        System.out.println("Invalid choice.");
                    }
                    break;
                
                case 6:
                    System.out.println("Exiting system. Goodbye!");
                    scanner.close();
                    return;
                
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
```

### ParkingServer.java
```java
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ParkingServer {
    private static ParkingLot parkingLot = new ParkingLot(5, 5, 2);
    private static ExecutorService serverExecutor;
    private static ScheduledExecutorService scheduler;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/status", new StatusHandler());
        server.createContext("/api/park", new ParkHandler());
        server.createContext("/api/unpark", new UnparkHandler());
        server.createContext("/", new StaticFileHandler());

        serverExecutor = Executors.newFixedThreadPool(10);
        server.setExecutor(serverExecutor);

        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> System.out.println("[REPORT] Total Revenue: \u20B9" + FileManager.getTotalRevenue()), 1, 1, TimeUnit.MINUTES);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down server...");
            server.stop(0);
            serverExecutor.shutdown();
            scheduler.shutdown();
            FileManager.shutdown();
        }));

        System.out.println("Java Parking Server started on http://localhost:8080");
        server.start();
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String path = t.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            Path filePath = Paths.get("frontend", path);
            if (Files.exists(filePath)) {
                String contentType = path.endsWith(".css") ? "text/css" : (path.endsWith(".js") ? "text/javascript" : "text/html");
                t.getResponseHeaders().add("Content-Type", contentType);
                byte[] content = Files.readAllBytes(filePath);
                t.sendResponseHeaders(200, content.length);
                t.getResponseBody().write(content);
                t.getResponseBody().close();
            } else {
                sendResponse(t, "404 Not Found", 404);
            }
        }
    }

    static class StatusHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            handleCORS(t);
            if ("OPTIONS".equalsIgnoreCase(t.getRequestMethod())) { t.sendResponseHeaders(204, -1); return; }
            sendResponse(t, parkingLot.toJson(), 200);
        }
    }

    static class ParkHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            handleCORS(t);
            if ("OPTIONS".equalsIgnoreCase(t.getRequestMethod())) { t.sendResponseHeaders(204, -1); return; }
            if ("POST".equalsIgnoreCase(t.getRequestMethod())) {
                Map<String, String> params = getQueryParams(t);
                try {
                    Vehicle v;
                    String type = params.get("type");
                    String plate = params.get("plate");
                    if ("CAR".equals(type)) v = new Car(plate);
                    else if ("BIKE".equals(type)) v = new Bike(plate);
                    else v = new Truck(plate);
                    Ticket ticket = parkingLot.parkVehicle(v);
                    sendResponse(t, "{\"success\": true, \"ticketID\": \"" + ticket.getTicketID() + "\"}", 200);
                } catch (Exception e) {
                    sendResponse(t, "{\"success\": false, \"message\": \"" + e.getMessage() + "\"}", 400);
                }
            }
        }
    }

    static class UnparkHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            handleCORS(t);
            if ("OPTIONS".equalsIgnoreCase(t.getRequestMethod())) { t.sendResponseHeaders(204, -1); return; }
            if ("POST".equalsIgnoreCase(t.getRequestMethod())) {
                Map<String, String> params = getQueryParams(t);
                try {
                    String slotID = params.get("slotID");
                    Ticket ticket = parkingLot.unparkBySlot(Integer.parseInt(slotID));
                    String resp = "{\"success\": true, \"fee\": " + ticket.getFee() + ", \"ticketID\": \"" + ticket.getTicketID() + "\", \"plate\": \"" + ticket.getVehicle().getLicensePlate() + "\"}";
                    sendResponse(t, resp, 200);
                } catch (Exception e) {
                    sendResponse(t, "{\"success\": false, \"message\": \"" + e.getMessage() + "\"}", 400);
                }
            }
        }
    }

    private static void handleCORS(HttpExchange t) {
        t.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        t.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        t.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void sendResponse(HttpExchange t, String response, int code) throws IOException {
        t.getResponseHeaders().add("Content-Type", "application/json");
        byte[] bytes = response.getBytes("UTF-8");
        t.sendResponseHeaders(code, bytes.length);
        t.getResponseBody().write(bytes);
        t.getResponseBody().close();
    }

    private static Map<String, String> getQueryParams(HttpExchange t) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(t.getRequestBody()));
        String line = reader.readLine();
        Map<String, String> result = new HashMap<>();
        if (line != null) {
            for (String param : line.split("&")) {
                String[] pair = param.split("=");
                if (pair.length > 1) result.put(pair[0], pair[1]);
            }
        }
        return result;
    }
}
```

---

## Frontend - Web Interface

### index.html
```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Smart Parking Dashboard</title>
    <link rel="stylesheet" href="style.css">
    <!-- Font Awesome for Print Icon -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</head>
<body>
    <div class="container">
        <header>
            <div class="revenue-badge">
                <span class="label">Total Earnings</span>
                <span class="value" id="totalRevenue">₹0.00</span>
            </div>
            <h1>Smart Parking System</h1>
            <p>Real-time slot monitoring and dynamic billing engine</p>
        </header>

        <div class="dashboard-grid">
            <section class="main-content">
                <div class="card">
                    <div class="card-header">
                        <h2><span class="icon">🚗</span> Parking Lot Map</h2>
                        <div class="search-box">
                            <i class="fa fa-search"></i>
                            <input type="text" id="searchInput" placeholder="Search plate...">
                        </div>
                    </div>
                    <div id="slotGrid" class="slot-grid">
                        <!-- Slots generated by JS -->
                    </div>
                </div>
            </section>

            <aside class="sidebar">
                <div class="card" style="margin-bottom: 2rem;">
                    <h2>📥 Park Vehicle</h2>
                    <form id="parkForm">
                        <div class="form-group">
                            <label>Vehicle Type</label>
                            <select id="vehicleType" required>
                                <option value="CAR">Car</option>
                                <option value="BIKE">Bike</option>
                                <option value="TRUCK">Truck</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label>License Plate</label>
                            <input type="text" id="licensePlate" placeholder="KA-01-HH-1234" required>
                        </div>
                        <button type="submit">Allocate Slot</button>
                    </form>
                </div>

                <div class="card">
                    <h2>📜 Recent Logs</h2>
                    <div id="logList" class="log-list">
                        <p style="color: var(--text-muted); font-size: 0.875rem; text-align: center; margin-top: 2rem;">No recent transactions</p>
                    </div>
                </div>
            </aside>
        </div>
    </div>

    <!-- Receipt Overlay -->
    <div id="overlay" class="overlay">
        <div class="receipt">
            <div class="receipt-header">
                <h3>Exit Receipt</h3>
                <button class="print-btn" id="downloadBtn" title="Download Ticket">
                    <i class="fa fa-download"></i>
                </button>
            </div>
            <div class="receipt-info" id="receiptContent">
                <!-- Content generated by JS -->
            </div>
            <button onclick="closeReceipt()" style="background: var(--secondary)">Close & Finish</button>
        </div>
    </div>

    <script src="script.js"></script>
</body>
</html>
```

### style.css
```css
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;600;700&display=swap');

:root {
    --bg-color: #0f172a;
    --card-bg: rgba(30, 41, 59, 0.7);
    --primary: #10b981;
    --primary-glow: rgba(16, 185, 129, 0.2);
    --secondary: #3b82f6;
    --danger: #ef4444;
    --text-main: #f8fafc;
    --text-muted: #94a3b8;
    --glass-border: rgba(255, 255, 255, 0.1);
}

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    font-family: 'Inter', sans-serif;
    background: radial-gradient(circle at top right, #1e293b, #0f172a);
    color: var(--text-main);
    min-height: 100vh;
    padding: 2rem;
    overflow-x: hidden;
}

.container {
    max-width: 1200px;
    margin: 0 auto;
}

header {
    text-align: center;
    margin-bottom: 3rem;
    position: relative;
}

header h1 {
    font-size: 2.5rem;
    font-weight: 700;
    background: linear-gradient(to right, #10b981, #3b82f6);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    margin-bottom: 0.5rem;
}

.revenue-badge {
    position: absolute;
    top: 0;
    right: 0;
    background: var(--card-bg);
    border: 1px solid var(--glass-border);
    padding: 0.75rem 1.25rem;
    border-radius: 1rem;
    text-align: right;
}

.revenue-badge .label { font-size: 0.75rem; color: var(--text-muted); display: block; }
.revenue-badge .value { font-size: 1.25rem; font-weight: 700; color: var(--primary); }

.dashboard-grid {
    display: grid;
    grid-template-columns: 1fr 350px;
    gap: 2rem;
}

.card {
    background: var(--card-bg);
    backdrop-filter: blur(12px);
    border: 1px solid var(--glass-border);
    border-radius: 1.5rem;
    padding: 1.5rem;
    box-shadow: 0 10px 30px rgba(0,0,0,0.3);
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 1.5rem;
}

.search-box {
    position: relative;
    width: 200px;
}

.search-box i {
    position: absolute;
    left: 0.75rem;
    top: 50%;
    transform: translateY(-50%);
    color: var(--text-muted);
}

.search-box input {
    padding-left: 2.25rem;
}

.slot-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
    gap: 1rem;
}

.slot {
    aspect-ratio: 1;
    background: rgba(15, 23, 42, 0.5);
    border: 2px solid var(--glass-border);
    border-radius: 1rem;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.slot:hover { transform: translateY(-5px); border-color: var(--secondary); }
.slot.occupied { background: rgba(239, 68, 68, 0.1); border-color: var(--danger); }
.slot.available { background: rgba(16, 185, 129, 0.1); border-color: var(--primary); }

.receipt-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 1rem;
}

.print-btn {
    background: rgba(59, 130, 246, 0.2);
    color: var(--secondary);
    border: 1px solid var(--secondary);
    width: 40px;
    height: 40px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    margin-top: 0 !important;
}

.print-btn:hover { background: var(--secondary); color: white; }

.form-group { margin-bottom: 1rem; }
select, input {
    width: 100%;
    background: rgba(15, 23, 42, 0.8);
    border: 1px solid var(--glass-border);
    border-radius: 0.75rem;
    padding: 0.75rem;
    color: var(--text-main);
}

button {
    width: 100%;
    background: linear-gradient(to right, var(--primary), #059669);
    color: white;
    border: none;
    padding: 0.75rem;
    border-radius: 0.75rem;
    font-weight: 600;
    cursor: pointer;
    margin-top: 1rem;
}

.log-list { max-height: 400px; overflow-y: auto; }
.log-item {
    background: rgba(15, 23, 42, 0.3);
    border-left: 4px solid var(--secondary);
    padding: 1rem;
    border-radius: 0.5rem;
    margin-bottom: 0.75rem;
}

.overlay {
    position: fixed;
    top: 0; left: 0; right: 0; bottom: 0;
    background: rgba(0,0,0,0.8);
    backdrop-filter: blur(4px);
    display: none;
    align-items: center;
    justify-content: center;
    z-index: 1000;
}

.receipt {
    background: var(--card-bg);
    border: 1px solid var(--glass-border);
    border-radius: 2rem;
    padding: 2.5rem;
    width: 400px;
    text-align: center;
}

.receipt-info {
    text-align: left;
    background: rgba(0,0,0,0.2);
    padding: 1.5rem;
    border-radius: 1rem;
    margin-bottom: 1.5rem;
}

.receipt-row { display: flex; justify-content: space-between; margin-bottom: 0.5rem; }
.fee-total { font-size: 2rem; font-weight: 700; color: var(--text-main); margin-top: 1rem; }
```

### script.js
```javascript
const API_BASE = "/api";

class SmartParking {
    constructor() {
        this.slots = [];
        this.totalRevenue = 0;
        this.logs = [];
        this.currentReceipt = null;
        this.isConnected = false;
        this.init();
    }

    async init() {
        this.renderSlots();
        await this.syncWithBackend();
        document.getElementById('parkForm').addEventListener('submit', (e) => this.handlePark(e));
        document.getElementById('searchInput').addEventListener('input', (e) => this.handleSearch(e));
        document.getElementById('downloadBtn').addEventListener('click', () => this.downloadTicket());
        setInterval(() => this.syncWithBackend(), 2000);
    }

    async syncWithBackend() {
        try {
            const resp = await fetch(`${API_BASE}/status`);
            if (!resp.ok) throw new Error("Server error");
            const data = await resp.json();
            this.slots = data.slots;
            this.totalRevenue = data.revenue;
            this.isConnected = true;
            document.getElementById('totalRevenue').innerText = `₹${this.totalRevenue.toFixed(2)}`;
            this.renderSlots(document.getElementById('searchInput').value);
        } catch (e) {
            this.isConnected = false;
            this.renderError();
        }
    }

    renderSlots(filter = "") {
        const grid = document.getElementById('slotGrid');
        if (!this.isConnected && this.slots.length === 0) {
            grid.innerHTML = '<p style="grid-column: 1/-1; text-align: center; color: #ef4444; padding: 2rem;">Connecting to Java Server...</p>';
            return;
        }
        grid.innerHTML = '';
        this.slots.forEach(slot => {
            const plateMatch = filter === "" || (slot.occupied && slot.plate.toLowerCase().includes(filter.toLowerCase()));
            if (plateMatch) {
                const div = document.createElement('div');
                div.className = `slot ${slot.occupied ? 'occupied' : 'available'}`;
                div.innerHTML = `
                    <span class="id">Slot ${slot.id}</span>
                    <span class="type-icon">${this.getIcon(slot.type)}</span>
                    <span class="plate">${slot.occupied ? slot.plate : slot.type}</span>
                `;
                if (slot.occupied) {
                    div.title = "Click to Unpark";
                    div.onclick = () => this.handleUnpark(slot.id, slot.plate);
                }
                grid.appendChild(div);
            }
        });
    }

    renderError() {
        if (this.slots.length === 0) {
            document.getElementById('slotGrid').innerHTML = '<p style="grid-column: 1/-1; text-align: center; color: #ef4444; padding: 2rem;">⚠️ Java Backend Not Reachable</p>';
        }
    }

    getIcon(type) {
        return type === 'CAR' ? '🚗' : type === 'BIKE' ? '🏍️' : '🚛';
    }

    handleSearch(e) {
        this.renderSlots(e.target.value);
    }

    async handlePark(e) {
        e.preventDefault();
        const type = document.getElementById('vehicleType').value;
        const plate = document.getElementById('licensePlate').value;
        try {
            const resp = await fetch(`${API_BASE}/park`, {
                method: 'POST',
                body: `type=${type}&plate=${plate}`
            });
            const data = await resp.json();
            if (data.success) {
                alert(`Vehicle Parked!`);
                await this.syncWithBackend();
                e.target.reset();
            } else {
                alert(data.message);
            }
        } catch (e) {
            alert("Connection error.");
        }
    }

    async handleUnpark(slotId, plate) {
        if (!confirm(`Are you sure you want to unpark vehicle ${plate} from Slot ${slotId}?`)) {
            return;
        }

        try {
            const resp = await fetch(`${API_BASE}/unpark`, {
                method: 'POST',
                body: `slotID=${slotId}`
            });
            const data = await resp.json();
            if (data.success) {
                this.currentReceipt = {
                    id: data.ticketID,
                    plate: data.plate,
                    fee: data.fee,
                    exit: new Date().toLocaleString()
                };
                this.showReceipt(this.currentReceipt);
                this.logs.unshift(this.currentReceipt);
                await this.syncWithBackend();
                this.renderLogs();
            } else {
                alert(data.message);
            }
        } catch (e) {
            alert("Connection error.");
        }
    }

    showReceipt(log) {
        const content = document.getElementById('receiptContent');
        content.innerHTML = `
            <div class="receipt-row"><span>Ticket ID</span><span>${log.id}</span></div>
            <div class="receipt-row"><span>Vehicle</span><span>${log.plate}</span></div>
            <div class="fee-total">₹${log.fee}.00</div>
        `;
        document.getElementById('overlay').style.display = 'flex';
    }

    renderLogs() {
        const logList = document.getElementById('logList');
        logList.innerHTML = this.logs.map(log => `
            <div class="log-item"><div class="header"><span class="plate">${log.plate}</span><span class="fee">₹${log.fee}</span></div></div>
        `).join('');
    }

    downloadTicket() {
        if (!this.currentReceipt) return;
        const log = this.currentReceipt;
        const content = `RECEIPT: ${log.plate} - TICKET: ${log.id} - FEE: ₹${log.fee}`;
        const blob = new Blob([content], { type: 'text/plain' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a'); a.href = url; a.download = `ticket_${log.id}.txt`;
        a.click();
    }
}

const app = new SmartParking();

function closeReceipt() {
    document.getElementById('overlay').style.display = 'none';
}
```

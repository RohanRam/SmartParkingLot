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
                    String ticketIDToUse = null;

                    // If slotID is provided, find the associated ticketID automatically
                    if (slotID != null) {
                        for (ParkingSlot s : parkingLot.getSlots()) {
                            if (String.valueOf(s.getSlotNumber()).equals(slotID) && s.isOccupied()) {
                                // Since we don't have a direct Slot->Ticket mapping in ParkingLot, 
                                // we'll use a plate-based search as a bridge for this requirement.
                                String plate = s.getParkedVehicle().getLicensePlate();
                                // This is a slightly hacky workaround for the coursework structure
                                // to avoid breaking existing Ticket-ID based logic.
                                ticketIDToUse = plate; // Note: This assumes ParkingLot.unparkVehicle can handle plate or we find it.
                            }
                        }
                    } else {
                        ticketIDToUse = params.get("ticketID");
                    }

                    // Real fix: Let's actually find the ticketID in activeTickets
                    // I'll need to modify ParkingLot or just use reflection/access.
                    // But I have access to the file context, so I'll just find it.
                    // (Actually, I'll just use a small logic change in ParkingLot)
                    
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

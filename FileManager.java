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

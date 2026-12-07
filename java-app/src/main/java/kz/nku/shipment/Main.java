package kz.nku.shipment;

import kz.nku.shipment.config.AppConfig;
import kz.nku.shipment.model.Shipment;
import kz.nku.shipment.model.ShipmentStatus;
import kz.nku.shipment.repository.RepositoryFactory;
import kz.nku.shipment.repository.ShipmentRepository;
import kz.nku.shipment.service.ShipmentService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Console client. Talks only to ShipmentService, never to a database directly.
 */
public class Main {

    private static final Scanner in = new Scanner(System.in);
    private static ShipmentService service;

    public static void main(String[] args) {
        AppConfig config = new AppConfig();
        service = new ShipmentService(chooseRepository(config));

        System.out.println("Connected to " + service.storageName());
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> listAll();
                    case "2" -> showOne();
                    case "3" -> create();
                    case "4" -> update();
                    case "5" -> changeStatus();
                    case "6" -> delete();
                    case "7" -> service = new ShipmentService(chooseRepository(config));
                    case "0" -> running = false;
                    default -> System.out.println("Unknown option");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Bye!");
    }

    /** The only place where the storage is picked. The service code stays the same. */
    private static ShipmentRepository chooseRepository(AppConfig config) {
        String defaultType = config.get("db.type");
        System.out.print("Storage [postgres/mongo] (Enter = " + defaultType + "): ");
        String type = in.nextLine().trim();
        ShipmentRepository repo = RepositoryFactory.create(type.isEmpty() ? defaultType : type, config);
        System.out.println("Using " + repo.storageName() + " repository");
        return repo;
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("===== Shipments [" + service.storageName() + "] =====");
        System.out.println("1. List all shipments");
        System.out.println("2. Find shipment by id");
        System.out.println("3. Create shipment");
        System.out.println("4. Update shipment");
        System.out.println("5. Change status");
        System.out.println("6. Delete shipment");
        System.out.println("7. Switch database");
        System.out.println("0. Exit");
        System.out.print("> ");
    }

    private static void listAll() {
        List<Shipment> all = service.getAll();
        if (all.isEmpty()) {
            System.out.println("No shipments yet.");
        }
        all.forEach(System.out::println);
    }

    private static void showOne() {
        System.out.println(service.getById(readLong("Id: ")));
    }

    private static void create() {
        Shipment s = new Shipment();
        fillFields(s, null);
        System.out.println("Created: " + service.create(s));
    }

    private static void update() {
        Shipment existing = service.getById(readLong("Id to update: "));
        System.out.println("Current: " + existing);
        System.out.println("(press Enter to keep the current value)");
        fillFields(existing, existing);
        System.out.println("Updated: " + service.update(existing));
    }

    private static void changeStatus() {
        long id = readLong("Id: ");
        ShipmentStatus status = readStatus(null);
        System.out.println("Updated: " + service.changeStatus(id, status));
    }

    private static void delete() {
        long id = readLong("Id to delete: ");
        service.delete(id);
        System.out.println("Shipment #" + id + " deleted.");
    }

    /** Reads all fields. If 'current' is not null, an empty input keeps the old value. */
    private static void fillFields(Shipment s, Shipment current) {
        s.setOrderId(readLong("Order id", current == null ? null : current.getOrderId()));
        s.setTrackingNumber(readText("Tracking number", current == null ? null : current.getTrackingNumber()));
        s.setCarrier(readText("Carrier", current == null ? null : current.getCarrier()));
        s.setDestinationAddress(readText("Destination address",
                current == null ? null : current.getDestinationAddress()));
        s.setWeightKg(readDouble("Weight (kg)", current == null ? null : current.getWeightKg()));
        s.setShippingDate(readDate("Shipping date (yyyy-mm-dd)",
                current == null ? LocalDate.now() : current.getShippingDate()));
        s.setStatus(readStatus(current == null ? ShipmentStatus.PENDING : current.getStatus()));
    }

    private static String prompt(String label, Object current) {
        System.out.print(current == null ? label + ": " : label + " [" + current + "]: ");
        return in.nextLine().trim();
    }

    private static String readText(String label, String current) {
        while (true) {
            String v = prompt(label, current);
            if (!v.isEmpty()) return v;
            if (current != null) return current;
            System.out.println("Value is required");
        }
    }

    private static long readLong(String label) {
        return readLong(label.replace(": ", ""), null);
    }

    private static long readLong(String label, Long current) {
        while (true) {
            String v = prompt(label, current);
            if (v.isEmpty() && current != null) return current;
            try {
                return Long.parseLong(v);
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number");
            }
        }
    }

    private static double readDouble(String label, Double current) {
        while (true) {
            String v = prompt(label, current);
            if (v.isEmpty() && current != null) return current;
            try {
                return Double.parseDouble(v.replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Enter a number, e.g. 2.5");
            }
        }
    }

    private static LocalDate readDate(String label, LocalDate current) {
        while (true) {
            String v = prompt(label, current);
            if (v.isEmpty() && current != null) return current;
            try {
                return LocalDate.parse(v);
            } catch (DateTimeParseException e) {
                System.out.println("Use format yyyy-mm-dd");
            }
        }
    }

    private static ShipmentStatus readStatus(ShipmentStatus current) {
        String options = Arrays.toString(ShipmentStatus.values());
        while (true) {
            String v = prompt("Status " + options, current);
            if (v.isEmpty() && current != null) return current;
            try {
                return ShipmentStatus.fromString(v);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ParkingWebServer {
    private static final int TOTAL_SLOTS = 30;
    private static final ParkingManager manager = new ParkingManager(TOTAL_SLOTS);

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", ParkingWebServer::handleRequest);
        server.start();
        System.out.println("ParkEase is running at http://localhost:8080");
        System.out.println("Total parking slots: " + TOTAL_SLOTS);
    }

    private static void handleRequest(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();
        try {
            if ("POST".equalsIgnoreCase(method) && "/park".equals(path)) {
                Map<String,String> form = readForm(ex);
                String owner = clean(form.get("ownerName"));
                String number = clean(form.get("vehicleNumber")).toUpperCase();
                String type = clean(form.get("vehicleType"));
                if (owner.isEmpty() || number.isEmpty() || type.isEmpty()) {
                    page(ex, dashboard("Please complete all vehicle details.", true)); return;
                }
                if (manager.findVehicle(number) != null) {
                    page(ex, dashboard("This vehicle is already parked.", true)); return;
                }
                Vehicle vehicle = createVehicle(type, owner, number);
                if (vehicle == null) page(ex, dashboard("Please select a valid vehicle category.", true));
                else if (manager.parkVehicle(vehicle)) page(ex, dashboard("Vehicle added successfully. Allocated slot: " + manager.findSlotNumber(number), false));
                else page(ex, dashboard("Parking is full. No available slot.", true));
                return;
            }
            if ("POST".equalsIgnoreCase(method) && "/exit".equals(path)) {
                Map<String,String> form = readForm(ex);
                String number = clean(form.get("vehicleNumber")).toUpperCase();
                int hours;
                try { hours = Integer.parseInt(form.get("hours")); }
                catch (Exception e) { page(ex, exitPage("Please enter valid parking hours.")); return; }
                if (number.isEmpty() || hours < 1 || hours > 720) {
                    page(ex, exitPage("Enter a vehicle number and hours between 1 and 720.")); return;
                }
                Vehicle vehicle = manager.findVehicle(number);
                if (vehicle == null) { page(ex, exitPage("Vehicle not found. Check the registration number.")); return; }
                int slot = manager.findSlotNumber(number);
                double fee = vehicle.calculateFee(hours);
                manager.removeVehicle(number);
                String content = "<h1>Vehicle Exit Receipt</h1><p>Vehicle exit completed successfully.</p>"
                    + "<table border='1' cellpadding='10' cellspacing='0' width='100%'>"
                    + row("Owner", vehicle.getOwnerName()) + row("Vehicle number", vehicle.getVehicleNumber())
                    + row("Vehicle type", displayType(vehicle.getVehicleType())) + row("Released slot", String.valueOf(slot))
                    + row("Parking duration", hours + " hour(s)") + row("Rate per hour", money(rateFor(vehicle.getVehicleType())))
                    + row("Total parking fee", money(fee)) + "</table><p><a href='/dashboard'>Back to Dashboard</a></p>";
                page(ex, layout("Exit Receipt", content)); return;
            }
            if (!"GET".equalsIgnoreCase(method)) { send(ex, 405, layout("Method not allowed", "<h1>Method not allowed</h1>")); return; }
            if ("/".equals(path) || "/dashboard".equals(path)) page(ex, dashboard("", false));
            else if ("/vehicles".equals(path)) page(ex, vehiclesPage());
            else if ("/slots".equals(path)) page(ex, slotsPage());
            else if ("/exit".equals(path)) page(ex, exitPage(""));
            else if ("/rates".equals(path)) page(ex, ratesPage());
            else send(ex, 404, layout("Not found", "<h1>Page not found</h1><p><a href='/dashboard'>Return to Dashboard</a></p>"));
        } catch (Exception e) {
            e.printStackTrace();
            send(ex, 500, layout("Server error", "<h1>Something went wrong</h1><p>Check the Eclipse Console.</p><a href='/dashboard'>Back to Dashboard</a>"));
        }
    }

    private static Vehicle createVehicle(String type, String owner, String number) {
        if ("Car".equals(type)) return new Car(owner, number);
        if ("Bike".equals(type)) return new Bike(owner, number);
        if ("Scooter".equals(type)) return new Scooter(owner, number);
        if ("AutoRickshaw".equals(type)) return new AutoRickshaw(owner, number);
        if ("Van".equals(type)) return new Van(owner, number);
        if ("Bus".equals(type)) return new Bus(owner, number);
        if ("Truck".equals(type)) return new Truck(owner, number);
        return null;
    }

    private static String dashboard(String message, boolean error) {
        String notice = message.isEmpty() ? "" : "<p><b>" + (error ? "Error: " : "Success: ") + esc(message) + "</b></p>";
        String content = "<h1>Parking Management Dashboard</h1><p>Manage vehicle entry, parking availability and vehicle exits.</p>" + notice
            + "<table border='1' cellpadding='12' cellspacing='0' width='100%'><tr><th>Total Slots</th><th>Available Slots</th><th>Occupied Slots</th></tr><tr align='center'><td><h2>" + TOTAL_SLOTS + "</h2></td><td><h2>" + manager.getAvailableCount() + "</h2></td><td><h2>" + manager.getOccupiedCount() + "</h2></td></tr></table>"
            + "<h2>Add Vehicle</h2><form method='post' action='/park'><p>Owner Name<br><input name='ownerName' type='text' maxlength='60' required></p>"
            + "<p>Vehicle Registration Number<br><input name='vehicleNumber' type='text' maxlength='20' required></p><p>Vehicle Category<br><select name='vehicleType' required>"
            + "<option value=''>Select category</option><option value='Car'>Car</option><option value='Bike'>Bike</option><option value='Scooter'>Scooter</option><option value='AutoRickshaw'>Auto Rickshaw</option><option value='Van'>Van</option><option value='Bus'>Bus</option><option value='Truck'>Truck</option></select></p>"
            + "<p><button type='submit'>Add Vehicle and Allocate Slot</button></p></form><hr><h2>Parking Operations</h2><ul>"
            + "<li><a href='/vehicles'>View Parked Vehicles</a></li><li><a href='/slots'>View Parking Slots</a></li><li><a href='/exit'>Vehicle Exit and Fee Calculation</a></li><li><a href='/rates'>View Parking Rates</a></li></ul>"
            + "<p><small>Vehicle records are stored in memory and clear when the server is restarted.</small></p>";
        return layout("Dashboard", content);
    }

    private static String vehiclesPage() {
        StringBuilder rows = new StringBuilder();
        for (ParkingSlot slot : manager.getSlots()) if (!slot.isAvailable()) {
            Vehicle v = slot.getParkedVehicle();
            rows.append("<tr><td>").append(slot.getSlotNumber()).append("</td><td>").append(esc(v.getOwnerName())).append("</td><td>")
                .append(esc(v.getVehicleNumber())).append("</td><td>").append(esc(displayType(v.getVehicleType()))).append("</td></tr>");
        }
        if (rows.length() == 0) rows.append("<tr><td colspan='4'>No vehicles are currently parked.</td></tr>");
        return layout("Parked Vehicles", "<h1>Parked Vehicles</h1><table border='1' cellpadding='10' cellspacing='0' width='100%'><tr><th>Slot</th><th>Owner</th><th>Registration Number</th><th>Vehicle Category</th></tr>" + rows + "</table><p><a href='/dashboard'>Back to Dashboard</a></p>");
    }

    private static String slotsPage() {
        StringBuilder rows = new StringBuilder();
        for (ParkingSlot slot : manager.getSlots()) {
            boolean available = slot.isAvailable();
            String vehicle = available ? "-" : esc(slot.getParkedVehicle().getVehicleNumber());
            rows.append("<tr><td>").append(slot.getSlotNumber()).append("</td><td>").append(available ? "Available" : "Occupied")
                .append("</td><td>").append(vehicle).append("</td></tr>");
        }
        String content = "<h1>Parking Slots</h1><p>Total: " + TOTAL_SLOTS + " | Available: " + manager.getAvailableCount() + " | Occupied: " + manager.getOccupiedCount() + "</p>"
            + "<table border='1' cellpadding='8' cellspacing='0' width='100%'><tr><th>Slot Number</th><th>Status</th><th>Vehicle Number</th></tr>" + rows + "</table><p><a href='/dashboard'>Back to Dashboard</a></p>";
        return layout("Parking Slots", content);
    }

    private static String exitPage(String message) {
        String notice = message.isEmpty() ? "" : "<p><b>" + esc(message) + "</b></p>";
        String content = "<h1>Vehicle Exit</h1><p>Enter the vehicle registration number and parking duration.</p>" + notice
            + "<form method='post' action='/exit'><p>Vehicle Registration Number<br><input name='vehicleNumber' type='text' required></p>"
            + "<p>Parking Duration (Hours)<br><input name='hours' type='number' min='1' max='720' required></p><p><button type='submit'>Calculate Fee and Complete Exit</button></p></form><p><a href='/dashboard'>Back to Dashboard</a></p>";
        return layout("Vehicle Exit", content);
    }

    private static String ratesPage() {
        String[][] rates = {{"Car","50"},{"Bike","25"},{"Scooter","20"},{"Auto Rickshaw","35"},{"Van","60"},{"Bus","100"},{"Truck","120"}};
        StringBuilder rows = new StringBuilder();
        for (String[] r : rates) rows.append("<tr><td>").append(r[0]).append("</td><td>").append(money(Double.parseDouble(r[1]))).append("</td><td>Per hour</td></tr>");
        String content = "<h1>Parking Rates</h1><table border='1' cellpadding='10' cellspacing='0' width='100%'><tr><th>Vehicle Category</th><th>Charge</th><th>Billing Unit</th></tr>" + rows + "</table><p><a href='/dashboard'>Back to Dashboard</a></p>";
        return layout("Parking Rates", content);
    }

    private static String row(String label, String value) { return "<tr><th align='left'>" + esc(label) + "</th><td>" + esc(value) + "</td></tr>"; }
    private static String displayType(String type) { return "AutoRickshaw".equals(type) ? "Auto Rickshaw" : type; }
    private static double rateFor(String type) {
        if ("Car".equals(type)) return 50; if ("Bike".equals(type)) return 25; if ("Scooter".equals(type)) return 20;
        if ("AutoRickshaw".equals(type)) return 35; if ("Van".equals(type)) return 60; if ("Bus".equals(type)) return 100; if ("Truck".equals(type)) return 120; return 0;
    }
    private static String money(double amount) { return "Rs. " + String.format(java.util.Locale.US, "%.2f", amount); }

    private static String layout(String title, String content) {
        return "<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'><title>" + esc(title)
            + " | ParkEase</title></head><body bgcolor='#111827' text='#F9FAFB' link='#93C5FD' vlink='#C4B5FD' alink='#FDE68A'>"
            + "<table width='100%' cellpadding='12' bgcolor='#1F2937'><tr><td><h2>PARKEASE</h2><p>Parking Management System | Core Java</p></td></tr></table>"
            + "<table width='100%' cellpadding='10' bgcolor='#273449'><tr><td><a href='/dashboard'>Dashboard</a> &nbsp; | &nbsp; <a href='/vehicles'>Parked Vehicles</a> &nbsp; | &nbsp; <a href='/slots'>Parking Slots</a> &nbsp; | &nbsp; <a href='/exit'>Vehicle Exit</a> &nbsp; | &nbsp; <a href='/rates'>Fee Structure</a></td></tr></table>"
            + "<table width='92%' align='center' cellpadding='16'><tr><td>" + content + "</td></tr></table><hr><p align='center'>ParkEase Parking Management System</p></body></html>";
    }

    private static Map<String,String> readForm(HttpExchange ex) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(); byte[] buffer = new byte[1024]; int count;
        while ((count = ex.getRequestBody().read(buffer)) != -1) out.write(buffer, 0, count);
        Map<String,String> map = new HashMap<String,String>();
        String body = new String(out.toByteArray(), StandardCharsets.UTF_8);
        for (String pair : body.split("&")) { String[] p = pair.split("=", 2); map.put(URLDecoder.decode(p[0], "UTF-8"), p.length > 1 ? URLDecoder.decode(p[1], "UTF-8") : ""); }
        return map;
    }
    private static String clean(String value) { return value == null ? "" : value.trim(); }
    private static String esc(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
    private static void page(HttpExchange ex, String html) throws IOException { send(ex, 200, html); }
    private static void send(HttpExchange ex, int status, String html) throws IOException {
        byte[] data = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(status, data.length); ex.getResponseBody().write(data); ex.close();
    }
}

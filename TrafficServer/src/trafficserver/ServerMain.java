package trafficserver;

import java.io.*;
import java.net.*;
import java.sql.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

class Server implements Runnable {

    @Override
    public void run() {
        // Accept one request per run, as in the Week 12 exercise.
        try (ServerSocket ss = new ServerSocket(5555, 1,
                InetAddress.getByName("localhost"))) {
            System.out.println("Waiting for the client on port 5555...");

            try (Socket s = ss.accept();
                 DataInputStream dis = new DataInputStream(s.getInputStream());
                 DataOutputStream dos = new DataOutputStream(s.getOutputStream())) {

                String license = dis.readUTF();
                String code = dis.readUTF();
                System.out.println("License number: " + license);
                System.out.println("Violation code: " + code);

                process(license, code, dos);
                dos.flush();
                System.out.println("Reply sent to client.");
            } // Release the accepted socket and both streams.
        } catch (IOException e) {
            System.out.println("Socket error: " + e.getMessage());
        }
    }

    private void process(String license, String code, DataOutputStream dos)
            throws IOException {
        // Recheck both values even if a different client connects.
        if (!license.matches("OM[0-9]{4}")) {
            dos.writeUTF("Invalid license number.");
            return;
        }
        if (!code.matches("V[0-9]{2}")) {
            dos.writeUTF("Invalid violation code.");
            return;
        }
        try {
            search(license, code, dos);
        } catch (SQLException e) {
            // Keep the SQL details on the server.
            System.out.println("SQL error: " + e.getMessage());
            dos.writeUTF("Database unavailable. Check TrafficDB.");
        }
    }

    private void search(String license, String code, DataOutputStream dos)
            throws SQLException, IOException {

        String url = "jdbc:derby://localhost:1527/trafficDB";
        String sql1 = "SELECT * FROM Driver WHERE LicenseNo = ?";
        String sql2 = "SELECT * FROM Violation WHERE ViolationCode = ?";

        // The question marks keep input values separate from the SQL text.
        try (Connection con = DriverManager.getConnection(url, "app", "app");
             PreparedStatement ps1 = con.prepareStatement(sql1);
             PreparedStatement ps2 = con.prepareStatement(sql2)) {
            ps1.setString(1, license);
            ps2.setString(1, code);

            try (ResultSet driver = ps1.executeQuery();
                 ResultSet violation = ps2.executeQuery()) {
                // A missing row ends this request before any calculation.
                if (!driver.next()) {
                    dos.writeUTF("Driver " + license + " not found.");
                    return;
                }
                if (!violation.next()) {
                    dos.writeUTF("Violation " + code + " not found.");
                    return;
                }
                calculate(driver, violation, dos);
            }
        } // Close both result sets, the statements and the connection.
    }

    // Convert the previous violation count into additional points.
    private int extraPoints(int count) {
        if (count == 0) return 0;
        if (count <= 2) return 1;
        if (count <= 4) return 2;
        return 3;
    }

    private void calculate(ResultSet driver, ResultSet violation,
            DataOutputStream dos) throws SQLException, IOException {
        int count = driver.getInt("ViolationCount");
        int base = violation.getInt("BasePoints");
        BigDecimal fine = violation.getBigDecimal("BaseFine");
        int extra = extraPoints(count);
        int total = base + extra;

        // The total selects the rate, status and recommendation together.
        int rate;
        String status, advice;
        if (total <= 2) {
            rate = 0;
            status = "Safe";
            advice = "No Further Action Required";
        } else if (total <= 5) {
            rate = 10;
            status = "Caution";
            advice = "Mandatory Meeting for one hour counselling";
        } else if (total <= 8) {
            rate = 20;
            status = "High Risk";
            advice = "Mandatory Road Safety Training Recommended";
        } else {
            rate = 30;
            status = "Critical";
            advice = "Refer for Legal Review (One-Day Jail Detention)";
        }

        // For example, 20 becomes 0.20. Round the increase to three places.
        BigDecimal adjustment = fine.multiply(BigDecimal.valueOf(rate, 2))
                                    .setScale(3, RoundingMode.HALF_UP);
        BigDecimal finalFine = fine.add(adjustment);
        System.out.println("Base points: " + base + "  Extra points: " + extra);
        System.out.println("Total penalty points: " + total);
        System.out.println("Adjustment rate: " + rate + "%");
        System.out.println("Fine adjustment: OMR " + adjustment);
        System.out.println("Final fine amount: OMR " + finalFine);
        System.out.println("Driver safety status: " + status);

        // Read the remaining columns before confirming success.
        String name = driver.getString("DriverName");
        int age = driver.getInt("Age");
        String type = driver.getString("LicenseType");
        String description = violation.getString("Description");

        // Client.display reads the same fields in the same order.
        dos.writeUTF("OK");
        dos.writeUTF(name);
        dos.writeInt(age);
        dos.writeUTF(type);
        dos.writeInt(count);
        dos.writeUTF(description);
        dos.writeUTF(fine.toPlainString());
        dos.writeInt(base);
        dos.writeInt(extra);
        dos.writeInt(total);
        dos.writeInt(rate);
        dos.writeUTF(adjustment.toPlainString());
        dos.writeUTF(finalFine.toPlainString());
        dos.writeUTF(status);
        dos.writeUTF(advice);
    }
}

public class ServerMain {
    public static void main(String[] args) {
        // The server thread waits for the next single client.
        Server server = new Server();
        Thread t = new Thread(server);
        t.start();
    }
}

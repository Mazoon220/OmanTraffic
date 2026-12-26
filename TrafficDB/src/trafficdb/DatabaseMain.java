package trafficdb;

import java.io.File;
import java.net.*;
import java.nio.file.*;
import java.sql.*;
import java.util.Scanner;
import org.apache.derby.drda.NetworkServerControl;

public class DatabaseMain {
    public static void main(String[] args) throws Exception {
        // Keep this database inside the project and listen only on localhost.
        System.setProperty("derby.system.home", new File("data").getAbsolutePath());
        InetAddress host = InetAddress.getByName("localhost");
        try (ServerSocket check = new ServerSocket(1527, 1, host)) {
            System.out.println("Starting Java DB on port " + check.getLocalPort());
        } catch (BindException e) {
            System.out.println("Port 1527 is in use. Check the running Derby server.");
            return;
        }

        NetworkServerControl derby = new NetworkServerControl(host, 1527);
        derby.start(null);
        try {
            // Derby starts asynchronously. Wait until it answers a ping.
            for (int i = 1; i <= 100; i++) {
                try {
                    derby.ping();
                    break;
                } catch (Exception e) {
                    if (i == 100) throw e;
                    Thread.sleep(100);
                }
            }
            setup();
            System.out.println("trafficDB is ready. Run TrafficServer then TrafficClient.");
            System.out.println("Press Enter here to stop Derby when finished.");
            Scanner sc = new Scanner(System.in);
            if (sc.hasNextLine()) sc.nextLine();
        } finally {
            derby.shutdown();
        }
    }

    private static void setup() throws Exception {
        String url = "jdbc:derby://localhost:1527/trafficDB;create=true";
        System.out.println(url);
        try (Connection con = DriverManager.getConnection(url, "app", "app");
             Statement st = con.createStatement()) {

            // Only run the script on the first start. Keep existing data.
            boolean driver = exists(con, "DRIVER");
            boolean violation = exists(con, "VIOLATION");
            if (!driver && !violation) {
                String script = Files.readString(Paths.get("traffic.sql"));
                script = script.replaceAll("(?m)^--.*$", "");
                // Create and populate both tables in one transaction.
                con.setAutoCommit(false);
                try {
                    for (String sql : script.split(";")) {
                        if (sql.trim().isEmpty()) continue;
                        System.out.println(sql.trim() + ";");
                        int rows = st.executeUpdate(sql);
                        if (rows > 0) System.out.println(rows + " rows inserted.");
                        else System.out.println("Table created.");
                    }
                    con.commit();
                    System.out.println("Transaction committed.");
                } catch (SQLException e) {
                    con.rollback();
                    throw e;
                }
                con.setAutoCommit(true);
            } else if (!driver || !violation) {
                throw new SQLException("Check the existing tables in trafficDB.");
            } else {
                System.out.println("Both tables already exist. Keeping existing records.");
            }

            // Verify the row counts after the transaction.
            for (String table : new String[]{"Driver", "Violation"}) {
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
                    rs.next();
                    System.out.println(table + " records: " + rs.getInt(1));
                }
            }
        }
    }

    private static boolean exists(Connection con, String name) throws SQLException {
        try (ResultSet rs = con.getMetaData().getTables(null, "APP", name,
                                                     new String[]{"TABLE"})) {
            return rs.next();
        }
    }
}

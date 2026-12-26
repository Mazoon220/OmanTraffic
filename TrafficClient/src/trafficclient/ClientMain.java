package trafficclient;

import java.io.*;
import java.net.*;
import java.util.Scanner;

class Client implements Runnable {

    @Override
    public void run() {
        // Validate both values before using the server's single request.
        try (Scanner sc = new Scanner(System.in)) {
            String license = readValue(sc, "license number", "OM[0-9]{4}", "OM1001");
            if (license == null) return;
            String code = readValue(sc, "violation code", "V[0-9]{2}", "V01");
            if (code == null) return;
            request(license, code);
        }
    }

    private String readValue(Scanner sc, String label,
            String pattern, String example) {
        while (true) {
            System.out.print("Enter " + label + ": ");
            if (!sc.hasNextLine()) return null;
            // Keep leading zeroes and accept lowercase prefixes.
            String value = sc.nextLine().trim().toUpperCase();
            if (value.matches(pattern)) return value;
            System.out.println("Invalid " + label + ". Example: " + example);
        }
    }

    private void request(String license, String code) {
        // Closing the try block releases both streams and the socket.
        try (Socket s = new Socket("localhost", 5555);
             DataOutputStream dos = new DataOutputStream(s.getOutputStream());
             DataInputStream dis = new DataInputStream(s.getInputStream())) {

            // The server reads these two strings in the same order.
            dos.writeUTF(license);
            dos.writeUTF(code);
            dos.flush();

            // An error reply consists of a single message.
            String message = dis.readUTF();
            if (!message.equals("OK")) {
                System.out.println(message);
                return;
            }

            display(dis, license, code);
        } catch (ConnectException e) {
            System.out.println("Connection failed. Run TrafficServer first.");
        } catch (IOException e) {
            System.out.println("Could not finish the request: " + e.getMessage());
        }
    }

    private void display(DataInputStream dis, String license, String code)
            throws IOException {
        // The client already knows the two keys it sent.
        System.out.println("License number: " + license);
        System.out.println("Driver name: " + dis.readUTF());
        System.out.println("Age: " + dis.readInt());
        System.out.println("License type: " + dis.readUTF());
        System.out.println("Previous violations: " + dis.readInt());
        System.out.println("Violation code: " + code);
        System.out.println("Description: " + dis.readUTF());
        System.out.println("Base fine: OMR " + dis.readUTF());

        // Read the points and rate as integers. Money keeps three decimals.
        System.out.println("Base penalty points: " + dis.readInt());
        System.out.println("Additional penalty points: " + dis.readInt());
        System.out.println("Total penalty points: " + dis.readInt());
        System.out.println("Adjustment rate: " + dis.readInt() + "%");
        System.out.println("Fine adjustment: OMR " + dis.readUTF());
        System.out.println("Final fine amount: OMR " + dis.readUTF());
        System.out.println("Driver safety status: " + dis.readUTF());
        System.out.println("Recommendation: " + dis.readUTF());
    }
}

public class ClientMain {
    public static void main(String[] args) {
        // start() schedules run() on a separate thread.
        Client c = new Client();
        Thread t = new Thread(c);
        t.start();
    }
}

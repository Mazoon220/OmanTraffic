# Oman Traffic Violation and Fine Management System

COMP 20014.1 | Advanced Programming | Fall 2026

These four Java with Ant projects use JDK 17. They were tested in Apache
NetBeans 26. The Driver and Violation records are fictional classroom examples.

## Running in NetBeans

1. Use File > Open Project to select the four project folders together.
2. Right-click TrafficDB and choose Run. Wait for "trafficDB is ready".
   Leave that output tab running until the session ends.
3. Run TrafficServer. Wait for "Waiting for the client on port 5555...".
4. Run TrafficClient. Enter a licence number and a code on separate lines
   in its Output tab. A sample pair is OM1004 and V04.
5. Repeat steps 3 and 4 for every additional request. The server closes
   after sending a single response.
6. At the end, click inside TrafficDB's Output tab and press Enter to stop Derby.

ViolationMenu is independent. Run it directly and select 1 to add, 2 to find,
3 to remove, 4 to iterate or 0 to close. It does not change the database.

## Sample cases

| Licence | Code | Total | Status | Final fine (OMR) |
| --- | --- | --- | --- | --- |
| OM1001 | V01 | 2 | Safe | 10.000 |
| OM1002 | V01 | 3 | Caution | 11.000 |
| OM1004 | V04 | 8 | High Risk | 48.000 |
| OM1006 | V04 | 9 | Critical | 52.000 |

OM9999 and V99 are missing keys. Use them separately to test the two messages.

## Database

TrafficDB starts Apache Derby Network Server on localhost port 1527.
The traffic.sql script runs only when both tables are absent. The program
keeps the database in TrafficDB/data and reuses it on later runs.
The local exercise uses the APP schema and example connection values app / app.
The example has no production authentication and is intended for localhost only.

If another Derby instance is listening on port 1527, use a single instance.
Do not start Java DB again from Services while TrafficDB is running.
The client uses only the JDK. TrafficServer has its own derbyclient.jar.
The required Apache Derby 10.14.2.0 libraries and their original license and
notice files are included in the two lib directories.

Source distribution for Derby
https://archive.apache.org/dist/db/derby/db-derby-10.14.2.0/

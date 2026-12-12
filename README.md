# E-BinGO – Waste Management System

A beginner-friendly Core Java console application for registering users and managing waste records, with a live local HTML dashboard.

## Requirements

- Java Development Kit (JDK) 11 or later

## Compile and run

From the project root, run these commands in PowerShell:

```powershell
javac -encoding UTF-8 -d out src\Main.java src\User.java src\UserManager.java src\WasteMaterial.java src\WasteManager.java src\DashboardServer.java
java -cp out Main
```

Use the console menu to register users and manage their waste records. Select **7. Dashboard** to start the local dashboard server, then open <http://127.0.0.1:8080/> in a browser. Keep the application running while using the dashboard; select **8. Exit** to stop the server and quit.

## Dashboard

The dashboard refreshes its data every three seconds from the running Java application. User and waste records are stored in memory only and are cleared when the application exits. Estimated material rates are illustrative and are not guaranteed market prices.

The project uses only Core Java and browser-native HTML, CSS, and JavaScript; it does not require external libraries or a database.

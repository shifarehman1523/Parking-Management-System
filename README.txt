PARKEASE - PARKING MANAGEMENT SYSTEM (HTML ONLY FRONTEND)

TECHNOLOGY
- Core Java backend using Java built-in HttpServer
- HTML only for frontend pages
- No CSS files, JavaScript, frameworks, external libraries or database

FUNCTIONS
- Dashboard showing total, available and occupied slots
- Add vehicle and automatically allocate a free slot
- Prevent duplicate vehicle registration numbers
- View parked vehicles
- View all 30 parking slots and their status
- Process vehicle exit, calculate hourly fee and release slot
- View hourly rates for seven vehicle categories

RATES PER HOUR
Car Rs. 50 | Bike Rs. 25 | Scooter Rs. 20 | Auto Rickshaw Rs. 35
Van Rs. 60 | Bus Rs. 100 | Truck Rs. 120

ECLIPSE SETUP
1. Extract this ZIP file.
2. In Eclipse select File > Import > General > Existing Projects into Workspace.
3. Browse to the extracted ParkingManagementSystem_Professional_HTML_Only folder.
4. Select the project and click Finish.
5. Open src/ParkingWebServer.java.
6. Right-click and select Run As > Java Application.
7. Open http://localhost:8080 in your browser.

IMPORTANT
- All Java files belong in src.
- The web folder contains only index.html.
- No CSS file is required.
- Records are stored in memory and are cleared when the server restarts.
- Exit billing uses the hours entered by the operator.
- Use a JDK with the jdk.httpserver module.

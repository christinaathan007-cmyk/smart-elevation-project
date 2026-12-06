# Center-Controller

## Code structure 
* **`CentralController.java :`** *Handles requests*
* **`Dispatcher.java :`** *Locates the best elevator*
* **`Direction.java :`** *Enums for the direction*
* **`ElevatorState.java :`** *Enums for the status of the elevator*
* **`ElevatorInfo.java :`** *Information for each elevator. Like a card for each elevator*
* **`ElevatorCommand.java :`** *Communication with the elevator's screen*
* **`SystemConfig.java:`** *Αποθηκεύει τις παραμέτρους ρύθμισης του κτιρίου(πλήθος ανελκυστήρων,ορόφων,θύρα)*
* **`CentralControlApp.java:`** *Κεντρική κλάση εκκίνησης main που αρχικοποιεί το σύστημα και ξεκινάει τον server*
*  **`RestApiServer.java:`** *HTTP server που διαχειρίζεται μέσω REST API(JSON) μεταξύ UI,ανελκυστήρων και CentralController*

## Prerequisites
* *Java Development Kit (JDK) 17 or newer*
* *JUnit*

## Compilation - Execution
* *Compilation of all files `.java` :*
```bash
javac *.java
```
* *Execution of the server:* 
```bash 
java CentralControlApp <numElevators> <numFloors> <port>
# Παράδειγμσ:
java CentralControlApp 4 10 100
```
## REST API Endpoints (`http://localhost:8080`)

*  **`POST /api/requests`** *(UI->Server)*: Υποβάλλει αίτημα επιβάτη (`{"fromFloor":0,"toFloor":5}`) και επιστρέφει τον επιλεγμένο ανελκυστήρα(`{"elevatorId":"E1"}`).
*  **`GET /api/elevators`** *(UI->Server)*: Επιστρέφει λίστα JSON με την κατάσταση όλων των ανελκυστήρων.
*  **`POST /api/elevators/status`** *(Elevator->Server)*:Ενημερώνει τη θέση και την κατάσταση και το βάρος ενός ανελκυστήρα (`{"elevatorId":"E1", "currentFloor": 4, "direction": "UP", "status": "MOVING", "weight" : 250.0}`).
*  **`GET /api/commands`** *(Elevator->Server)*: Επιστρέφει σε JSON τις εκκρεμείς εντολές(`ADD_STOP`, `OPEN_DOORS`) και αδειάζει την ουρά.



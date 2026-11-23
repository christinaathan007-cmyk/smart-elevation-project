import common.ElevatorStatus;
import common.FloorRequest;
import common.FloorResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ElevatorController {
    private String elevatorId;
    private int currentFloor;
    private List<Integer> targetFloors;
    private boolean isMoving;
    private String direction;
    private String doorstate;

    public ElevatorController(String elevatorId) {
        this.elevatorId = elevatorId;
        this.currentFloor = 0;
        this.targetFloors = new ArrayList<>();
        this.isMoving = false;
        this.direction = "IDLE";
        this.doorstate = "CLOSED";
    }
    public void addDestination(int floor) {
        if (floor < 0 || floor > 200) {
            System.out.println("[ΣΦΑΛΜΑ] Ο ΟΡΟΦΟΣ ΠΡΟΟΡΙΣΜΟΥ ΠΡΕΠΕΙ ΝΑ ΕΙΝΑΙ ΜΕΤΑΞΥ 0 ΚΑΙ 200!");
            return;
        } 
        if (!targetFloors.contains(floor) && floor != currentFloor) {
            targetFloors.add(floor);
            System.out.println("[ELEVATOR " + elevatorId + "] ΠΡΟΣΤΕΘΗΚΕ ΣΤΟΝ ΑΝΕΛΚΥΣΤΗΡΑ [" + elevatorId + "] Ο ΟΡΟΦΟΣ " + floor);
            FloorRequest request = new FloorRequest();
            request.setFromFloor(currentFloor);
            request.setToFloor(floor);
                if (!isMoving) {
                    startMovementThread();
                }
            }
         }      
    public ElevatorStatus getStatusObject() {
        ElevatorStatus status = new ElevatorStatus();
        status.setElevatorId(elevatorId);
        status.setCurrentFloor(currentFloor);
        status.setDirection(direction);
        status.setDoorState(doorstate);
        return status;
    }
    public void printStatus() {
        System.out.println("ΚΑΤΑΣΤΑΣΗ ΑΝΕΛΚΥΣΤΗΡΑ [" + elevatorId + "]");
        System.out.println("ΤΡΕΧΩΝ ΟΡΟΦΟΣ: " + currentFloor + " / 200");
        System.out.println("ΚΑΤΕΥΘΥΝΣΗ: " + direction);
        System.out.println("ΚΑΤΑΣΤΑΣΗ ΠΟΡΤΩΝ: " + doorstate);
        System.out.println("ΕΠΟΜΕΝΕΣ ΣΤΑΣΕΙΣ: " + (targetFloors.isEmpty() ? "ΚΑΜΙΑ" : targetFloors));
        System.out.println("---------------------------------------------");
    }
    
    //λογικη κινησης ανελκυστηρα, threads, αλληλεπιδραση
    private void startMovementThread() {
      Thread movementThread = new Thread(() -> {
        isMoving = true;
        while (!targetFloors.isEmpty()) {
            int nextTarget = targetFloors.get(0);
            if (currentFloor < nextTarget) {
                direction = "UP";
            } else if (currentFloor > nextTarget) {
                direction = "DOWN";
            }
            try { 
                while (currentFloor != nextTarget) {
                    if (currentFloor < nextTarget) {
                        currentFloor++;
                    } else {
                        currentFloor--;
                    }
                    doorstate = "CLOSED";
                    // printStatus(); THA EMFANISTEI META TO COMMIT
                    Thread.sleep(1000); // 1 δευτερόλεπτο ανά όροφο
                } 
                // Αφιξη στον όροφο-άνοιγμα πορτών
                direction = "IDLE";
                doorstate = "OPEN";
                 System.out.println("Elevator " + elevatorId + " has arrived at floor " + "DOORS OPEN");
                FloorResponse response = new FloorResponse();
                response.setStatus("ARRIVED AT" + currentFloor);
                Thread.sleep(1000); // Παραμονή ανοιχτών πορτών
                targetFloors.remove(0);
            } catch (InterruptedException e) {
                System.out.println("Elevator" + elevatorId + "movement interrupted");
                break;
            }
        }
        isMoving = false;
        direction = "IDLE";
        doorstate = "CLOSED";
        System.out.println("Elevator " + elevatorId + "Completed the routes, state is IDLE");
        });
        movementThread.start();
    }
    public static void main(String[] args) {
        List<ElevatorController> elevators = new ArrayList<>();
        String[] elevatorIds = {"E1", "E2", "E3", "E4", "E5", "E6", "E7", "E8", "E9", "E10"};
        for (String id : elevatorIds) {
            elevators.add(new ElevatorController(id));
        }
        if (args.length > 0) {
            System.out.println("Εκκίνηση μεμονωμένου ελέγχου για τον ανελκυστήρα" + args[0]);
        }
        System.out.println("ΣΥΣΤΗΜΑ ΠΡΟΣΟΜΟΙΩΣΗΣ 10 ΑΝΕΛΚΥΣΤΗΡΩΝ");
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("----ΚΕΝΤΡΙΚΟ ΜΕΝΟΥ----");
            System.out.println("1.Αποστολή κίνησης σε ανελκυστήρα (A-J)");
            System.out.println("2.Εμφάνιση κατάστασης ανελκυστήρα");
            System.out.println("0. Έξοδος");
            System.out.print("Επιλογή: ");
            
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.println(" ΔΙΑΛΕΞΤΕ ΑΝΕΛΚΥΣΤΗΡΑ (E1 ΕΩΣ E10): ");
                String inputId = scanner.next().toUpperCase();
                ElevatorController selectedElevator = null;
                for (ElevatorController elevator : elevators) {
                    if (el.elevatorId.equals(inputId)) {
                        selectedElevator = el;
                        break;
                    }
                }
                if   (selectedElevator == null) {
                    System.out.print("[ΣΦΑΛΜΑ] ΜΗ ΕΓΚΥΡΟ ID ΑΝΕΛΚΥΣΤΗΡΑ!");
                    continue;
                }
                System.out.print("Εισάγετε τον όροφο προορισμού (0-200): ");
                int floor = scanner.nextInt();
                selectedElevator.addDestination(floor);
            } else if (choice == 2) {
                System.out.println(" ΔΙΑΛΕΞΤΕ ΑΝΕΛΚΥΣΤΗΡΑ (E1 ΕΩΣ E10): ");
                String inputId = scanner.next().toUpperCase();
                ElevatorController selectedElevator = null;
                for (ElevatorController el : elevators) {
                    if (el.elevatorId.equals(inputId)) {
                        selectedElevator = el;
                        break;
                    }
                }
                if (selectedElevator == null) {
                    System.out.print("[ΣΦΑΛΜΑ] ΜΗ ΕΓΚΥΡΟ ID ΑΝΕΛΚΥΣΤΗΡΑ!");
                    continue;
                }
                selectedElevator.printStatus();
            } else if (choice == 0) {
                System.out.println("Έξοδος από το πρόγραμμα...");
                break;
            } else {
                System.out.println("[ΣΦΑΛΜΑ] ΜΗ ΕΓΚΥΡΗ ΕΠΙΛΟΓΗ!");
            }
            //H WHILE KLEINEI PRIN TO scanner.close(); 
     }
     scanner.close();
    }
}



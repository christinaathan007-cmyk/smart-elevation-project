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
    private double currentWeight;
    private static final double MAX_WEIGHT = 630.0; // μέγιστο βάρος σε κιλά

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
            optimizeDestinations();
            
            System.out.println("[ELEVATOR " + elevatorId + "] ΠΡΟΣΤΕΘΗΚΕ ΣΤΟΝ ΑΝΕΛΚΥΣΤΗΡΑ [" + elevatorId + "] Ο ΟΡΟΦΟΣ " + floor);
            FloorRequest request = new FloorRequest();
            request.setFromFloor(currentFloor);
            request.setToFloor(floor);
                if (!isMoving) {
                    startMovementThread();
                }
            }
         }
    public void setCurrentWeight(double weight) {
        this.currentWeight = weight;
        if (this.currentWeight > MAX_WEIGHT || this.currentWeight < 0) {
            this.doorstate = "OPEN";
            this.direction = "IDLE";
            System.out.println("[ΣΦΑΛΜΑ] ΥΠΕΡΒΑΣΗ ΜΕΓΙΣΤΟΥ ΒΑΡΟΥΣ! Ο ΑΝΕΛΚΥΣΤΗΡΑΣ ΔΕΝ ΜΠΟΡΕΙ ΝΑ ΚΙΝΗΘΕΙ.");
        }
    }     
    public ElevatorStatus getStatusObject() {
        ElevatorStatus status = new ElevatorStatus();
        status.setElevatorId(elevatorId);
        status.setCurrentFloor(currentFloor);
        status.setDirection(direction);
        status.setDoorState(doorstate);
        status.setCurrentWeight(currentWeight);
        return status;
    }
    public void printStatus() {
        System.out.println("ΚΑΤΑΣΤΑΣΗ ΑΝΕΛΚΥΣΤΗΡΑ [" + elevatorId + "]");
        System.out.println("ΤΡΕΧΩΝ ΟΡΟΦΟΣ: " + currentFloor + " / 200");
        System.out.println("ΚΑΤΕΥΘΥΝΣΗ: " + direction);
        System.out.println("ΚΑΤΑΣΤΑΣΗ ΠΟΡΤΩΝ: " + doorstate);
        System.out.println("ΤΡΕΧΩΝ ΒΑΡΟΣ: " + currentWeight + " kg / " + MAX_WEIGHT + " kg");
        System.out.println("ΕΠΟΜΕΝΕΣ ΣΤΑΣΕΙΣ: " + (targetFloors.isEmpty() ? "ΚΑΜΙΑ" : targetFloors));
        System.out.println("---------------------------------------------");
    }
    private void optimizeDestinations() {
        targetFloors.sort((a, b) ->
           Integer.compare(
             Math.abs(currentFloor - a),
             Math.abs(currentFloor - b)
           )
        );
    }
    //λογικη κινησης ανελκυστηρα, threads, αλληλεπιδραση
    private void startMovementThread() {
      Thread movementThread = new Thread(() -> {
        isMoving = true;
        while (!targetFloors.isEmpty()) {
            while (currentWeight > MAX_WEIGHT || currentWeight < 0) {
                doorstate = "OPEN";
                direction = "IDLE";
                System.out.println("[ΣΦΑΛΜΑ] ΥΠΕΡΒΑΣΗ ΜΕΓΙΣΤΟΥ ΒΑΡΟΥΣ! Ο ΑΝΕΛΚΥΣΤΗΡΑΣ ΔΕΝ ΜΠΟΡΕΙ ΝΑ ΚΙΝΗΘΕΙ.");
                try {
                    Thread.sleep(1000); // Αναμονή 1 δευτερολέπτου πριν επανέλεγχο
                } catch (InterruptedException e) {
                    System.out.println("Elevator " + elevatorId + "Η αναμονή διακόπηκε.");
                    return;
                }
            }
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
        if (currentWeight >=0 && currentWeight <= MAX_WEIGHT) {
            doorstate = "CLOSED";
        } else {
            doorstate = "OPEN";
        }
        System.out.println("Elevator " + elevatorId + "ΟΛΟΚΛΗΡΩΣΕ ΤΙΣ ΔΙΑΔΡΟΜΕΣ. ΠΟΡΤΕΣ:" + doorstate);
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
            System.out.println("1.Αποστολή κίνησης σε ανελκυστήρα (E1-E10)");
            System.out.println("2.Εμφάνιση κατάστασης ανελκυστήρα");
            System.out.println("3.Αλλαγή βάρους ανελκυστήρα");
            System.out.println("0. Έξοδος");
            System.out.print("Επιλογή: ");
            
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.println(" ΔΙΑΛΕΞΤΕ ΑΝΕΛΚΥΣΤΗΡΑ (E1 ΕΩΣ E10): ");
                String inputId = scanner.next().toUpperCase();
                ElevatorController selectedElevator = null;
                for (ElevatorController el : elevators) {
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
            } else if (choice == 3) {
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
                System.out.print("Εισάγετε το νέο βάρος του ανελκυστήρα σε κιλά: ");
                double weight = scanner.nextDouble();
                selectedElevator.setCurrentWeight(weight);
            } else if (choice == 0) {
                System.out.println("Έξοδος από το πρόγραμμα...");
                break;
            } else {
                System.out.println("[ΣΦΑΛΜΑ] ΜΗ ΕΓΚΥΡΗ ΕΠΙΛΟΓΗ!");
            }
       }
     scanner.close();
    }
}

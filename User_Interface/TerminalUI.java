package User_Interface;

import common.FloorRequest;
import common.FloorResponse;
import java.util.Scanner;
import java.util.List;
import common.ElevatorStatus;

public class TerminalUI {
    
    private static final int MIN_FLOOR = 0;
    private static final int MAX_FLOOR = 199;
    
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("ΣΦΑΛΜΑ: Δώστε όροφο εγκατάστασησ");
            System.exit(1);
            return; 
        }
        int installationFloor;
        try{
            installationFloor = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.err.println("ΣΦΑΛΜΑ: Ο όροφος εγκατάστασης πρέπει να είναι ακεραιος");
            System.exit(1);
            return;
        }
        
        if (installationFloor < MIN_FLOOR || installationFloor > MAX_FLOOR) {
            System.err.println("ΣΦΑΛΜΑ: O όροφος εγκατάστασης πρέπει να είναι μεταξύ " + MIN_FLOOR + " και " + MAX_FLOOR + ".");
            System.exit(1);
        } 
        
        runTerminal(installationFloor);
    }
    public static void runTerminal(int installationFloor) {
        Scanner scanner = new Scanner(System.in);
        ServerConnection connection = new ServerConnection();
        
        while (true) {
            System.out.print("Σε ποιον όροφο θελετε να πάτε; (ή status για κατάσταση ή exit για έξοδο):");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit")) {
                System.out.println("Τερματικός τερματικου");
                break;
            }
            if (input.equalsIgnoreCase("status")) {
                showElevatorStatus(connection);
                continue;
            }
            int destinationFloor;
            try {
                destinationFloor = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("ΛΑΘΟΣ: Παρακαλω εισάγετε εγκυρο αριθμό οροφου.");
                continue;
            }
            if (!isValidDestination(installationFloor, destinationFloor, MIN_FLOOR, MAX_FLOOR)) {
                System.out.println("ΛΑΘΟΣ: Μη έγκυρος προορισμός . Ο προορισμός πρέπει να ειναι μεταξύ " +  MIN_FLOOR + "-" + MAX_FLOOR + " και να είναι διαφορετικός του " + installationFloor + ".");
                continue;
            }
            FloorRequest request = new FloorRequest();
            request.setFromFloor(installationFloor);
            request.setToFloor(destinationFloor);

            try {
                FloorResponse response = connection.callElevator(request);
                System.out.println("Κατευθυνθείτε στον ανελκυστήρα: " + response.getSelectedElevator());

            } catch (Exception e) {
                System.out.println("Σφάλμα επικοινωνίας με τον Κεντρικό Server: " + e.getMessage());
            }
        }

        scanner.close();
    }
    private static void showElevatorStatus (ServerConnection connection) {
        try {
            List<ElevatorStatus> statuses = connection.viewStatus();
            if (statuses.isEmpty()) {
                System.out.println("Δεν βρέθηκαν δεδομένα ανελκυστήρων");
                return;
            }
            System.out.println("Κατάσταση Ανελκυστήρων");
            for (ElevatorStatus s : statuses) {
                System.out.println(
                    s.getElevatorId() + " Ορόφος : " + s.getCurrentFloor() + " Κατεύθυνση : " + s.getDirection() + " Πόρτες : " + s.getStatus() + "Βάρος : " + s.getCurrentWeight()
                );
            }
            System.out.println("--------\n");
        }catch (Exception e) {
            System.out.println("Σφάλμα ανάκτησης κατάστασης: " + e.getMessage());
        }
    }
    public static boolean isValidDestination(int currentFloor, int targetFloor, int minFloor, int maxFloor) {
        if (targetFloor < minFloor || targetFloor > maxFloor) {
            return false;
        }
        return targetFloor != currentFloor;
    }
}

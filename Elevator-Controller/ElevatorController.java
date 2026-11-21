package ElevatorController;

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
        this.currentFloor = 1;
        this.targetFloors = new ArrayList<>();
        this.isMoving = false;
        this.direction = "IDLE";
        this.doorstate = "CLOSED";
    }
    public void addDestination(int floor) {
        if (floor < 1 || floor > 100) {
            System.out.println("[ΣΦΑΛΜΑ] Ο ΟΡΟΦΟΣ ΠΡΟΟΡΙΣΜΟΥ ΠΡΕΠΕΙ ΝΑ ΕΙΝΑΙ ΜΕΤΑΞΥ 1 ΚΑΙ 100!");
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
        status.setDoorsState(doorstate);
        return status;
    }
    public void printStatus() {
        System.out.println("ΚΑΤΑΣΤΑΣΗ ΑΝΕΛΚΥΣΤΗΡΑ [" + elevatorId + "]");
        System.out.println("ΤΡΕΧΩΝ ΟΡΟΦΟΣ: " + currentFloor + " / 100");
        System.out.println("ΚΑΤΕΥΘΥΝΣΗ: " + direction);
        System.out.println("ΚΑΤΑΣΤΑΣΗ ΠΟΡΤΩΝ: " + doorstate);
        System.out.println("ΕΠΟΜΕΝΕΣ ΣΤΑΣΕΙΣ: " + (targetFloors.isEmpty() ? "ΚΑΜΙΑ" : targetFloors));
        System.out.println("---------------------------------------------");
    }
}


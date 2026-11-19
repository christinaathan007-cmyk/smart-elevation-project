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
}

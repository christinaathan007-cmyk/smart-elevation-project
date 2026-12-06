package common;

public class ElevatorStatus {
    private String elevatorId;
    private int currentFloor;
    private String direction;
    private String doorState;
    private double currentWeight;

    public String getElevatorId() {
        return elevatorId;
    }
    public void setElevatorId(String elevatorId) {
        this.elevatorId = elevatorId;
    }
    public int getCurrentFloor() {
        return currentFloor;
    }
    public void setCurrentFloor(int currentFloor) {
        this.currentFloor = currentFloor;
    }
    public String getDirection() {
        return direction;
    }
    public void setDirection(String direction) {
        this.direction = direction;
    }
    public String getDoorState() {
        return doorState;
    }
    public void setDoorState(String doorState) {
        this.doorState = doorState;
    }
    public double getCurrentWeight() {
        return currentWeight;
    }
    public void setCurrentWeight(double currentWeight) {
        this.currentWeight = currentWeight;
    }
}
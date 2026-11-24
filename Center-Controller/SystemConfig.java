
import java.util.ArrayList;

public class SystemConfig {

    //LIMITS
    public static final int MIN_ELEVATORS = 2;
    public static final int MAX_ELEVATORS = 20;
    public static final int MIN_FLOORS = 3;
    public static final int MAX_FLOORS = 200;

    //SYSTEM CONFIGS
    private int numElevators;
    private int numFloors;
    private int port;
    private int minFloor;

    //constructor 
    public SystemConfig(int numElevators, int numFloors, int port) {
        setNumElevators(numElevators);
        setNumFloors(numFloors);
        setPort(port);
        this.minFloor = 0;
    }

    //setters and getters
    //Elevators  
    public int getNumElevators() {
        return numElevators;
    }

    public void setNumElevators(int numElevators) {
        if (numElevators < MIN_ELEVATORS || numElevators > MAX_ELEVATORS) {
            throw new IllegalArgumentException("Ο αριθμός των ανελκυστήρων πρέπει να είναι μεταξύ" + "  " + MIN_ELEVATORS + " " + "και" + " " + MAX_ELEVATORS);
        }
        this.numElevators = numElevators;
    }

    //Floors
    public int getNumFloors() {
        return numFloors;
    }

    public void setNumFloors(int numFloors) {
        if (numFloors < MIN_FLOORS || numFloors > MAX_FLOORS) {
            throw new IllegalArgumentException("Ο αριθμός ορόφων πρέπει να είναι μεταξύ" + "  " + MIN_FLOORS + " " + "και" + " " + MAX_FLOORS);
        }
        this.numFloors = numFloors;
    }

    //Port
    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        if (port < 1024 || port > 65535) {
            throw new IllegalArgumentException("Η θύρα πρέπει να είναι μεταξύ 1024 και 65535");
        }
        this.port = port;
    }

    public int getMinFloor() {
        return minFloor;
    }

    public int getMaxFloor() {
        return minFloor + numFloors - 1;
    }

    //checking if the floor is valid
    public boolean isValidFloor(int floor) {
        if (floor >= minFloor && floor <= getMaxFloor()) {
            return true;
        } else {
            return false;
        }
    }

    //getting elevator ids 
    public ArrayList<String> getElevatorIds() {
        String[] letters = {"E1", "E2", "E3", "E4", "E5", "E6", "E7", "E8", "E9", "E10", "E11", "E12", "E13", "E14", "E15", "E16", "E17", "E18", "E19", "E20"};
        ArrayList<String> elevatorIds = new ArrayList<>();
        for (int i = 0; i < numElevators; i++) {
            elevatorIds.add(letters[i]);
        }
        return elevatorIds;
    }

    //toString method
    @Override
    public String toString() {
        return "SystemConfig {elevators=" + numElevators + " " + getElevatorIds() + " " + "floors=" + numFloors + " " + "port=" + port + "}";

    }

}

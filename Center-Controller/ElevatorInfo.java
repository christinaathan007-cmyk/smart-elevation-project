import java.util.ArrayList;

// information for each elevator
public class ElevatorInfo {
    private String id;
    private int currentf;
    private Direction direct;
    private ElevatorState opstatus;
    private ArrayList<Integer> stops = new ArrayList<>();
// constructor
    public ElevatorInfo(String id) {
        this.id = id;
        this.currentf = 0;
        this.direct = Direction.NO_MOVE;
        this.opstatus = ElevatorState.AVAILABLE;
    }
// these are the setters and the getters
    public String getId() {
        return id;
    }
    public int getCurrentf() {
        return currentf;
    }
    public void setCurrentf(int currentf) {
        this.currentf = currentf;
    }
    public Direction getDirect() {
        return direct;
    }
    public void setDirect(Direction direct) {
        this.direct = direct;
    }
    public ElevatorState getOpstatus() {
        return opstatus;
    }
    public void setOpstatus(ElevatorState opstatus) {
        this.opstatus = opstatus;
    }
// we add stations to the arraylist 
    public void addStation(int station) {
        boolean check = stops.contains(station);
        if (check == false) {
            stops.add(station);
        }
    }
// we remove stations from the arraylist
    public void removeStation(int station) {
        stops.remove(Integer.valueOf(station));
    }
//we return the number of stops 
    public int numberOfStops() {
        return stops.size();
    }
// we return 0 if the elevator is out of order otherwise we return 1
    public int checkOfAvailability() {
        if (opstatus == ElevatorState.OUT_OF_ORDER) {
            return 0;
        } else {
            return 1;
        }
    }
// we return a copy of the arraylist
    public ArrayList<Integer> getStops() {
        return new ArrayList<>(stops);
    }
}

import java.util.ArrayList;

public class CentralController {

    private SystemConfig setBuildFloor;
    private ArrayList<ElevatorInfo> statusElev = new ArrayList<>();
    private Dispatcher newRequest = new Dispatcher();

    public CentralController(SystemConfig setBuildFloor) {
        this.setBuildFloor = setBuildFloor;
        ArrayList<String> ids = setBuildFloor.getElevatorIds();
        for (int i = 0; i < ids.size(); i++) {
            String currentid = ids.get(i);
            ElevatorInfo elevator = new ElevatorInfo(currentid);
            this.statusElev.add(elevator);
        }
    }

    //research of elevator
    public ElevatorInfo findElevatorById(String id) {
        for (int i = 0; i < statusElev.size(); i++) {
            ElevatorInfo idCurrent = statusElev.get(i);
            if (idCurrent.getId().equals(id)) {
                return idCurrent;
            }
        }
        return null;
    }

    //customer request service
    public String handleRequest(int fromFloor, int toFloor) {
        if (setBuildFloor.isValidFloor(toFloor) == true && setBuildFloor.isValidFloor(fromFloor) == true && fromFloor != toFloor) {
            ElevatorInfo best = newRequest.selectBestElevator(statusElev, fromFloor, toFloor);
            if (best != null) {
                best.addStation(fromFloor);
                best.addStation(toFloor);
                String identity = best.getId();
                ElevatorCommand request1 = new ElevatorCommand(identity, fromFloor, "ADD_STOP");
                ElevatorCommand request2 = new ElevatorCommand(identity, toFloor, "ADD_STOP");
                System.out.println(request1);
                System.out.println(request2);
                return identity;
            }
        }
        return null;
    }

    // update the status of the elevator
    public ElevatorCommand updateElevatorStatus(String elId, int newFloor, Direction newDirect, ElevatorState newStatus, double weight) {
        ElevatorInfo findId = findElevatorById(elId);
        if (findId != null) {
            findId.setCurrentf(newFloor);
            findId.setDirect(newDirect);
            findId.setOpstatus(newStatus);
            findId.removeStation(newFloor);
            findId.setCurrentWeight(weight);
            if (findId.getOpstatus() == ElevatorState.OVERLOADED || (findId.getOpstatus() == ElevatorState.OUT_OF_ORDER && newDirect == Direction.NO_MOVE)) {
                ElevatorCommand instr = new ElevatorCommand(elId, newFloor, "OPEN_DOORS");
                findId.setDirect(Direction.NO_MOVE);
                System.out.println(instr);
                return instr;
            }
        }
        return null;
    }

    //return a new copy of the ArrayList
    public ArrayList<ElevatorInfo> getAllElevators() {
        return new ArrayList<>(statusElev);
    }
}

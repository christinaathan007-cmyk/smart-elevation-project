import java.util.ArrayList;
public class Dispatcher {
    // finals
    private static final int STOP_PENALTY = 2;
    private static final int DIRECTION_PENALTY = 5;
    // find the direction
    private Direction getRequestDirection(int fromFloor, int toFloor) {
        if (toFloor > fromFloor) {
            return Direction.UP;
        } else if (toFloor < fromFloor) {
            return Direction.DOWN;
        } else {
            return Direction.NO_MOVE;
        }
    }
    // calculate the score that will help us find the best elevator
    private int calculateScore(ElevatorInfo i, int fromFloor,Direction dirRequest) {
        int score = Math.abs(i.getCurrentf()-fromFloor) + i.numberOfStops() * STOP_PENALTY;
        if (i.getDirect() != Direction.NO_MOVE) {
            if (dirRequest != i.getDirect()) {
                score = score + DIRECTION_PENALTY;
            } else if ((dirRequest == Direction.DOWN && i.getCurrentf() < fromFloor) || (dirRequest == Direction.UP && i.getCurrentf() > fromFloor) ) {
                score = score + DIRECTION_PENALTY;
            }
        }
        return score;
    }
    // finding and returning the best elevator 
    public ElevatorInfo selectBestElevator(ArrayList<ElevatorInfo> stops, int fromFloor, int toFloor) {
        Direction dirRequest = getRequestDirection(fromFloor, toFloor);
        ElevatorInfo bestElevator = null;
        int minScore = Integer.MAX_VALUE;
        for (int a = 0 ; a < stops.size() ; a++) {
            ElevatorInfo current = stops.get(a);
            if (current.checkOfAvailability() == 0) {
                continue;
            } else {
                int score = calculateScore(current, fromFloor, dirRequest);
                if (score < minScore) {
                    minScore = score;
                    bestElevator = current;
                }
            }
        }
        return bestElevator;
    }
}
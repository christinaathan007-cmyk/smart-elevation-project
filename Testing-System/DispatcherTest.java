import java.util.ArrayList;
import java.util.Arrays;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class DispatcherTest {

    private Dispatcher dispatcher;

    @Before
    public void setUp() {
        dispatcher = new Dispatcher();
    }

    // Helper method for creating elevators
    private ElevatorInfo createElevator(
            String id,
            int currentFloor,
            Direction direction,
            ElevatorState status,
            int... stops) {

        ElevatorInfo elevator = new ElevatorInfo(id);

        elevator.setCurrentf(currentFloor);
        elevator.setDirect(direction);
        elevator.setOpstatus(status);

        for (int stop : stops) {
            elevator.addStation(stop);
        }

        return elevator;
    }

    // Helper method for creating an elevator list
    private ArrayList<ElevatorInfo> createList(
            ElevatorInfo... elevators) {

        return new ArrayList<>(Arrays.asList(elevators));
    }

    @Test
    public void testSelectsNearestElevator() {

        ElevatorInfo e1 = createElevator(
                "E1", 1, Direction.NO_MOVE, ElevatorState.AVAILABLE);

        ElevatorInfo e2 = createElevator(
                "E2", 4, Direction.NO_MOVE, ElevatorState.AVAILABLE);

        ArrayList<ElevatorInfo> elevators = createList(e1, e2);

        Assert.assertSame(
                e2,
                dispatcher.selectBestElevator(elevators, 5, 10)
        );
    }

    @Test
    public void testStopPenaltyCanChangeSelection() {

        ElevatorInfo e1 = createElevator(
                "E1", 5, Direction.NO_MOVE,
                ElevatorState.AVAILABLE, 2, 3, 4);

        ElevatorInfo e2 = createElevator(
                "E2", 8, Direction.NO_MOVE,
                ElevatorState.AVAILABLE);

        ArrayList<ElevatorInfo> elevators = createList(e1, e2);

        Assert.assertSame(
                e2,
                dispatcher.selectBestElevator(elevators, 5, 9)
        );
    }

    @Test
    public void testDirectionPenaltyForOppositeDirection() {

        ElevatorInfo e1 = createElevator(
                "E1", 5, Direction.DOWN, ElevatorState.MOVING);

        ElevatorInfo e2 = createElevator(
                "E2", 8, Direction.NO_MOVE, ElevatorState.AVAILABLE);

        ArrayList<ElevatorInfo> elevators = createList(e1, e2);

        Assert.assertSame(
                e2,
                dispatcher.selectBestElevator(elevators, 5, 9)
        );
    }

    @Test
    public void testNoPenaltyWhenMovingTowardPickupFloorGoingUp() {

        ElevatorInfo e1 = createElevator(
                "E1", 4, Direction.UP, ElevatorState.MOVING);

        ElevatorInfo e2 = createElevator(
                "E2", 5, Direction.DOWN, ElevatorState.MOVING);

        ArrayList<ElevatorInfo> elevators = createList(e1, e2);

        Assert.assertSame(
                e1,
                dispatcher.selectBestElevator(elevators, 5, 9)
        );
    }

    @Test
    public void testNoPenaltyWhenMovingTowardPickupFloorGoingDown() {

        ElevatorInfo e1 = createElevator(
                "E1", 11, Direction.DOWN, ElevatorState.MOVING);

        ElevatorInfo e2 = createElevator(
                "E2", 10, Direction.UP, ElevatorState.MOVING);

        ArrayList<ElevatorInfo> elevators = createList(e1, e2);

        Assert.assertSame(
                e1,
                dispatcher.selectBestElevator(elevators, 10, 5)
        );
    }

    @Test
    public void testPenaltyWhenElevatorHasPassedPickupFloorGoingUp() {

        ElevatorInfo e1 = createElevator(
                "E1", 6, Direction.UP, ElevatorState.MOVING);

        ElevatorInfo e2 = createElevator(
                "E2", 10, Direction.NO_MOVE, ElevatorState.AVAILABLE);

        ArrayList<ElevatorInfo> elevators = createList(e1, e2);

        Assert.assertSame(
                e2,
                dispatcher.selectBestElevator(elevators, 5, 9)
        );
    }

    @Test
    public void testPenaltyWhenElevatorHasPassedPickupFloorGoingDown() {

        ElevatorInfo e1 = createElevator(
                "E1", 9, Direction.DOWN, ElevatorState.MOVING);

        ElevatorInfo e2 = createElevator(
                "E2", 14, Direction.NO_MOVE, ElevatorState.AVAILABLE);

        ArrayList<ElevatorInfo> elevators = createList(e1, e2);

        Assert.assertSame(
                e2,
                dispatcher.selectBestElevator(elevators, 10, 5)
        );
    }

    @Test
    public void testOutOfOrderElevatorIsSkipped() {

        ElevatorInfo e1 = createElevator(
                "E1", 5, Direction.NO_MOVE, ElevatorState.OUT_OF_ORDER);

        ElevatorInfo e2 = createElevator(
                "E2", 9, Direction.NO_MOVE, ElevatorState.AVAILABLE);

        ArrayList<ElevatorInfo> elevators = createList(e1, e2);

        Assert.assertSame(
                e2,
                dispatcher.selectBestElevator(elevators, 5, 9)
        );
    }

    @Test
    public void testReturnsNullWhenAllElevatorsAreOutOfOrder() {

        ElevatorInfo e1 = createElevator(
                "E1", 5, Direction.NO_MOVE, ElevatorState.OUT_OF_ORDER);

        ElevatorInfo e2 = createElevator(
                "E2", 8, Direction.NO_MOVE, ElevatorState.OUT_OF_ORDER);

        ArrayList<ElevatorInfo> elevators = createList(e1, e2);

        Assert.assertNull(
                dispatcher.selectBestElevator(elevators, 5, 9)
        );
    }

    @Test
    public void testReturnsNullWhenElevatorListIsEmpty() {

        ArrayList<ElevatorInfo> elevators = new ArrayList<>();

        Assert.assertNull(
                dispatcher.selectBestElevator(elevators, 5, 9)
        );
    }

    @Test
    public void testFirstElevatorWinsWhenScoresAreEqual() {

        ElevatorInfo e1 = createElevator(
                "E1", 4, Direction.NO_MOVE, ElevatorState.AVAILABLE);

        ElevatorInfo e2 = createElevator(
                "E2", 6, Direction.NO_MOVE, ElevatorState.AVAILABLE);

        ArrayList<ElevatorInfo> elevators = createList(e1, e2);

        Assert.assertSame(
                e1,
                dispatcher.selectBestElevator(elevators, 5, 9)
        );
    }
}

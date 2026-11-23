import java.util.ArrayList;
import java.util.Arrays;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class CentralControllerTest {

    private CentralController controller;

    @Before
    public void setUp() {

        SystemConfig config = new SystemConfig(2, 5, 8080);

        controller = new CentralController(config);
    }

    @Test
    public void testConstructor() {

        ArrayList<ElevatorInfo> elevators =
                controller.getAllElevators();

        Assert.assertEquals(2, elevators.size());

        Assert.assertEquals("E1", elevators.get(0).getId());
        Assert.assertEquals("E2", elevators.get(1).getId());

        for (ElevatorInfo elevator : elevators) {

            Assert.assertEquals(0, elevator.getCurrentf());

            Assert.assertEquals(
                    Direction.NO_MOVE,
                    elevator.getDirect()
            );

            Assert.assertEquals(
                    ElevatorState.AVAILABLE,
                    elevator.getOpstatus()
            );

            Assert.assertEquals(0, elevator.numberOfStops());
        }
    }

    @Test
    public void testFindElevatorById() {

        ElevatorInfo elevator = controller.findElevatorById("E1");

        Assert.assertNotNull(elevator);
        Assert.assertEquals("E1", elevator.getId());
    }

    @Test
    public void testFindElevatorByUnknownId() {

        ElevatorInfo elevator = controller.findElevatorById("E99");

        Assert.assertNull(elevator);
    }

    @Test
    public void testHandleValidRequest() {

        ElevatorInfo e2 = controller.findElevatorById("E2");

        e2.setCurrentf(3);

        String selectedId = controller.handleRequest(3, 4);

        Assert.assertEquals("E2", selectedId);

        Assert.assertEquals(
                Arrays.asList(3, 4),
                e2.getStops()
        );

        Assert.assertEquals(
                0,
                controller.findElevatorById("E1").numberOfStops()
        );
    }

    @Test
    public void testHandleRequestWithInvalidFromFloor() {

        String result = controller.handleRequest(-1, 4);

        Assert.assertNull(result);

        Assert.assertEquals(
                0,
                controller.findElevatorById("E1").numberOfStops()
        );

        Assert.assertEquals(
                0,
                controller.findElevatorById("E2").numberOfStops()
        );
    }

    @Test
    public void testHandleRequestWithInvalidToFloor() {

        String result = controller.handleRequest(1, 5);

        Assert.assertNull(result);

        Assert.assertEquals(
                0,
                controller.findElevatorById("E1").numberOfStops()
        );

        Assert.assertEquals(
                0,
                controller.findElevatorById("E2").numberOfStops()
        );
    }

    @Test
    public void testHandleRequestWithSameFloors() {

        String result = controller.handleRequest(2, 2);

        Assert.assertNull(result);

        Assert.assertEquals(
                0,
                controller.findElevatorById("E1").numberOfStops()
        );

        Assert.assertEquals(
                0,
                controller.findElevatorById("E2").numberOfStops()
        );
    }

    @Test
    public void testHandleRequestWhenAllElevatorsAreOutOfOrder() {

        controller.findElevatorById("E1")
                .setOpstatus(ElevatorState.OUT_OF_ORDER);

        controller.findElevatorById("E2")
                .setOpstatus(ElevatorState.OUT_OF_ORDER);

        String result = controller.handleRequest(1, 4);

        Assert.assertNull(result);
    }

    @Test
    public void testUpdateElevatorStatus() {

        ElevatorInfo elevator = controller.findElevatorById("E1");

        elevator.addStation(2);
        elevator.addStation(4);

        controller.updateElevatorStatus(
                "E1",
                2,
                Direction.UP,
                ElevatorState.MOVING
        );

        Assert.assertEquals(2, elevator.getCurrentf());

        Assert.assertEquals(
                Direction.UP,
                elevator.getDirect()
        );

        Assert.assertEquals(
                ElevatorState.MOVING,
                elevator.getOpstatus()
        );

        Assert.assertEquals(
                Arrays.asList(4),
                elevator.getStops()
        );
    }

    @Test
    public void testUpdateUnknownElevator() {

        controller.updateElevatorStatus(
                "E99",
                3,
                Direction.UP,
                ElevatorState.MOVING
        );

        ElevatorInfo elevator = controller.findElevatorById("E1");

        Assert.assertEquals(0, elevator.getCurrentf());

        Assert.assertEquals(
                Direction.NO_MOVE,
                elevator.getDirect()
        );

        Assert.assertEquals(
                ElevatorState.AVAILABLE,
                elevator.getOpstatus()
        );
    }

    @Test
    public void testGetAllElevatorsReturnsCopy() {

        ArrayList<ElevatorInfo> elevators =
                controller.getAllElevators();

        elevators.clear();

        Assert.assertEquals(
                2,
                controller.getAllElevators().size()
        );
    }
}

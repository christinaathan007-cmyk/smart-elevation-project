import java.util.Arrays;
import java.util.ArrayList;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class ElevatorInfoTest {

    private ElevatorInfo elevator;

    @Before
    public void setUp() {
        elevator = new ElevatorInfo("E1");
    }

    @Test
    public void testConstructor() {

        Assert.assertEquals("E1", elevator.getId());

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

    @Test
    public void testSetAndGetCurrentf() {

        elevator.setCurrentf(5);

        Assert.assertEquals(5, elevator.getCurrentf());
    }

    @Test
    public void testSetAndGetDirect() {

        elevator.setDirect(Direction.UP);

        Assert.assertEquals(
                Direction.UP,
                elevator.getDirect()
        );
    }

    @Test
    public void testSetAndGetOpstatus() {

        elevator.setOpstatus(ElevatorState.MOVING);

        Assert.assertEquals(
                ElevatorState.MOVING,
                elevator.getOpstatus()
        );
    }

    @Test
    public void testAddStation() {

        elevator.addStation(5);
        elevator.addStation(10);

        Assert.assertEquals(2, elevator.numberOfStops());

        Assert.assertEquals(
                Arrays.asList(5, 10),
                elevator.getStops()
        );
    }

    @Test
    public void testAddDuplicateStation() {

        elevator.addStation(5);
        elevator.addStation(5);

        Assert.assertEquals(1, elevator.numberOfStops());

        Assert.assertEquals(
                Arrays.asList(5),
                elevator.getStops()
        );
    }

    @Test
    public void testRemoveStation() {

        elevator.addStation(5);
        elevator.addStation(10);

        elevator.removeStation(5);

        Assert.assertEquals(1, elevator.numberOfStops());

        Assert.assertEquals(
                Arrays.asList(10),
                elevator.getStops()
        );

        elevator.removeStation(20);

        Assert.assertEquals(1, elevator.numberOfStops());
    }

    @Test
    public void testNumberOfStops() {

        Assert.assertEquals(0, elevator.numberOfStops());

        elevator.addStation(3);
        Assert.assertEquals(1, elevator.numberOfStops());

        elevator.addStation(8);
        Assert.assertEquals(2, elevator.numberOfStops());

        elevator.removeStation(3);
        Assert.assertEquals(1, elevator.numberOfStops());
    }

    @Test
    public void testCheckOfAvailability() {

        Assert.assertEquals(1, elevator.checkOfAvailability());

        elevator.setOpstatus(ElevatorState.MOVING);
        Assert.assertEquals(1, elevator.checkOfAvailability());

        elevator.setOpstatus(ElevatorState.OPEN_DOORS);
        Assert.assertEquals(1, elevator.checkOfAvailability());

        elevator.setOpstatus(ElevatorState.OUT_OF_ORDER);
        Assert.assertEquals(0, elevator.checkOfAvailability());
    }

    @Test
    public void testGetStopsReturnsCopy() {

        elevator.addStation(5);
        elevator.addStation(10);

        ArrayList<Integer> stopsCopy = elevator.getStops();

        stopsCopy.add(15);
        stopsCopy.remove(Integer.valueOf(5));

        Assert.assertEquals(
                Arrays.asList(5, 10),
                elevator.getStops()
        );

        Assert.assertEquals(2, elevator.numberOfStops());
    }
}

import common.ElevatorStatus;
import org.junit.Assert;
import org.junit.Test;

public class ElevatorStatusTest {

    @Test
    public void testElevatorId() {
        ElevatorStatus status = new ElevatorStatus();
        status.setElevatorId("E1");
        Assert.assertEquals("E1", status.getElevatorId());
    }

    @Test
    public void testCurrentFloor() {
        ElevatorStatus status = new ElevatorStatus();
        status.setCurrentFloor(3);
        Assert.assertEquals(3, status.getCurrentFloor());
    }

    @Test
    public void testDirection() {
        ElevatorStatus status = new ElevatorStatus();
        status.setDirection("UP");
        Assert.assertEquals("UP", status.getDirection());
    }

    @Test
    public void testDoorState() {
        ElevatorStatus status = new ElevatorStatus();
        status.setDoorState("OPEN");
        Assert.assertEquals("OPEN", status.getDoorState());
    }
}
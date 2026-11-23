import org.junit.Assert;
import org.junit.Test;

public class ElevatorCommandTest {

    @Test
    public void testGetIdEl() {

        ElevatorCommand command =
                new ElevatorCommand("E2", 7, "ADD_STOP");

        Assert.assertEquals("E2", command.getIdEl());
    }

    @Test
    public void testGetTargetFloor() {

        ElevatorCommand command =
                new ElevatorCommand("E2", 7, "ADD_STOP");

        Assert.assertEquals(7, command.getTargetFloor());
    }

    @Test
    public void testGetInstruction() {

        ElevatorCommand command =
                new ElevatorCommand("E2", 7, "ADD_STOP");

        Assert.assertEquals("ADD_STOP", command.getInstruction());
    }

    @Test
    public void testToString() {

        ElevatorCommand command =
                new ElevatorCommand("E2", 7, "ADD_STOP");

        Assert.assertEquals(
                "ElevatorCommand { E2 ADD_STOP 7 }",
                command.toString()
        );
    }
}

import common.ElevatorStatus;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class ElevatorControllerTest {

    private ElevatorController elevator;

    @Before
    public void setUp() {
        elevator = new ElevatorController("E1");
    }

    // Wait until the elevator reaches the expected state
    private boolean waitForStatus(
            int expectedFloor,
            String expectedDirection,
            String expectedDoorState,
            long timeoutMillis) throws InterruptedException {

        long deadline = System.currentTimeMillis() + timeoutMillis;

        while (System.currentTimeMillis() < deadline) {

            ElevatorStatus status = elevator.getStatusObject();

            if (status.getCurrentFloor() == expectedFloor
                    && status.getDirection().equals(expectedDirection)
                    && status.getDoorState().equals(expectedDoorState)) {

                return true;
            }

            Thread.sleep(10);
        }

        return false;
    }

    // Capture console output
    private String captureOutput(Runnable action) {

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream capturedOut = new PrintStream(output)) {

            System.setOut(capturedOut);
            action.run();

        } finally {

            System.setOut(originalOut);
        }

        return output.toString();
    }

    @Test
    public void testConstructor() {

        ElevatorStatus status = elevator.getStatusObject();

        Assert.assertEquals("E1", status.getElevatorId());

        Assert.assertEquals(0, status.getCurrentFloor());

        Assert.assertEquals("IDLE", status.getDirection());

        Assert.assertEquals("CLOSED", status.getDoorState());
    }

    @Test
    public void testGetStatusObjectReturnsSeparateObject() {

        ElevatorStatus firstStatus = elevator.getStatusObject();

        firstStatus.setCurrentFloor(50);
        firstStatus.setDirection("DOWN");
        firstStatus.setDoorState("OPEN");

        ElevatorStatus secondStatus = elevator.getStatusObject();

        Assert.assertEquals(0, secondStatus.getCurrentFloor());

        Assert.assertEquals("IDLE", secondStatus.getDirection());

        Assert.assertEquals("CLOSED", secondStatus.getDoorState());
    }

    @Test
    public void testAddDestinationAtCurrentFloor() {

        elevator.addDestination(0);

        ElevatorStatus status = elevator.getStatusObject();

        Assert.assertEquals(0, status.getCurrentFloor());

        Assert.assertEquals("IDLE", status.getDirection());

        Assert.assertEquals("CLOSED", status.getDoorState());
    }

    @Test
    public void testAddDestinationWithNegativeFloor() {

        String output = captureOutput(() -> {
            elevator.addDestination(-1);
        });

        Assert.assertTrue(output.contains("[ΣΦΑΛΜΑ]"));

        ElevatorStatus status = elevator.getStatusObject();

        Assert.assertEquals(0, status.getCurrentFloor());

        Assert.assertEquals("IDLE", status.getDirection());

        Assert.assertEquals("CLOSED", status.getDoorState());
    }

    @Test
    public void testAddDestinationAboveMaximumFloor() {

        String output = captureOutput(() -> {
            elevator.addDestination(201);
        });

        Assert.assertTrue(output.contains("[ΣΦΑΛΜΑ]"));

        ElevatorStatus status = elevator.getStatusObject();

        Assert.assertEquals(0, status.getCurrentFloor());

        Assert.assertEquals("IDLE", status.getDirection());

        Assert.assertEquals("CLOSED", status.getDoorState());
    }

    @Test
    public void testAddDestinationAndMovement() throws InterruptedException {

        elevator.addDestination(1);

        // Check movement upwards
        Assert.assertTrue(
                "Elevator did not reach floor 1 while moving UP",
                waitForStatus(1, "UP", "CLOSED", 5000)
        );

        // Check arrival and opening of doors
        Assert.assertTrue(
                "Elevator did not open its doors",
                waitForStatus(1, "IDLE", "OPEN", 5000)
        );

        // Check completion and closing of doors
        Assert.assertTrue(
                "Elevator did not complete its route",
                waitForStatus(1, "IDLE", "CLOSED", 5000)
        );

        ElevatorStatus finalStatus = elevator.getStatusObject();

        Assert.assertEquals(1, finalStatus.getCurrentFloor());

        Assert.assertEquals("IDLE", finalStatus.getDirection());

        Assert.assertEquals("CLOSED", finalStatus.getDoorState());
    }

    @Test
    public void testPrintStatus() {

        String output = captureOutput(() -> {
            elevator.printStatus();
        });

        Assert.assertTrue(
                output.contains("ΚΑΤΑΣΤΑΣΗ ΑΝΕΛΚΥΣΤΗΡΑ [E1]")
        );

        Assert.assertTrue(
                output.contains("ΤΡΕΧΩΝ ΟΡΟΦΟΣ: 0 / 200")
        );

        Assert.assertTrue(
                output.contains("ΚΑΤΕΥΘΥΝΣΗ: IDLE")
        );

        Assert.assertTrue(
                output.contains("ΚΑΤΑΣΤΑΣΗ ΠΟΡΤΩΝ: CLOSED")
        );

        Assert.assertTrue(
                output.contains("ΕΠΟΜΕΝΕΣ ΣΤΑΣΕΙΣ: ΚΑΜΙΑ")
        );
    }
}

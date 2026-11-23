package ElevatorController;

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
        elevator = new ElevatorController("A");
    }

    // Wait until the elevator reaches the expected state
    private ElevatorStatus waitForStatus(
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

                return status;
            }

            Thread.sleep(10);
        }

        return elevator.getStatusObject();
    }

    @Test
    public void testConstructor() {

        ElevatorStatus status = elevator.getStatusObject();

        Assert.assertEquals("A", status.getElevatorId());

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
    public void testAddDestinationAtCurrentFloor() throws InterruptedException {

        elevator.addDestination(0);

        Thread.sleep(100);

        ElevatorStatus status = elevator.getStatusObject();

        Assert.assertEquals(0, status.getCurrentFloor());

        Assert.assertEquals("IDLE", status.getDirection());

        Assert.assertEquals("CLOSED", status.getDoorState());
    }

    @Test
    public void testAddDestinationWithNegativeFloor()
            throws InterruptedException {

        elevator.addDestination(-1);

        Thread.sleep(100);

        ElevatorStatus status = elevator.getStatusObject();

        Assert.assertEquals(0, status.getCurrentFloor());

        Assert.assertEquals("IDLE", status.getDirection());

        Assert.assertEquals("CLOSED", status.getDoorState());
    }

    @Test
    public void testAddDestinationAndMovement() throws InterruptedException {

        elevator.addDestination(1);

        // The elevator starts moving upwards.
        ElevatorStatus movingStatus =
                waitForStatus(1, "UP", "CLOSED", 3000);

        Assert.assertEquals(1, movingStatus.getCurrentFloor());

        Assert.assertEquals("UP", movingStatus.getDirection());

        Assert.assertEquals("CLOSED", movingStatus.getDoorState());

        // The elevator arrives and opens its doors.
        ElevatorStatus arrivedStatus =
                waitForStatus(1, "IDLE", "OPEN", 3000);

        Assert.assertEquals(1, arrivedStatus.getCurrentFloor());

        Assert.assertEquals("IDLE", arrivedStatus.getDirection());

        Assert.assertEquals("OPEN", arrivedStatus.getDoorState());

        // After waiting, the elevator closes its doors.
        ElevatorStatus completedStatus =
                waitForStatus(1, "IDLE", "CLOSED", 3000);

        Assert.assertEquals(1, completedStatus.getCurrentFloor());

        Assert.assertEquals("IDLE", completedStatus.getDirection());

        Assert.assertEquals("CLOSED", completedStatus.getDoorState());
    }

    @Test
    public void testPrintStatus() {

        PrintStream originalOut = System.out;

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        System.setOut(new PrintStream(output));

        try {

            elevator.printStatus();

        } finally {

            System.setOut(originalOut);
        }

        String result = output.toString();

        Assert.assertTrue(
                result.contains("ΚΑΤΑΣΤΑΣΗ ΑΝΕΛΚΥΣΤΗΡΑ [A]")
        );

        Assert.assertTrue(
                result.contains("ΤΡΕΧΩΝ ΟΡΟΦΟΣ: 0 / 200")
        );

        Assert.assertTrue(
                result.contains("ΚΑΤΕΥΘΥΝΣΗ: IDLE")
        );

        Assert.assertTrue(
                result.contains("ΚΑΤΑΣΤΑΣΗ ΠΟΡΤΩΝ: CLOSED")
        );

        Assert.assertTrue(
                result.contains("ΕΠΟΜΕΝΕΣ ΣΤΑΣΕΙΣ: ΚΑΜΙΑ")
        );
    }
}

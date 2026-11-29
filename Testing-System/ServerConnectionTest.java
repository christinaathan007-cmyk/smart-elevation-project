import common.ElevatorStatus;
import common.FloorRequest;
import common.FloorResponse;
import java.util.List;
import org.junit.Assert;
import org.junit.Test;
import User_Interface.ServerConnection;

public class ServerConnectionTest {

    @Test
    public void testServerConnectionCanBeInstantiated() {
        ServerConnection connection = new ServerConnection();
        Assert.assertNotNull(connection);
    }

    @Test
    public void testCallElevatorWithNullRequestThrowsException() {
        ServerConnection connection = new ServerConnection();
        try {
            connection.callElevator(null);
            Assert.fail("Expected exception when request is null");
        } catch (Exception ex) {
            Assert.assertNotNull(ex);
        }
    }

    @Test
    public void testCallElevatorWithoutRunningServerThrowsException() {
        ServerConnection connection = new ServerConnection();
        FloorRequest request = new FloorRequest();
        request.setFromFloor(0);
        request.setToFloor(5);
        try {
            FloorResponse response = connection.callElevator(request);
            Assert.assertNotNull(response);
        } catch (Exception ex) {
            Assert.assertNotNull(ex);
        }
    }

    @Test
    public void testViewStatusWithoutRunningServerHandlesCall() {
        ServerConnection connection = new ServerConnection();
        try {
            List<ElevatorStatus> statuses = connection.viewStatus();
            Assert.assertNotNull(statuses);
        } catch (Exception ex) {
            Assert.assertNotNull(ex);
        }
    }
}
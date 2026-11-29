import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import common.FloorResponse;

public class FloorResponseTest {

    private FloorResponse response;

    @Before
    public void setUp() {
        response = new FloorResponse();
    }

    @Test
    public void testConstructor() {

        Assert.assertNull(response.getSelectedElevator());

        Assert.assertNull(response.getStatus());
    }

    @Test
    public void testSetAndGetSelectedElevator() {

        response.setSelectedElevator("E2");

        Assert.assertEquals(
                "E2",
                response.getSelectedElevator()
        );
    }

    @Test
    public void testSetAndGetStatus() {

        response.setStatus("ARRIVED AT 5");

        Assert.assertEquals(
                "ARRIVED AT 5",
                response.getStatus()
        );
    }

    @Test
    public void testUpdateValues() {

        response.setSelectedElevator("E1");
        response.setStatus("WAITING");

        response.setSelectedElevator("E2");
        response.setStatus("ARRIVED");

        Assert.assertEquals(
                "E2",
                response.getSelectedElevator()
        );

        Assert.assertEquals(
                "ARRIVED",
                response.getStatus()
        );
    }
}

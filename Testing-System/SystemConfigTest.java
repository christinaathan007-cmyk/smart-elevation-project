
import java.util.ArrayList;
import org.junit.Assert;
import org.junit.Test;

public class SystemConfigTest {

    @Test
    public void testValidConfigValues() {
        SystemConfig config = new SystemConfig(4, 10, 8080);
        Assert.assertEquals(4, config.getNumElevators());
        Assert.assertEquals(10, config.getNumFloors());
        Assert.assertEquals(8080, config.getPort());
        Assert.assertEquals(0, config.getMinFloor());
        Assert.assertEquals(9, config.getMaxFloor());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidElevatorsThrowsException() {
        new SystemConfig(1, 10, 8080);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidFloorsThrowsException() {
        new SystemConfig(4, 2, 8080);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidPortThrowsException() {
        new SystemConfig(4, 10, 80);
    }

    @Test
    public void testIsValidFloor() {
        SystemConfig config = new SystemConfig(4, 10, 8080);
        Assert.assertTrue(config.isValidFloor(0));
        Assert.assertTrue(config.isValidFloor(9));
        Assert.assertFalse(config.isValidFloor(-1));
        Assert.assertFalse(config.isValidFloor(10));
    }

    @Test
    public void testGetElevatorIds() {
        SystemConfig config = new SystemConfig(3, 5, 8080);
        ArrayList<String> ids = config.getElevatorIds();
        Assert.assertEquals(3, ids.size());
        Assert.assertEquals("E1", ids.get(0));
        Assert.assertEquals("E2", ids.get(1));
        Assert.assertEquals("E3", ids.get(2));
    }
}
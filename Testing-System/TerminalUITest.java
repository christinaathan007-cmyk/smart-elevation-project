import org.junit.Assert;
import org.junit.Test;
import User_Interface.TerminalUI;

public class TerminalUITest {

    @Test
    public void testValidDestinationDifferentFloor() {
        boolean result = TerminalUI.isValidDestination(2, 5, 0, 199);
        Assert.assertTrue(result);
    }

    @Test
    public void testInvalidDestinationSameAsCurrentFloor() {
        boolean result = TerminalUI.isValidDestination(4, 4, 0, 199);
        Assert.assertFalse(result);
    }

    @Test
    public void testInvalidDestinationBelowMinFloor() {
        boolean result = TerminalUI.isValidDestination(1, -1, 0, 199);
        Assert.assertFalse(result);
    }

    @Test
    public void testInvalidDestinationAboveMaxFloor() {
        boolean result = TerminalUI.isValidDestination(10, 200, 0, 199);
        Assert.assertFalse(result);
    }

    @Test
    public void testBoundaryFloorsValid() {
        Assert.assertTrue(TerminalUI.isValidDestination(1, 0, 0, 199));
        Assert.assertTrue(TerminalUI.isValidDestination(1, 199, 0, 199));
    }
}

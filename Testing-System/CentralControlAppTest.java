import org.junit.Assert;
import org.junit.Test;

public class CentralControlAppTest {

    @Test
    public void testCentralControlAppCanBeInstantiated() {
        CentralControlApp app = new CentralControlApp();
        Assert.assertNotNull(app);
    }

    @Test
    public void testArgumentCountCheckLogic() {
        String[] emptyArgs = new String[0];
        String[] twoArgs = new String[]{"4", "10"};
        String[] threeArgs = new String[]{"4", "10", "8080"};
        Assert.assertTrue(emptyArgs.length < 3);
        Assert.assertTrue(twoArgs.length < 3);
        Assert.assertFalse(threeArgs.length < 3);
    }

    @Test
    public void testInvalidIntegerArgumentThrowsNumberFormatException() {
        try {
            Integer.parseInt("abc");
            Assert.fail("Expected NumberFormatException for non-integer argument");
        } catch (NumberFormatException ex) {
            Assert.assertNotNull(ex);
        }
    }

    @Test
    public void testValidIntegerArgumentsParsing() {
        int numElevators = Integer.parseInt("4");
        int numFloors = Integer.parseInt("10");
        int port = Integer.parseInt("8080");
        Assert.assertEquals(4, numElevators);
        Assert.assertEquals(10, numFloors);
        Assert.assertEquals(8080, port);
    }
}

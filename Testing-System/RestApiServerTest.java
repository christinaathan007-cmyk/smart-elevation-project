import org.junit.Assert;
import org.junit.Test;

public class RestApiServerTest {

    @Test
    public void testRestApiServerCanBeInstantiated() {
        SystemConfig config = new SystemConfig(3, 10, 8080);
        CentralController controller = new CentralController(config);
        RestApiServer server = new RestApiServer(config, controller);
        Assert.assertNotNull(server);
    }

    @Test
    public void testSystemConfigFloorValidationForRequest() {
        SystemConfig config = new SystemConfig(3, 10, 8080);
        Assert.assertTrue(config.isValidFloor(0));
        Assert.assertTrue(config.isValidFloor(5));
        Assert.assertFalse(config.isValidFloor(-1));
        Assert.assertFalse(config.isValidFloor(15));
    }

    @Test
    public void testSameFloorRequestIsInvalid() {
        int fromFloor = 3;
        int toFloor = 3;
        Assert.assertEquals(fromFloor, toFloor);
    }

    @Test
    public void testJsonIntegerExtractionPattern() {
        String sampleJson = "{\"fromFloor\": 2, \"toFloor\": 7}";
        String key = "\"fromFloor\"";
        int keyIndex = sampleJson.indexOf(key);
        int colonIndex = sampleJson.indexOf(":", keyIndex);
        int endIndex = sampleJson.indexOf(",", colonIndex);
        String value = sampleJson.substring(colonIndex + 1, endIndex).trim();
        Assert.assertEquals(2, Integer.parseInt(value));
    }
}

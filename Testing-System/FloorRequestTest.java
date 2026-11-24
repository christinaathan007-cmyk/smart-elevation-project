import common.FloorRequest;
import org.junit.Assert;
import org.junit.Test;

public class FloorRequestTest {

    @Test
    public void testFromFloor() {
        FloorRequest request = new FloorRequest();
        request.setFromFloor(2);
        Assert.assertEquals(2, request.getFromFloor());
    }

    @Test
    public void testToFloor() {
        FloorRequest request = new FloorRequest();
        request.setToFloor(7);
        Assert.assertEquals(7, request.getToFloor());
    }
}
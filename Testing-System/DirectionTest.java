import org.junit.Assert;
import org.junit.Test;

public class DirectionTest {

    @Test
    public void testDirectionValuesCount() {
        Direction[] values = Direction.values();
        Assert.assertEquals(3, values.length);
    }

    @Test
    public void testDirectionValueOfConstants() {
        Assert.assertEquals(Direction.UP, Direction.valueOf("UP"));
        Assert.assertEquals(Direction.DOWN, Direction.valueOf("DOWN"));
        Assert.assertEquals(Direction.NO_MOVE, Direction.valueOf("NO_MOVE"));
    }

    @Test
    public void testDirectionDistinctConstants() {
        Assert.assertNotEquals(Direction.UP, Direction.DOWN);
        Assert.assertNotEquals(Direction.UP, Direction.NO_MOVE);
        Assert.assertNotEquals(Direction.DOWN, Direction.NO_MOVE);
    }
}

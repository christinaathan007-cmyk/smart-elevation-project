
import org.junit.Assert;
import org.junit.Test;

public class ElevatorStateTest {

    @Test
    public void testEnumValuesCount() {
        ElevatorState[] states = ElevatorState.values();
        Assert.assertEquals(4, states.length);
    }

    @Test
    public void testValueOfAvailableAndMoving() {
        Assert.assertEquals(ElevatorState.AVAILABLE, ElevatorState.valueOf("AVAILABLE"));
        Assert.assertEquals(ElevatorState.MOVING, ElevatorState.valueOf("MOVING"));
    }

    @Test
    public void testValueOfOpenDoorsAndOutOfOrder() {
        Assert.assertEquals(ElevatorState.OPEN_DOORS, ElevatorState.valueOf("OPEN_DOORS"));
        Assert.assertEquals(ElevatorState.OUT_OF_ORDER, ElevatorState.valueOf("OUT_OF_ORDER"));
    }

    @Test
    public void testDistinctStates() {
        Assert.assertNotEquals(ElevatorState.AVAILABLE, ElevatorState.MOVING);
        Assert.assertNotEquals(ElevatorState.OPEN_DOORS, ElevatorState.OUT_OF_ORDER);
    }
}
public class ElevatorCommand {
    private String idEl;
    private int targetFloor;
    private String instruction;

    public ElevatorCommand(String idEl, int targetFloor, String instruction) {
        this.idEl = idEl;
        this.targetFloor = targetFloor;
        this.instruction = instruction; 
    }
    public String getIdEl() {
        return idEl;
    }
    public int getTargetFloor() {
        return targetFloor;
    }
    public String getInstruction() {
        return instruction;
    }
    @Override
    public String toString() {
        return "ElevatorCommand " + "{ " + idEl + " " + instruction + " " + targetFloor + " }";
    }
}
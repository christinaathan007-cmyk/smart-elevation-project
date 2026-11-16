package common;

public class FloorResponse {
    private String selectedElevator;
    private String status;

    public String getSelectedElevator() {
        return selectedElevator;
    }
    public void setSelectedElevator(String selectedElevator) {
        this.selectedElevator = selectedElevator;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
}
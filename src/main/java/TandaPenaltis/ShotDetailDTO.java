package TandaPenaltis;

public class ShotDetailDTO {

    private String kickerName;
    private boolean scored;

    public ShotDetailDTO(String kickerName, boolean scored) {
        this.kickerName = kickerName;
        this.scored = scored;
    }

    public String getKickerName() {
        return kickerName;
    }

    public boolean getScored() {
        return scored;
    }

}

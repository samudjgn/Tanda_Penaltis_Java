package TandaPenaltis;

public class ShotDetailDTO {

    private String kickerName;
    private int goals;
    private int saves;

    public ShotDetailDTO(String kickerName, int goals, int saves) {
        this.kickerName = kickerName;
        this.goals = goals;
        this.saves = saves;
    }

    public String getKickerName() {
        return kickerName;
    }

    public int getGoals() {
        return goals;
    }

    public int getSaves() {
        return saves;
    }
}

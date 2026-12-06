package TandaPenaltis;

public class ShotDetailDTO {

    private final String kickerName;
    private final int goals;
    private final int saves;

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

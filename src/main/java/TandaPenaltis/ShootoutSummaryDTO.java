package TandaPenaltis;

import java.util.List;

public class ShootoutSummaryDTO {

    private String nameGoalkeeper;
    private List<ShotDetailDTO> shots;

    public ShootoutSummaryDTO(String nameGoalkeeper, List<ShotDetailDTO> shots) {
        this.nameGoalkeeper = nameGoalkeeper;
        this.shots = shots;
    }

    public String getNameGoalkeeper() {
        return nameGoalkeeper;
    }

    public String getshots() {
        return shots.toString();
    }
}

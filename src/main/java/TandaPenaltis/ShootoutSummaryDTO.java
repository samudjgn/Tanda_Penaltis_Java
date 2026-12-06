package TandaPenaltis;

import java.util.ArrayList;
import java.util.List;

public class ShootoutSummaryDTO {

    private final String goalkeeperName;
    private final int shootoutId;
    private final List<ShotDetailDTO> shots;

    public ShootoutSummaryDTO(int shootoutId, String goalkeeperName) {
        this.shootoutId = shootoutId;
        this.goalkeeperName = goalkeeperName;
        this.shots = new ArrayList<>();
    }

    public void addShot(ShotDetailDTO shot) {
        this.shots.add(shot);
    }

    public String getGoalkeeperName() {
        return goalkeeperName;
    }

    public int getShootoutId() {
        return shootoutId;
    }

    public List<ShotDetailDTO> getShots() {
        return shots;
    }
}

package dto;

public class PlayerDTO {
    public final String name;
    public final int jerseyNumber;
    public final int skillLevel;

    public PlayerDTO(String name, int jerseyNumber, int skillLevel) {
        this.name = name;
        this.jerseyNumber = jerseyNumber;
        this.skillLevel = skillLevel;
    }

    public String getPlayerName() {
        return name;
    }

    public int getJerseyNumber() {
        return jerseyNumber;
    }

    public int getSkillLevel() {
        return skillLevel;
    }

}

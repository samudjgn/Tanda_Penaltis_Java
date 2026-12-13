package dto;

public class PlayerDTO {
    public final String name;
    public final int jerseyNumber;
    public final int skillLevel;
    public final int DbId;

    public PlayerDTO(String name, int jerseyNumber, int skillLevel, int DbId) {
        this.name = name;
        this.jerseyNumber = jerseyNumber;
        this.skillLevel = skillLevel;
        this.DbId = DbId;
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

    public int getDbId(){ return DbId; }

}

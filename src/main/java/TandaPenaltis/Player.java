/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package TandaPenaltis;

/**
 *
 * @author samuito
 */
public abstract class Player implements ReactionPenalty {
    private final String name;
    private final int jerseyNumber;
    private final int skillLevel; //Habilidad base del 1 al 100

    private int dbId; // Para almacenar el ID generado por MySQL
    
    public abstract int executeAction();
    
    public Player(String name, int jerseyNumber, int skillLevel){
        this.skillLevel = skillLevel;
        this.name = name;
        this.jerseyNumber = jerseyNumber;
    }
    
    public String getName(){
        return name;
    }
    
    public int getJerseyNumber(){
        return jerseyNumber;
    }
    
    public int getSkillLevel(){
        return skillLevel;
    }

    public int getDbId() {
        return dbId;
    }

    public void setDbId(int dbId) {
        this.dbId = dbId;
    }
}

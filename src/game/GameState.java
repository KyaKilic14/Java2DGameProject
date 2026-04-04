package game;

import java.io.Serializable;
import java.util.ArrayList;

public class GameState implements Serializable {

    private int levelNumber;
    private float playerX;
    private float playerY;
    private int score;
    private int lives;
    private int health;
    private float shield;
    private float maxShield;
    private String difficulty;

    // store collected coin positions as strings like "12.0,-3.5"
    private ArrayList<String> collectedCoins;

    public GameState() {
        collectedCoins = new ArrayList<>();
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public void setLevelNumber(int levelNumber) {
        this.levelNumber = levelNumber;
    }

    public float getPlayerX() {
        return playerX;
    }

    public void setPlayerX(float playerX) {
        this.playerX = playerX;
    }

    public float getPlayerY() {
        return playerY;
    }

    public void setPlayerY(float playerY) {
        this.playerY = playerY;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public float getShield() {
        return shield;
    }

    public void setShield(float shield) {
        this.shield = shield;
    }

    public float getMaxShield() {
        return maxShield;
    }

    public void setMaxShield(float maxShield) {
        this.maxShield = maxShield;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public ArrayList<String> getCollectedCoins() {
        return collectedCoins;
    }

    public void setCollectedCoins(ArrayList<String> collectedCoins) {
        this.collectedCoins = collectedCoins;
    }
}
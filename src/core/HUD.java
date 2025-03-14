package core;

public class HUD {
    public static final int HEIGHT = 3;
    private int bombNumber;
    private String tileDescription = "";

    public void setBombNumber(int bombNumber) {
        this.bombNumber = bombNumber;
    }

    public int getBombNumber() {
        return this.bombNumber;
    }

    public void setTileDescription(String tileDescription) {
        this.tileDescription = tileDescription;
    }

    public String getTileDescription() {
        return this.tileDescription;
    }
}

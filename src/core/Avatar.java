package core;

public class Avatar {
    private int x;
    private int y;

    public Avatar(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void move(char c) {
        switch (c) {
            case 'W':
            case 'w':
                this.y += 1;
                break;
            case 'S':
            case 's':
                this.y -= 1;
                break;
            case 'D':
            case 'd':
                this.x += 1;
                break;
            case 'A':
            case 'a':
                this.x -= 1;
                break;
            default:
                // Do nothing
        }
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Point getPosition() {
        return new Point(x, y);
    }

}

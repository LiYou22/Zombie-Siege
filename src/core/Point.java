package core;

public class Point {
    private int x; // The horizontal coordinate
    private int y; // The vertical coordinate

    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Point) {
            return this.x == ((Point) o).getX()
                    && this.y == ((Point) o).getY();
        }
        return false;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

}

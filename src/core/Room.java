package core;

import tileengine.TETile;
import tileengine.Tileset;
import utils.RandomUtils;

import java.util.HashSet;
import java.util.Random;

public class Room {
    private int width;
    private int height;
    private Point locator;
    private HashSet<Point> gates;

    public Room(int width, int height, Point locator) {
        this.width = width;
        this.height = height;
        this.locator = locator;
        this.gates = new HashSet<>();
    }

    public void paintRoom(TETile[][] tiles) {
        for (int i = locator.getX(); i < locator.getX() + width; i++) {
            for (int j = locator.getY(); j < locator.getY() + height; j++) {
                tiles[i][j] = Tileset.WALL;
            }
        }
        for (int i = locator.getX() + 1; i < locator.getX() + width - 1; i++) {
            for (int j = locator.getY() + 1; j < locator.getY() + height - 1; j++) {
                tiles[i][j] = Tileset.FLOOR;
            }
        }
    }

    public boolean checkWithinRange(Point p) {
        return p.getX() - locator.getX() < width && p.getY() - locator.getY() < height;
    }

    public Point generateExit(Random random) {
        return generateGate(random);
    }

    public Point generateEntrance(Random random) {
        return generateGate(random);
    }

    public Point generateGate(Random random) {
        // 0 for top wall
        // 1 for right wall
        // 2 for bottom wall
        // 3 for left wall
        int choose = RandomUtils.uniform(random, 4);
        int x = 0;
        int y = 0;
        boolean searching = true;
        while (searching) {
            switch (choose) {
                case 0:
                    x = RandomUtils.uniform(random, locator.getX() + 1, locator.getX() + width - 2);
                    y = locator.getY() + height - 2;
                    searching = !checkGateValidHorizon(x, y);
                    break;
                case 1:
                    x = locator.getX() + width - 2;
                    y = RandomUtils.uniform(random, locator.getY() + 1, locator.getY() + height - 2);
                    searching = !checkGateValidVertical(x, y);
                    break;
                case 2:
                    x = RandomUtils.uniform(random, locator.getX() + 1, locator.getX() + width - 2);
                    y = locator.getY() + 1;
                    searching = !checkGateValidHorizon(x, y);
                    break;
                case 3:
                    x = locator.getX() + 1;
                    y = RandomUtils.uniform(random, locator.getY() + 1, locator.getY() + height - 2);
                    searching = !checkGateValidVertical(x, y);
                    break;
                default:
                    x = 0;
                    y = 0;
            }
        }
        Point p = new Point(x, y);
        gates.add(p);
        return p;
    }

    private boolean checkGateValidHorizon(int x, int y) {
        Point[] points = {
            new Point(x - 2, y),
            new Point(x - 1, y),
            new Point(x, y),
            new Point(x + 1, y),
            new Point(x + 2, y)
        };

        boolean[] contains = new boolean[5];
        for (int i = 0; i < 5; i++) {
            contains[i] = gates.contains(points[i]);
        }

        return !(contains[0] && contains[1] && contains[2])
                && !(contains[1] && contains[2] && contains[3])
                && !(contains[2] && contains[3] && contains[4]);
    }

    private boolean checkGateValidVertical(int x, int y) {
        Point[] points = {
            new Point(x, y - 2),
            new Point(x, y - 1),
            new Point(x, y),
            new Point(x, y + 1),
            new Point(x, y + 2)
        };

        boolean[] contains = new boolean[5];
        for (int i = 0; i < 5; i++) {
            contains[i] = gates.contains(points[i]);
        }

        return !(contains[0] && contains[1] && contains[2])
                && !(contains[1] && contains[2] && contains[3])
                && !(contains[2] && contains[3] && contains[4]);
    }

}

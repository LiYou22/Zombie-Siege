package core;

import edu.princeton.cs.algs4.WeightedQuickUnionUF;
import tileengine.TETile;
import tileengine.Tileset;
import utils.RandomUtils;

import java.io.Serializable;
import java.util.*;

public class World implements Serializable {
    private static final int SAFE_DISTANCE = 10;
    private static final int ZOMBIE_NUMBER = 5;
    private static final int SIGHT = 5;
    private static final int BOMB_NUMBER = 3;
    private TETile[][] tiles;
    private final int width;
    private final int height;
    private final Random random;
    private final List<Room> rooms;
    private final Graph graph;
    private Avatar avatar;
    private List<Zombie> zombies;
    private Exit exit;
    private List<Bomb> bombs;
    private boolean worldOver;
    private boolean hasNewWorld;
    private int bombNumber;

    public World(int width, int height, int seed) {
        this.width = width;
        this.height = height;
        this.random = new Random(seed);
        this.tiles = new TETile[width][height];
        this.graph = new Graph(width * height);
        this.worldOver = false;
        this.hasNewWorld = false;
        this.bombNumber = BOMB_NUMBER;
        this.zombies = new LinkedList<>();
        this.bombs = new LinkedList<>();
        for (int x = 0; x < width; x += 1) {
            for (int y = 0; y < height; y += 1) {
                tiles[x][y] = Tileset.NOTHING;
            }
        }
        rooms = new LinkedList<>();

        generateRooms();
        generateHallways();
        setUpGraph();
        generateAvatar();
        generateZombies(ZOMBIE_NUMBER);
        generateExit();
    }

    private void generateRooms() {
        int totalSize = width * height;
        int currSize = 0;
        int roomWidthMin = 8; // do not change this
        int roomWidthMax = width / 5;
        int roomHeightMin = 8; // do not change this
        int roomHeightMax = height / 5;
        boolean[][] occupied = new boolean[width][height];
        while (currSize * 5 < totalSize) {
            int randomX = RandomUtils.uniform(random, 1, width);
            int randomY = RandomUtils.uniform(random, 1, height);
            if (occupied[randomX][randomY]) {
                continue;
            }
            int randomRoomWidth = RandomUtils.uniform(random, roomWidthMin, roomWidthMax);
            int randomRoomHeight = RandomUtils.uniform(random, roomHeightMin, roomHeightMax);
            if (randomX + randomRoomWidth > width - 1 || randomY + randomRoomHeight > height - 1) {
                continue;
            }
            boolean flag = false;
            for (int i = randomX; i < randomX + randomRoomWidth; ++i) {
                if (flag) {
                    break;
                }
                for (int j = randomY; j < randomY + randomRoomHeight; ++j) {
                    flag |= occupied[i][j];
                }
            }
            if (flag) {
                continue;
            }
            generateRoom(randomRoomWidth, randomRoomHeight, new Point(randomX, randomY));
            for (int i = Math.max(randomX - 3, 0);
                 i < Math.min(randomX + randomRoomWidth + 2, width - 1); ++i) {
                for (int j = Math.max(randomY - 3, 0);
                     j < Math.min(randomY + randomRoomHeight + 2, height - 1); ++j) {
                    occupied[i][j] = true;
                }
            }
            currSize += (randomRoomWidth * randomRoomHeight);
        }
    }

    // generate the room according to the locator and modify the tiles
    // and add the room to rooms
    private void generateRoom(int roomWidth, int roomHeight, Point locator) {
        Room r = new Room(roomWidth, roomHeight, locator);
        r.paintRoom(this.tiles);
        rooms.add(r);
    }

    private void generateHallways() {
        List<Point> pointOut = new LinkedList<>();
        List<Point> pointIn = new LinkedList<>();
        generateRoutes(pointOut, pointIn);
        assert pointOut.size() == pointIn.size();
        for (int i = 0; i < pointOut.size(); ++i) {
            generateHallway(pointOut.get(i), pointIn.get(i));
        }
    }

    private void generateRoutes(List<Point> pointOut, List<Point> pointIn) {
        // route is just used to promise that every room is reachable
        WeightedQuickUnionUF routes = new WeightedQuickUnionUF(rooms.size());
        while (!generateRoutesFinishCondition(routes)) {
            int startRoomIndex = RandomUtils.uniform(random, rooms.size());
            int endRoomIndex = RandomUtils.uniform(random, rooms.size());
            if (routes.connected(startRoomIndex, endRoomIndex)) {
                continue;
            }
            routes.union(startRoomIndex, endRoomIndex);
            pointOut.add(rooms.get(startRoomIndex).generateExit(random));
            pointIn.add(rooms.get(endRoomIndex).generateEntrance(random));
        }
        // from now on, we only care about the corresponding point
        // in 'pointOut' and 'pointIn' to generate Hallways
    }

    private boolean generateRoutesFinishCondition(WeightedQuickUnionUF routes) {
        for (int i = 0; i < rooms.size() - 1; ++i) {
            if (!routes.connected(i, i + 1)) {
                return false;
            }
        }
        return true;
    }

    private void generateHallway(Point start, Point end) {
        // to make life easier
        int choose = RandomUtils.uniform(random, 2);
        if (choose == 0) {
            route0(start, end);
        } else {
            route1(start, end);
        }
        wallBuilder();
    }

    private void wallBuilder() {
        for (int i = 1; i < width - 1; ++i) {
            for (int j = 1; j < height - 1; ++j) {
                Point p = new Point(i, j);
                if (!checkIsFloor(p) && hasFloorAround(p)) {
                    tiles[i][j] = Tileset.WALL;
                }
            }
        }
    }

    private boolean checkIsFloor(Point p) {
        int x = p.getX();
        int y = p.getY();
        if (tiles[x][y].character() == '·') {
            return true;
        }
        return false;
    }

    private boolean hasFloorAround(Point p) {
        int x = p.getX();
        int y = p.getY();
        boolean check = false;
        for (int i = x - 1; i <= x + 1; ++i) {
            for (int j = y - 1; j <= y + 1; ++j) {
                check |= (tiles[i][j].character() == '·');
            }
        }
        return check;
    }

    private void route0(Point start, Point end) {
        int x1 = start.getX();
        int y1 = start.getY();
        int x2 = end.getX();
        int y2 = end.getY();
        if (x1 > x2) {
            for (int i = x1; i >= x2; --i) {
                tiles[i][y1] = Tileset.FLOOR;
            }
        } else if (x1 < x2) {
            for (int i = x1; i <= x2; ++i) {
                tiles[i][y1] = Tileset.FLOOR;
            }
        }
        if (y1 < y2) {
            for (int i = y2; i >= y1; --i) {
                tiles[x2][i] = Tileset.FLOOR;
            }
        } else if (y1 > y2) {
            for (int i = y2; i <= y1; ++i) {
                tiles[x2][i] = Tileset.FLOOR;
            }
        }
    }

    private void route1(Point start, Point end) {
        int x1 = start.getX();
        int y1 = start.getY();
        int x2 = end.getX();
        int y2 = end.getY();
        if (x1 > x2) {
            for (int i = x1; i >= x2; --i) {
                tiles[i][y2] = Tileset.FLOOR;
            }
        } else if (x1 < x2) {
            for (int i = x1; i <= x2; ++i) {
                tiles[i][y2] = Tileset.FLOOR;
            }
        }
        if (y1 < y2) {
            for (int i = y2; i >= y1; --i) {
                tiles[x1][i] = Tileset.FLOOR;
            }
        } else if (y1 > y2) {
            for (int i = y2; i <= y1; ++i) {
                tiles[x1][i] = Tileset.FLOOR;
            }
        }
    }

    private boolean withinSight(Point p) {
        int x = p.getX();
        int y = p.getY();
        return Math.abs(x - avatar.getX()) + Math.abs(y - avatar.getY()) <= SIGHT;
    }

    private void generateAvatar() {
        Point p = generateValidInitPosition();
        avatar = new Avatar(p.getX(), p.getY());
    }

    private Point generateValidInitPosition() {
        int randomX = RandomUtils.uniform(random, 1, width);
        int randomY = RandomUtils.uniform(random, 1, height);
        while (tiles[randomX][randomY].character() != '·' || !inARoom(new Point(randomX, randomY))) {
            randomX = RandomUtils.uniform(random, 1, width);
            randomY = RandomUtils.uniform(random, 1, height);
        }
        return new Point(randomX, randomY);
    }

    private boolean inARoom(Point p) {
        for (Room r : rooms) {
            if (r.checkWithinRange(p)) {
                return true;
            }
        }
        return false;
    }

    public void moveAvatar(char c) {
        boolean moveOrNot;
        // to make life easier
        int x = avatar.getX();
        int y = avatar.getY();
        switch (c) {
            case 'W':
            case 'w':
                ++y;
                break;
            case 'S':
            case 's':
                --y;
                break;
            case 'D':
            case 'd':
                ++x;
                break;
            case 'A':
            case 'a':
                --x;
                break;
            default:
                System.out.println("shit!!!!!");
        }
        moveOrNot = canMoveOrNot(new Point(x, y));
        if (moveOrNot) {
            avatar.move(c);
        }
        if (avatar.getPosition().equals(exit.getPosition())) {
            worldOver = true;
            hasNewWorld = true;
        }
    }

    private boolean canMoveOrNot(Point p) {
        for (Zombie zombie : zombies) {
            if (p.equals(zombie.getPosition())) {
                return false;
            }
        }
        return tiles[p.getX()][p.getY()].character() == '·';
    }

    private void generateZombies(int number) {
        for (int i = 0; i < number; ++i) {
            Point end = avatar.getPosition();
            Point start = generateValidInitPosition();
            while (searchShortestPath(start, end).size() < SAFE_DISTANCE) {
                start = generateValidInitPosition();
            }
            zombies.add(new Zombie(start.getX(), start.getY()));
        }
    }

    private void setUpGraph() {
        for (int i = 0; i < width - 1; ++i) {
            for (int j = 0; j < height - 1; ++j) {
                if (tiles[i][j].character() == '·') {
                    if (tiles[i][j + 1].character() == '·') {
                        graph.addUndirectedEdge(j * width + i, (j + 1) * width + i, 1);
                    }
                    if (tiles[i + 1][j].character() == '·') {
                        graph.addUndirectedEdge(j * width + i, j * width + i + 1, 1);
                    }
                }
            }
        }
    }

    private List<Integer> searchShortestPath(Point start, Point end) {
        int startIndex = start.getY() * width + start.getX();
        int endIndex = end.getY() * width + end.getX();
        return graph.shortestPath(startIndex, endIndex);
    }

    public void moveZombie() {
        Point avatarPosition = avatar.getPosition();
        Set<Point> deletePositions = new HashSet<>();
        for (Zombie zombie : zombies) {
            if (avatarPosition.equals(zombie.getPosition())) {
                this.worldOver = true;
                return;
            }
            List<Integer> shortestPath = searchShortestPath(zombie.getPosition(), avatar.getPosition());
            int nextPosition = shortestPath.get(1);
            int nextPositionX = nextPosition % width;
            int nextPositionY = nextPosition / width;
            if (canMoveOrNot(new Point(nextPositionX, nextPositionY))) {
                zombie.move(nextPosition % width, nextPosition / width);
            }
            for (Bomb bomb : bombs) {
                if (bomb.getPosition().equals(zombie.getPosition())) {
                    deletePositions.add(bomb.getPosition());
                }
            }
            if (avatarPosition.equals(zombie.getPosition())) {
                this.worldOver = true;
                return;
            }
        }
        for (Point p : deletePositions) {
            zombies.removeIf(zombie -> zombie.getPosition().equals(p));
            bombs.removeIf(bomb -> bomb.getPosition().equals(p));
        }
    }


    private void generateExit() {
        Point p = generateValidInitPosition();
        exit = new Exit(p.getX(), p.getY());
    }

    public void setBomb() {
        --bombNumber;
        bombs.add(new Bomb(avatar.getX(), avatar.getY()));
    }

    public boolean isWorldOver() {
        return worldOver;
    }

    public boolean isHasNewWorld() {
        return hasNewWorld;
    }

    public int getBombNumber() {
        return bombNumber;
    }

    public TETile[][] getTiles() {
        TETile[][] ret = TETile.copyOf(this.tiles);
        for (Zombie zombie : zombies) {
            ret[zombie.getX()][zombie.getY()] = Tileset.ZOMBIE;
        }
        for (Bomb bomb : bombs) {
            ret[bomb.getX()][bomb.getY()] = Tileset.BOMB;
        }
        ret[exit.getX()][exit.getY()] = Tileset.EXIT;
        ret[avatar.getX()][avatar.getY()] = Tileset.AVATAR;
        for (int i = 0; i < width; ++i) {
            for (int j = 0; j < height; ++j) {
                if (!withinSight(new Point(i, j))) {
                    ret[i][j] = Tileset.NOTHING;
                }
            }
        }
        return ret;
    }

    public TETile[][] getTilesWithRoad() {
        TETile[][] ret = TETile.copyOf(this.tiles);
        for (Zombie zombie : zombies) {
            List<Integer> shortestPath = searchShortestPath(zombie.getPosition(), avatar.getPosition());
            for (int i = 1; i < shortestPath.size() - 1; ++i) {
                int position = shortestPath.get(i);
                ret[position % width][position / width] = Tileset.ROAD;
            }
        }
        for (Zombie zombie : zombies) {
            ret[zombie.getX()][zombie.getY()] = Tileset.ZOMBIE;
        }
        for (Bomb bomb : bombs) {
            ret[bomb.getX()][bomb.getY()] = Tileset.BOMB;
        }
        ret[exit.getX()][exit.getY()] = Tileset.EXIT;
        ret[avatar.getX()][avatar.getY()] = Tileset.AVATAR;
        for (int i = 0; i < width; ++i) {
            for (int j = 0; j < height; ++j) {
                if (!withinSight(new Point(i, j))) {
                    ret[i][j] = Tileset.NOTHING;
                }
            }
        }
        return ret;
    }

    public TETile[][] getTilesWithMap() {
        TETile[][] ret = TETile.copyOf(this.tiles);
        for (Zombie zombie : zombies) {
            ret[zombie.getX()][zombie.getY()] = Tileset.ZOMBIE;
        }
        for (Bomb bomb : bombs) {
            ret[bomb.getX()][bomb.getY()] = Tileset.BOMB;
        }
        ret[exit.getX()][exit.getY()] = Tileset.EXIT;
        ret[avatar.getX()][avatar.getY()] = Tileset.AVATAR;
        return ret;
    }

    public TETile[][] getTilesWithRoadAndMap() {
        TETile[][] ret = TETile.copyOf(this.tiles);
        for (Zombie zombie : zombies) {
            List<Integer> shortestPath = searchShortestPath(zombie.getPosition(), avatar.getPosition());
            for (int i = 1; i < shortestPath.size() - 1; ++i) {
                int position = shortestPath.get(i);
                ret[position % width][position / width] = Tileset.ROAD;
            }
        }
        for (Zombie zombie : zombies) {
            ret[zombie.getX()][zombie.getY()] = Tileset.ZOMBIE;
        }
        for (Bomb bomb : bombs) {
            ret[bomb.getX()][bomb.getY()] = Tileset.BOMB;
        }
        ret[exit.getX()][exit.getY()] = Tileset.EXIT;
        ret[avatar.getX()][avatar.getY()] = Tileset.AVATAR;
        return ret;
    }

}

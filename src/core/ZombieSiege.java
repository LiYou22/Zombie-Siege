package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import utils.FileUtils;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.Random;

public class ZombieSiege implements Serializable {
    private static final int X = 80;
    private static final int Y = 50;
    private static final int VIEW_FACTOR = 16;
    private static final int TITLE_FONT = 50;
    private static final int TIME = 1500;
    private static final int SUBTITLE_FONT = 30;
    private static final long DEFAULT_SEED = 2048;
    private static final String SEPARATOR = System.getProperty("file.separator");
    private static final String GAME_PATH = System.getProperty("user.dir") + SEPARATOR + "Zombie Siege Archiving.txt";
    private World w;
    private HUD hud;
    private Random random;
    private String totalValidInput = "";
    private boolean gameOver = false;
    private int mouseX;
    private int mouseY;
    private boolean isInitialized = false;
    private boolean showMap = false;
    private boolean refresh = false;

    public void play() {
        setUpMenu();
        char c = getUserInputForMenu();
        switch (c) {
            case 'N':
            case 'n':
                newGame();
                break;
            case 'L':
            case 'l':
                loadGame();
                break;
            case 'Q':
            case 'q':
                quitGame();
                break;
            default:
                // Do nothing.
        }
    }

    public void setUpMenu() {
        initializeStdDraw();
        StdDraw.clear(Color.BLACK);
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.setFont(new Font("Monaco", Font.BOLD, TITLE_FONT));
        StdDraw.text(X / 2, Y / 3 * 2, "Zoombie Seige");
        StdDraw.setFont(new Font("Monaco", Font.BOLD, SUBTITLE_FONT));
        StdDraw.text(X / 2, Y / 3, "New Game (N)");
        StdDraw.text(X / 2, Y / 3 - 2, "Load Game (L)");
        StdDraw.text(X / 2, Y / 3 - 4, "Quit (Q)");
        StdDraw.show();
    }

    private void initializeStdDraw() {
        if (!isInitialized) {
            StdDraw.setCanvasSize(X * VIEW_FACTOR, Y * VIEW_FACTOR);
            StdDraw.setXscale(0, X);
            StdDraw.setYscale(0, Y);
            StdDraw.enableDoubleBuffering();
            isInitialized = true;
        }
    }

    public char getUserInputForMenu() {
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c == 'N' || c == 'n' || c == 'L' || c == 'l' || c == 'Q' || c == 'q') {
                    return c;
                }
            }
        }
    }

    public char getUserInputForGame() {
        if (StdDraw.hasNextKeyTyped()) {
            char c = StdDraw.nextKeyTyped();
            if (c == 'W' || c == 'w'
                    || c == 'A' || c == 'a'
                    || c == 'S' || c == 's'
                    || c == 'D' || c == 'd'
                    || c == 'Q' || c == 'q' || c == ':'
                    || c == 'R' || c == 'r'
                    || c == 'M' || c == 'm'
                    || c == 'J' || c == 'j') {
                return c;
            }
        }
        return '\0';
    }

    public long getSeedFromUser() {
        while (true) {
            displaySeedPage(totalValidInput);
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c == 's' || c == 'S') {
                    if (totalValidInput.equals("")) {
                        return DEFAULT_SEED;
                    }
                    return Long.valueOf(totalValidInput).longValue();
                }
                if (Character.isDigit(c)) {
                    totalValidInput += c;
                    StdDraw.clear(Color.BLACK);
                }
            }
        }
    }

    private long getSeedFromString() {
        int position = 0;
        String seed = "";
        while (position < totalValidInput.length() && Character.isDigit(totalValidInput.charAt(position))) {
            seed += totalValidInput.charAt(position);
            ++position;
        }
        return Long.valueOf(seed).longValue();
    }

    private String getPrevMovesFromString() {
        int position = 0;
        while (position < totalValidInput.length() && Character.isDigit(totalValidInput.charAt(position))) {
            ++position;
        }
        return totalValidInput.substring(position);
    }

    public void newGame() {
        long seed = getSeedFromUser();
        startGame(seed, null);
    }

    private void setUpHUD() {
        this.hud = new HUD();
        this.mouseX = (int) StdDraw.mouseX();
        this.mouseY = (int) StdDraw.mouseY();
        updateHUD(false);
    }

    private void updateHUD(boolean mandotory) {
        hud.setBombNumber(w.getBombNumber());
        int x = (int) StdDraw.mouseX();
        int y = (int) StdDraw.mouseY();
        if (this.mouseX != x || this.mouseY != y || mandotory) {
            if (x >= 0 && x < X && y >= 0 && y < Y) {
                if (!showMap) {
                    if (!hud.getTileDescription().equals(w.getTiles()[x][y].description())) {
                        hud.setTileDescription(w.getTiles()[x][y].description());
                        refresh = true;
                    }
                } else {
                    if (!hud.getTileDescription().equals(w.getTilesWithMap()[x][y].description())) {
                        hud.setTileDescription(w.getTilesWithMap()[x][y].description());
                        refresh = true;
                    }
                }
            } else {
                if (!hud.getTileDescription().isEmpty()) {
                    hud.setTileDescription("");
                    refresh = true;
                }
            }
            this.mouseX = x;
            this.mouseY = y;
        }
    }

    public void startGame(long seed, String prevMoves) {
        generateWorld(seed);
        preMove(prevMoves);

        TERenderer ter = new TERenderer();
        ter.initialize(X, Y + HUD.HEIGHT); // leave space for HUB
        setUpHUD();
        ter.draw(w.getTiles(), hud);
        showMap = false;
        int finiteStateMachine = -1;
        boolean showRoad = false;
        while (!gameOver) {
            refresh = false;
            updateHUD(false);
            char c = getUserInputForGame();
            switch (c) {
                case 'W': case 'w':
                case 'A': case 'a':
                case 'S': case 's':
                case 'D': case 'd':
                    refresh = true;
                    w.moveAvatar(c);
                    w.moveZombie();
                    totalValidInput += c;
                    break;
                case 'R': case 'r':
                    refresh = true;
                    showRoad = !showRoad;
                    break;
                case 'M': case 'm':
                    refresh = true;
                    showMap = !showMap;
                    updateHUD(true);
                    break;
                case 'J': case 'j':
                    refresh = true;
                    if (w.getBombNumber() > 0) {
                        totalValidInput += c;
                        w.setBomb();
                    }
                    break;
                case ':':
                    refresh = true;
                    finiteStateMachine = 0;
                    break;
                case 'Q': case 'q':
                    refresh = true;
                    if (finiteStateMachine == 0) {
                        saveGame();
                        quitGame();
                    }
                    break;
                default:
                    // Do nothing
            }
            if (refresh) {
                if (showRoad) {
                    if (!showMap) {
                        ter.draw(w.getTilesWithRoad(), hud);
                    } else {
                        ter.draw(w.getTilesWithRoadAndMap(), hud);
                    }
                } else {
                    if (!showMap) {
                        ter.draw(w.getTiles(), hud);
                    } else {
                        ter.draw(w.getTilesWithMap(), hud);
                    }
                }
            }
            gameOver = w.isWorldOver();
        }
        if (w.isHasNewWorld()) {
            gameOver = false;
            startGame(random.nextInt(), "");
        } else {
            loseGame();
        }
    }

    private void preMove(String prevMoves) {
        if (prevMoves != null) {
            for (int i = 0; i < prevMoves.length(); ++i) {
                if (prevMoves.charAt(i) == 'J' || prevMoves.charAt(i) == 'j') {
                    if (w.getBombNumber() > 0) {
                        w.setBomb();
                        continue;
                    }
                }
                w.moveAvatar(prevMoves.charAt(i));
                w.moveZombie();
                if (w.isHasNewWorld()) {
                    startGame(random.nextInt(), prevMoves.substring(i + 1));
                    return;
                }
            }
        }
    }

    public void generateWorld(long seed) {
        random = new Random(seed);
        w = new World(X, Y, random.nextInt());
    }

    public void displaySeedPage(String input) {
        StdDraw.clear(Color.BLACK);
        StdDraw.setPenColor(Color.WHITE);
        Font fontBig = new Font("Monaco", Font.BOLD, TITLE_FONT);
        StdDraw.setFont(fontBig);
        StdDraw.text(X / 2, Y / 3 * 2,
                "Enter the seed, then s to start");
        Font fontSmall = new Font("Monaco", Font.BOLD, SUBTITLE_FONT);
        StdDraw.setFont(fontSmall);
        StdDraw.text(X / 2, Y / 3, input);
        StdDraw.show();
    }

    public void saveGame() {
        File f = new File(GAME_PATH);
        if (!f.exists()) {
            try {
                f.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        FileUtils.writeFile(GAME_PATH, totalValidInput);
    }

    public void loadGame() {
        setTotalValidInput(FileUtils.readFile(GAME_PATH));
        long seed = getSeedFromString();
        String prevMoves = getPrevMovesFromString();
        startGame(seed, prevMoves);
    }

    public void setTotalValidInput(String input) {
        this.totalValidInput = input;
    }

    public String getGamePath() {
        return this.GAME_PATH;
    }

    public void loseGame() {
        displayLoseScreen();
        StdDraw.pause(TIME);
        this.totalValidInput = "";
        this.gameOver = false;
        setUpMenu();
        StdDraw.pause(TIME);
        play();
    }

    private void displayLoseScreen() {
        StdDraw.clear(Color.BLACK);
        StdDraw.setPenColor(Color.WHITE);
        Font fontBig = new Font("Monaco", Font.BOLD, TITLE_FONT);
        StdDraw.setFont(fontBig);
        StdDraw.text(X / 2, Y / 2, "Game Over!");
        StdDraw.show();
    }

    public void quitGame() {
        System.exit(0);
    }

    public World getW() {
        return w;
    }

}

package core;

import tileengine.TETile;
import tileengine.Tileset;
import utils.FileUtils;

public class AutograderBuddy {

    /**
     * Simulates a game, but doesn't render anything or call any StdDraw
     * methods. Instead, returns the world that would result if the input string
     * had been typed on the keyboard.
     * <p>
     * Recall that strings ending in ":q" should cause the game to quit and
     * save. To "quit" in this method, save the game to a file, then just return
     * the TETile[][]. Do not call System.exit(0) in this method.
     *
     * @param input the input string to feed to your program
     * @return the 2D TETile[][] representing the state of the world
     */
    public static TETile[][] getWorldFromInput(String input) {
        ZombieSiege game = new ZombieSiege();
        char c = input.charAt(0);
        String seed = "";
        switch (c) {
            case 'N':
            case 'n':
                seed = extractSeedFromInput(input);
                game.generateWorld(Long.parseLong(seed));
                input = input.substring(seed.length() + 2);
                break;
            case 'L':
            case 'l':
                String preInput = FileUtils.readFile(game.getGamePath());
                seed = extractSeedFromInput(preInput);
                game.generateWorld(Long.parseLong(seed));
                if (input.length() > 1) {
                    input = preInput.substring(seed.length() + 1, preInput.length() - 2) + input.substring(1);
                } else {
                    input = preInput.substring(seed.length() + 1, preInput.length() - 2);
                }
                break;
            default:
                // Do nothing
        }

        for (int i = 0; i < input.length(); i++) {
            if (input.charAt(i) == ':' && (input.charAt(i + 1) == 'q' || input.charAt(i + 1) == 'Q')) {
                game.setTotalValidInput("N" + seed + input);
                game.saveGame();
                break;
            }
            game.getW().moveAvatar(input.charAt(i));
        }

        if (game.getW() == null) {
            return null;
        }
        return game.getW().getTiles();
    }

    private static String extractSeedFromInput(String input) {
        StringBuilder seed = new StringBuilder();

        for (int i = 0; i < input.length(); i++) {
            if (input.charAt(i) == 'N' || input.charAt(i) == 'n') {
                for (int j = i + 1; j < input.length(); j++) {
                    char currentChar = input.charAt(j);
                    if (currentChar == 'S' || currentChar == 's') {
                        break;
                    }
                    if (Character.isDigit(currentChar)) {
                        seed.append(currentChar);
                    }
                }
                break;
            }
        }

        if (seed.length() == 0) {
            seed = new StringBuilder("2048"); // Default seed.
        }

        return seed.toString();
    }

    /**
     * Used to tell the autograder which tiles are the floor/ground (including
     * any lights/items resting on the ground). Change this
     * method if you add additional tiles.
     */
    public static boolean isGroundTile(TETile t) {
        return t.character() == Tileset.FLOOR.character()
                || t.character() == Tileset.AVATAR.character()
                || t.character() == Tileset.FLOWER.character();
    }

    /**
     * Used to tell the autograder while tiles are the walls/boundaries. Change
     * this method if you add additional tiles.
     */
    public static boolean isBoundaryTile(TETile t) {
        return t.character() == Tileset.WALL.character()
                || t.character() == Tileset.LOCKED_DOOR.character()
                || t.character() == Tileset.UNLOCKED_DOOR.character();
    }
}

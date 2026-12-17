
package bombastic.game.arena;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import bombastic.game.entities.Entity;
import bombastic.game.entities.Floor;
import bombastic.game.entities.Wall;
import bombastic.game.graphics.ImageStride;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Arena {

    public static final int COLUMNS = 15;
    public static final int ROWS = 13;
    public static final int TILE_SIZE = 48;

    private final List<Entity> entities = new ArrayList<>();

    private final ImageStride grassStride;
    private final ImageStride wallStride;
    private final ImageStride crateStride;

    private final Random random = new Random();

    private final char[][] layout = {
        "###############".toCharArray(),
        "#.............#".toCharArray(),
        "#.#.#.#.#.#.#.#".toCharArray(),
        "#.............#".toCharArray(),
        "#.#.#.#.#.#.#.#".toCharArray(),
        "#.............#".toCharArray(),
        "#.#.#.#.#.#.#.#".toCharArray(),
        "#.............#".toCharArray(),
        "#.#.#.#.#.#.#.#".toCharArray(),
        "#.............#".toCharArray(),
        "#.#.#.#.#.#.#.#".toCharArray(),
        "#.............#".toCharArray(),
        "###############".toCharArray()
    };

    private final double crateChance;

    public Arena() {
        this("Arena 1");
    }

    public Arena(String arenaName) {

        switch (arenaName) {
            case "Arena 2":
                crateChance = 0.30;
                break;
            case "Arena 3":
                crateChance = 0.85;
                break;
            case "Arena 1":
            default:
                crateChance = 0.65;
                break;
        }

        grassStride = loadStaticStride("assets/terrain/grass.png");
        wallStride = loadStaticStride("assets/terrain/wall.png");
        crateStride = loadStaticStride("assets/terrain/crate.png");

        createArena();
    }

    
    private ImageStride loadStaticStride(String path) {
        Image image = new Image("file:" + path);
        return new ImageStride(1.0, new Image[] { image });
    }

    
    private void createArena() {

        entities.clear();

        for (int row = 0; row < ROWS; row++) {

            for (int col = 0; col < COLUMNS; col++) {

                double x = col * TILE_SIZE;
                double y = row * TILE_SIZE;

                // grass under every tile
                entities.add(new Floor(
                        x, y, TILE_SIZE, grassStride
                ));

                char tile = layout[row][col];

                if (tile == '#') {

                    // solid wall
                    entities.add(new Wall(
                            x, y, TILE_SIZE, wallStride, false
                    ));

                } else if (shouldCreateCrate(row, col)) {

                    // breakable crate
                    entities.add(new Wall(
                            x, y, TILE_SIZE, crateStride, true
                    ));
                }
            }
        }
    }

    // leave room around each player
    private boolean shouldCreateCrate(int row, int col) {

        // player 1 starts top left
        if (row <= 3 && col <= 3) {
            return false;
        }

        // player 2 starts bottom right
        if (row >= ROWS - 4 && col >= COLUMNS - 4) {
            return false;
        }

        // random crates for this arena
        return random.nextDouble() < crateChance;
    }

    public List<Entity> getEntities() {
        return entities;
    }

    
    public void render(GraphicsContext gc) {

        for (Entity entity : entities) {
            entity.render(gc);
        }
    }
}

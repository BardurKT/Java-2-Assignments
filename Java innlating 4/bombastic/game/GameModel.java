
package bombastic.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import bombastic.game.arena.Arena;
import bombastic.game.entities.Bomb;
import bombastic.game.entities.Entity;
import bombastic.game.entities.Explosion;
import bombastic.game.entities.Player;
import bombastic.game.entities.Wall;
import bombastic.game.entities.powerups.CapacityPowerUp;
import bombastic.game.entities.powerups.LifePowerUp;
import bombastic.game.entities.powerups.PowerUp;
import bombastic.game.entities.powerups.RangePowerUp;
import bombastic.game.entities.powerups.SpeedPowerUp;
import bombastic.game.graphics.Animatable;
import bombastic.game.graphics.AnimationContainer;
import bombastic.game.graphics.CrateBreakAnimation;
import bombastic.game.graphics.ImageStride;
import javafx.scene.image.Image;

public class GameModel {

    private static final double PLAYER_SIZE = 32;
    private static final double PLAYER_SPEED = 150;
    private static final double POWERUP_SIZE = 32;
    private static final double POWERUP_DROP_CHANCE = 0.30;

    private final Arena arena;

    private final Player player1;
    private final Player player2;

    private final List<Bomb> bombs = new ArrayList<>();
    private final List<Explosion> explosions = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private final AnimationContainer<Animatable> animations = new AnimationContainer<>();

    private final Image[] bombImages;
    private final Image[] explosionImages;
    private final Image[] crateBreakImages;

    private final ImageStride capacityStride;
    private final ImageStride rangeStride;
    private final ImageStride speedStride;
    private final ImageStride lifeStride;

    private final Random random = new Random();

    private final ExecutorService collisionExecutor =
            Executors.newFixedThreadPool(2);

    private boolean gameOver = false;
    private String winner = "";

    // start with Arena 1
    public GameModel() {
        this("Arena 1");
    }

    
    public GameModel(String arenaName) {

        arena = new Arena(arenaName);

        bombImages = loadFrames("/assets/bombs/bomb_", 5);
        explosionImages = loadFrames("/assets/explosions/explosion_", 7);
        crateBreakImages = loadFrames("/assets/crate_break/crate_break_0", 8);

        capacityStride = loadStaticStride("/assets/powerups/capacity.png");
        rangeStride = loadStaticStride("/assets/powerups/range.png");
        speedStride = loadStaticStride("/assets/powerups/speed.png");
        lifeStride = loadStaticStride("/assets/powerups/life.png");

        player1 = new Player(
                "Player 1", 48, 48, PLAYER_SIZE, PLAYER_SPEED,
                loadPlayerAnimation("blue", "up"),
                loadPlayerAnimation("blue", "down"),
                loadPlayerAnimation("blue", "left"),
                loadPlayerAnimation("blue", "right"));

        player2 = new Player(
                "Player 2",
                (15 - 2) * 48, (13 - 2) * 48,
                PLAYER_SIZE, PLAYER_SPEED,
                loadPlayerAnimation("red", "up"),
                loadPlayerAnimation("red", "down"),
                loadPlayerAnimation("red", "left"),
                loadPlayerAnimation("red", "right"));
    }

    private Image[] loadFrames(String pathPrefix, int frameCount) {
        Image[] frames = new Image[frameCount];
        for (int i = 0; i < frameCount; i++) {
            String path = pathPrefix + i + ".png";
            frames[i] = new Image(getClass().getResourceAsStream(path));
        }
        return frames;
    }

    private ImageStride loadPlayerAnimation(String color, String direction) {
        String pathPrefix = "/assets/players/" + color + "_" + direction + "_";
        return new ImageStride(0.1, loadFrames(pathPrefix, 4));
    }

    private ImageStride loadStaticStride(String path) {
        Image image = new Image(getClass().getResourceAsStream(path));
        return new ImageStride(1.0, new Image[] { image });
    }

    public Arena getArena() {
        return arena;
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    public List<Bomb> getBombs() {
        return bombs;
    }

    public List<Explosion> getExplosions() {
        return explosions;
    }

    public List<PowerUp> getPowerUps() {
        return powerUps;
    }

    public AnimationContainer<Animatable> getAnimations() {
        return animations;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public String getWinner() {
        return winner;
    }

    public void placeBomb(Player player) {

        if (gameOver || collisionExecutor.isShutdown() || !player.canPlaceBomb()) {
            return;
        }

        double tileSize = Arena.TILE_SIZE;

        double tileX = Math.floor(
                (player.getX() + player.getWidth() / 2) / tileSize) * tileSize;

        double tileY = Math.floor(
                (player.getY() + player.getHeight() / 2) / tileSize) * tileSize;

        for (Bomb bomb : bombs) {
            if (bomb.getX() == tileX && bomb.getY() == tileY) {
                return;
            }
        }

        // Each bomb starts at frame zero, but shares the same images.
        ImageStride bombStride = new ImageStride(0.4, bombImages);
        bombStride.setLooping(false);
        Bomb bomb = new Bomb(
                tileX, tileY, tileSize,
                bombStride, player, player.getExplosionRange());

        bombs.add(bomb);
        player.placeBomb();

        // The bomb may land in a blast that's already active.
        for (Explosion explosion : explosions) {
            if (explosion.isOccupying() && CollisionDetection.aabb(bomb, explosion)) {
                explosion.interact(bomb);
                break;
            }
        }
    }

    public void shutdown() {
        collisionExecutor.shutdown();
    }

    public void update(double dt)
            throws InterruptedException, ExecutionException {

        if (gameOver || collisionExecutor.isShutdown()) {
            return;
        }

        // walls and bombs block players
        List<Entity> obstacles = new ArrayList<>(arena.getEntities());
        obstacles.addAll(bombs);

        player1.update(dt, obstacles);
        player2.update(dt, obstacles);

        checkPowerUpCollisions();

        for (Bomb bomb : bombs) {
            bomb.update(dt);
        }

        // Only explosions from earlier frames should age by dt.
        for (Explosion explosion : explosions) {
            explosion.update(dt);
        }

        explosions.removeIf(Explosion::isFinished);

        processDetonations();
        checkExplosionCollisions();
        checkGameOver();
    }

    private void checkPowerUpCollisions() {

        for (PowerUp powerUp : powerUps) {

            if (!powerUp.isOccupying()) {
                continue;
            }

            if (CollisionDetection.aabb(player1, powerUp)) {
                powerUp.interact(player1);
            }

            if (CollisionDetection.aabb(player2, powerUp)) {
                powerUp.interact(player2);
            }
        }

        powerUps.removeIf(powerUp -> !powerUp.isOccupying());
    }

    private void spawnPowerUp(double tileX, double tileY) {

        if (random.nextDouble() >= POWERUP_DROP_CHANCE) {
            return;
        }

        double offset = (Arena.TILE_SIZE - POWERUP_SIZE) / 2;

        double x = tileX + offset;
        double y = tileY + offset;

        PowerUp powerUp;

        switch (random.nextInt(4)) {

            case 0:
                powerUp = new CapacityPowerUp(x, y, POWERUP_SIZE, capacityStride);
                break;

            case 1:
                powerUp = new RangePowerUp(x, y, POWERUP_SIZE, rangeStride);
                break;

            case 2:
                powerUp = new SpeedPowerUp(x, y, POWERUP_SIZE, speedStride);
                break;

            default:
                powerUp = new LifePowerUp(x, y, POWERUP_SIZE, lifeStride);
                break;
        }

        powerUps.add(powerUp);
    }

    private void processDetonations() {

        boolean chainReaction;

        do {
            chainReaction = false;

            for (Bomb bomb : new ArrayList<>(bombs)) {

                if (!bomb.hasExploded()) {
                    continue;
                }

                createExplosion(bomb);

                bomb.getOwner().bombExploded();
                bombs.remove(bomb);

                chainReaction = true;
            }

        } while (chainReaction);
    }

    private void createExplosion(Bomb bomb) {

        double x = bomb.getX();
        double y = bomb.getY();

        addExplosion(x, y);

        int range = bomb.getExplosionRange();
        double tileSize = Arena.TILE_SIZE;

        spreadExplosion(x, y, 0, -1, range, tileSize);
        spreadExplosion(x, y, 0, 1, range, tileSize);
        spreadExplosion(x, y, -1, 0, range, tileSize);
        spreadExplosion(x, y, 1, 0, range, tileSize);
    }

    private void spreadExplosion(
            double startX, double startY,
            int directionX, int directionY,
            int range, double tileSize) {

        for (int i = 1; i <= range; i++) {

            double tileX = startX + directionX * tileSize * i;
            double tileY = startY + directionY * tileSize * i;

            if (tileX < 0 || tileY < 0
                    || tileX >= Arena.COLUMNS * tileSize
                    || tileY >= Arena.ROWS * tileSize) {
                break;
            }

            Wall hitWall = findWallAt(tileX, tileY);
            if (hitWall != null) {

                // only draw blasts on breakable walls
                if (hitWall.isDestructible()) {
                    Explosion explosion = addExplosion(tileX, tileY);
                    explosion.interact(hitWall);

                    animations.addAnimation(new CrateBreakAnimation(
                            tileX, tileY, tileSize, crateBreakImages));
                    spawnPowerUp(tileX, tileY);
                }

                // walls stop the blast
                break;
            }

            
            Explosion explosion = addExplosion(tileX, tileY);

            // set off nearby bombs
            for (Bomb otherBomb : bombs) {

                if (otherBomb.isOccupying()
                        && otherBomb.getX() == tileX
                        && otherBomb.getY() == tileY) {

                    explosion.interact(otherBomb);
                }
            }
        }
    }

    private Wall findWallAt(double tileX, double tileY) {
        for (Entity entity : arena.getEntities()) {
            if (entity instanceof Wall && entity.isOccupying()
                    && entity.getX() == tileX && entity.getY() == tileY) {
                return (Wall) entity;
            }
        }
        return null;
    }

    private Explosion addExplosion(double x, double y) {

        ImageStride explosionStride = new ImageStride(0.5 / 7.0, explosionImages);
        explosionStride.setLooping(false);

        Explosion explosion = new Explosion(
                x, y, Arena.TILE_SIZE, explosionStride);

        explosions.add(explosion);

        return explosion;
    }

    private void checkExplosionCollisions()
            throws InterruptedException, ExecutionException {

        if (explosions.isEmpty()) {
            return;
        }

        Callable<Explosion> player1Search =
                () -> findExplosionHittingPlayer(player1);

        Callable<Explosion> player2Search =
                () -> findExplosionHittingPlayer(player2);

        // Start both searches before waiting for the results.
        Future<Explosion> player1Result = collisionExecutor.submit(player1Search);
        Future<Explosion> player2Result = collisionExecutor.submit(player2Search);

        Explosion explosionForPlayer1 = player1Result.get();
        Explosion explosionForPlayer2 = player2Result.get();

        if (explosionForPlayer1 != null) {
            explosionForPlayer1.interact(player1);
        }

        if (explosionForPlayer2 != null) {
            explosionForPlayer2.interact(player2);
        }
    }

    private Explosion findExplosionHittingPlayer(Player player) {

        for (Explosion explosion : explosions) {

            if (!explosion.isOccupying()) {
                continue;
            }

            if (CollisionDetection.aabb(player, explosion)) {
                return explosion;
            }
        }

        return null;
    }

    private void checkGameOver() {
        if (!player1.isDead() && !player2.isDead()) {
            return;
        }

        gameOver = true;
        if (player1.isDead() && player2.isDead()) {
            winner = "Draw";
        } else if (player1.isDead()) {
            winner = "Player 2 Wins!";
        } else {
            winner = "Player 1 Wins!";
        }
    }
}

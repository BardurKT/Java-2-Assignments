
package bombastic.game.entities;

import bombastic.game.CollisionDetection;
import bombastic.game.graphics.ImageStride;
import javafx.scene.canvas.GraphicsContext;

import java.util.List;

public class Player extends Entity {

    private enum Direction { UP, DOWN, LEFT, RIGHT }

    private final String playerName;
    private final ImageStride upAnimation;
    private final ImageStride downAnimation;
    private final ImageStride leftAnimation;
    private final ImageStride rightAnimation;
    private Direction direction = Direction.DOWN;

    private int lives = 3;
    private int maxBombs = 1;
    private int activeBombs = 0;
    private int explosionRange = 2;

    private double speed;
    private double invulnerabilityTimer = 0;

    private static final double INVULNERABILITY_DURATION = 1.0;

    private boolean movingUp;
    private boolean movingDown;
    private boolean movingLeft;
    private boolean movingRight;

    public Player(String playerName, double x, double y,
                  double size, double speed,
                  ImageStride upAnimation, ImageStride downAnimation,
                  ImageStride leftAnimation, ImageStride rightAnimation) {
        super(x, y, size, size, downAnimation);
        this.playerName = playerName;
        this.speed = speed;
        this.upAnimation = upAnimation;
        this.downAnimation = downAnimation;
        this.leftAnimation = leftAnimation;
        this.rightAnimation = rightAnimation;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getLives() {
        return lives;
    }

    public boolean isDead() {
        return lives <= 0;
    }

    public boolean isInvulnerable() {
        return invulnerabilityTimer > 0;
    }

    public boolean canPlaceBomb() {
        return activeBombs < maxBombs && !isDead();
    }

    public void placeBomb() {
        if (canPlaceBomb()) {
            activeBombs++;
        }
    }

    public void bombExploded() {
        if (activeBombs > 0) {
            activeBombs--;
        }
    }

    public void loseLife() {
        if (isDead() || isInvulnerable()) {
            return;
        }

        lives--;
        invulnerabilityTimer = INVULNERABILITY_DURATION;
    }

    public void addLife() {
        lives++;
    }

    public int getExplosionRange() {
        return explosionRange;
    }

    public void increaseBombCapacity() {
        maxBombs++;
    }

    public void increaseExplosionRange() {
        explosionRange++;
    }

    public void increaseSpeed() {
        speed += 20;
    }

    public void setMovingUp(boolean moving) {
        movingUp = moving;
    }

    public void setMovingDown(boolean moving) {
        movingDown = moving;
    }

    public void setMovingLeft(boolean moving) {
        movingLeft = moving;
    }

    public void setMovingRight(boolean moving) {
        movingRight = moving;
    }

    @Override
    public void update(double dt) {
        updateInvulnerability(dt);
    }

    public void update(double dt, List<Entity> obstacles) {
        updateInvulnerability(dt);

        if (isDead()) return;

        double dx = 0;
        double dy = 0;

        if (movingUp) dy--;
        if (movingDown) dy++;
        if (movingLeft) dx--;
        if (movingRight) dx++;

        // same speed when moving diagonally
        if (dx != 0 && dy != 0) {
            double length = Math.sqrt(dx * dx + dy * dy);
            dx /= length;
            dy /= length;
        }

        double moveX = dx * speed * dt;
        double moveY = dy * speed * dt;
        double oldX = x;
        double oldY = y;

        // check each direction on its own
        if (!collides(x + moveX, y, obstacles)) {
            x += moveX;
        }

        if (!collides(x, y + moveY, obstacles)) {
            y += moveY;
        }

        if (x != oldX || y != oldY) {
            faceDirection(x - oldX, y - oldY);
            imageStride.update(dt);
        } else {
            // Face the wall without walking in place.
            faceDirection(dx, dy);
            imageStride.reset();
        }
    }

    private void faceDirection(double dx, double dy) {
        Direction nextDirection = direction;

        // Horizontal movement takes priority on diagonals.
        if (dx < 0) {
            nextDirection = Direction.LEFT;
        } else if (dx > 0) {
            nextDirection = Direction.RIGHT;
        } else if (dy < 0) {
            nextDirection = Direction.UP;
        } else if (dy > 0) {
            nextDirection = Direction.DOWN;
        }

        if (nextDirection == direction) {
            return;
        }

        direction = nextDirection;
        switch (direction) {
            case UP:
                imageStride = upAnimation;
                break;
            case DOWN:
                imageStride = downAnimation;
                break;
            case LEFT:
                imageStride = leftAnimation;
                break;
            case RIGHT:
                imageStride = rightAnimation;
                break;
        }
        imageStride.reset();
    }

    private void updateInvulnerability(double dt) {
        if (invulnerabilityTimer > 0) {
            invulnerabilityTimer -= dt;

            if (invulnerabilityTimer < 0) {
                invulnerabilityTimer = 0;
            }
        }
    }

    private boolean collides(double nextX, double nextY,
                             List<Entity> obstacles) {

        for (Entity obstacle : obstacles) {

            if (!obstacle.isOccupying()) continue;

            // Let either player leave a bomb they already overlap.
            if (obstacle instanceof Bomb && CollisionDetection.aabb(this, obstacle)) {
                continue;
            }

            if (CollisionDetection.aabb(this, nextX, nextY, obstacle)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isOccupying() {
        return !isDead();
    }

    @Override
    public void interact(Entity entity) {
        if (entity instanceof Explosion) {
            loseLife();
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!isDead() && imageStride != null) {
            imageStride.render(gc, x, y, width, height);
        }
    }
}

package bombastic.game;

import bombastic.game.entities.Entity;

public class CollisionDetection {

    public static boolean aabb(Entity a, Entity b) {
        return aabb(a, a.getX(), a.getY(), b);
    }

    // Check a proposed position without moving the entity.
    public static boolean aabb(Entity moving, double nextX, double nextY,
                               Entity obstacle) {
        return nextX < obstacle.getX() + obstacle.getWidth()
                && nextX + moving.getWidth() > obstacle.getX()
                && nextY < obstacle.getY() + obstacle.getHeight()
                && nextY + moving.getHeight() > obstacle.getY();
    }
}

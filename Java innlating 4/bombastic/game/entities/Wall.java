
package bombastic.game.entities;

import bombastic.game.graphics.ImageStride;
import javafx.scene.canvas.GraphicsContext;

public class Wall extends Entity {

    private final boolean destructible;
    private boolean destroyed;

    public Wall(
            double x,
            double y,
            double size,
            ImageStride imageStride,
            boolean destructible
    ) {
        super(x, y, size, size, imageStride);

        this.destructible = destructible;
        destroyed = false;
    }

    public boolean isDestructible() {
        return destructible;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    public void destroy() {
        if (destructible) {
            destroyed = true;
        }
    }

    @Override
    public boolean isOccupying() {
        return !destroyed;
    }

    @Override
    public void interact(Entity entity) {
        if (entity instanceof Explosion) {
            destroy();
        }
    }

    @Override
    public void update(double dt) {
        // walls stay still
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!destroyed && imageStride != null) {
            imageStride.render(gc, x, y, width, height);
        }
    }
}


package bombastic.game.entities;

import bombastic.game.graphics.ImageStride;
import javafx.scene.canvas.GraphicsContext;

public class Explosion extends Entity {

    private static final double EXPLOSION_DURATION = 0.5;

    private double timer;
    private boolean finished;

    public Explosion(double x, double y, double size, ImageStride imageStride) {
        super(x, y, size, size, imageStride);

        timer = 0;
        finished = false;
    }

    public boolean isFinished() {
        return finished;
    }

    @Override
    public boolean isOccupying() {
        return !finished;
    }

    @Override
    public void interact(Entity entity) {
        if (entity == this || finished) {
            return;
        }

        // let each thing react
        entity.interact(this);
    }

    @Override
    public void update(double dt) {
        if (finished) {
            return;
        }

        imageStride.update(dt);
        timer += dt;

        if (timer >= EXPLOSION_DURATION) {
            finished = true;
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!finished && imageStride != null) {
            imageStride.render(gc, x, y, width, height);
        }
    }
}

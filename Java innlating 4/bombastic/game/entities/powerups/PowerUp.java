
package bombastic.game.entities.powerups;

import bombastic.game.entities.Entity;
import bombastic.game.graphics.ImageStride;
import javafx.scene.canvas.GraphicsContext;

public abstract class PowerUp extends Entity {

    protected boolean collected = false;

    public PowerUp(double x, double y, double size, ImageStride imageStride) {
        super(x, y, size, size, imageStride);
    }

    @Override
    public boolean isOccupying() {
        return !collected;
    }

    protected void collect() {
        collected = true;
    }

    @Override
    public void update(double dt) {
        // power-ups stay still
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!collected && imageStride != null) {
            imageStride.render(gc, x, y, width, height);
        }
    }
}

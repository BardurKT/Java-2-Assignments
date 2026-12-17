
package bombastic.game.entities;

import bombastic.game.graphics.ImageStride;
import javafx.scene.canvas.GraphicsContext;

public class Floor extends Entity {

    public Floor(double x, double y, double size, ImageStride imageStride) {
        super(x, y, size, size, imageStride);
    }

    @Override
    public boolean isOccupying() {
        return false;
    }

    @Override
    public void interact(Entity entity) {
        // floor does nothing here
    }

    @Override
    public void update(double dt) {
        // floor stays the same
    }

    @Override
    public void render(GraphicsContext gc) {
        if (imageStride != null) {
            imageStride.render(gc, x, y, width, height);
        }
    }
}

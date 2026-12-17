
package bombastic.game.entities;

import bombastic.game.graphics.ImageStride;
import javafx.scene.canvas.GraphicsContext;

public abstract class Entity {

    protected double x;
    protected double y;

    protected double width;
    protected double height;

    protected ImageStride imageStride;

    public Entity(double x, double y, double width, double height, ImageStride imageStride) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.imageStride = imageStride;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public abstract boolean isOccupying();

    public abstract void interact(Entity entity);

    public abstract void update(double dt);

    public abstract void render(GraphicsContext gc);
}

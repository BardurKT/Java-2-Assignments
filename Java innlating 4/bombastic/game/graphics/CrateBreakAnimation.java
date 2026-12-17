package bombastic.game.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class CrateBreakAnimation implements Animatable {

    private static final double TIME_PER_FRAME = 0.075;

    private final double x;
    private final double y;
    private final double size;
    private final ImageStride imageStride;
    private final double duration;
    private final long startTime;
    private double lastRenderTime = 0;

    public CrateBreakAnimation(double x, double y, double size, Image[] images) {
        this.x = x;
        this.y = y;
        this.size = size;

        imageStride = new ImageStride(TIME_PER_FRAME, images);
        imageStride.setLooping(false);
        duration = images.length * TIME_PER_FRAME;
        startTime = System.nanoTime();
    }

    private double elapsedSeconds() {
        return (System.nanoTime() - startTime) / 1_000_000_000.0;
    }

    @Override
    public void renderAnimation(GraphicsContext gc) {
        double elapsed = elapsedSeconds();
        double dt = elapsed - lastRenderTime;
        lastRenderTime = elapsed;

        imageStride.update(dt);
        imageStride.render(gc, x, y, size, size);
    }

    @Override
    public boolean isActive() {
        return elapsedSeconds() < duration;
    }
}

package bombastic.game.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class ImageStride {

    private final Image[] images;
    private final double timePerImage;

    private int currentFrame;
    private double timer;
    private boolean looping = true;

    public ImageStride(double timePerImage, Image[] images) {
        if (images == null || images.length == 0) {
            throw new IllegalArgumentException("At least one image is required.");
        }
        if (timePerImage <= 0) {
            throw new IllegalArgumentException("Time per image must be positive.");
        }

        this.images = images;
        this.timePerImage = timePerImage;
        reset();
    }

    public void setLooping(boolean looping) {
        this.looping = looping;
    }

    public void update(double dt) {
        if (images.length == 1) {
            return;
        }

        timer += dt;

        // A slow frame can cover more than one image.
        while (timer >= timePerImage) {
            timer -= timePerImage;
            if (!looping && currentFrame == images.length - 1) {
                return;
            }
            currentFrame++;

            if (currentFrame == images.length) {
                currentFrame = 0;
            }
        }
    }

    public void reset() {
        currentFrame = 0;
        timer = 0;
    }

    public void render(GraphicsContext gc, double x, double y,
                       double width, double height) {
        gc.drawImage(images[currentFrame], x, y, width, height);
    }
}

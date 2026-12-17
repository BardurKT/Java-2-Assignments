package bombastic.game.graphics;

import javafx.scene.canvas.GraphicsContext;

public interface Animatable {
    public void renderAnimation(GraphicsContext gc);
    public boolean isActive();
}

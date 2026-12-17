package bombastic.game.graphics;

import java.util.ArrayList;

import javafx.scene.canvas.GraphicsContext;

public class AnimationContainer<T extends Animatable> {

    private final ArrayList<T> animations = new ArrayList<>();

    public void addAnimation(T animation) {
        animations.add(animation);
    }

    public void renderAnimations(GraphicsContext gc) {
        // Go backwards so removing an animation won't skip the next one.
        for (int i = animations.size() - 1; i >= 0; i--) {
            T animation = animations.get(i);

            if (animation.isActive()) {
                animation.renderAnimation(gc);
            } else {
                animations.remove(i);
            }
        }
    }
}

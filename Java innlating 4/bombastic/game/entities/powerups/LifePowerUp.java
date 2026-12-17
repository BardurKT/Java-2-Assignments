
package bombastic.game.entities.powerups;

import bombastic.game.entities.Entity;
import bombastic.game.entities.Player;
import bombastic.game.graphics.ImageStride;

public class LifePowerUp extends PowerUp {

    public LifePowerUp(double x, double y, double size, ImageStride imageStride) {
        super(x, y, size, imageStride);
    }

    @Override
    public void interact(Entity entity) {
        if (!collected && entity instanceof Player) {
            Player player = (Player) entity;
            player.addLife();
            collect();
        }
    }
}

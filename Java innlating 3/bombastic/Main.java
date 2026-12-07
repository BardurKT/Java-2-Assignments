
package bombastic;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    private Controller controller;

    @Override
    public void start(Stage stage) {

        
        stage.setWidth(780);
        stage.setHeight(720);
        stage.centerOnScreen();

        
        // Main owns the window
        controller = new Controller((Scene scene, String title) -> {

            boolean wasFullScreen = stage.isFullScreen();
            boolean wasMaximized = stage.isMaximized();

            double width = stage.getWidth();
            double height = stage.getHeight();
            double x = stage.getX();
            double y = stage.getY();

            
            stage.setScene(scene);
            stage.setTitle(title);
            stage.show();

            // keep the old window size
            Platform.runLater(() -> {

                if (wasFullScreen) {
                    stage.setFullScreen(true);

                } else if (wasMaximized) {
                    stage.setMaximized(true);

                } else {
                    stage.setWidth(width);
                    stage.setHeight(height);
                    stage.setX(x);
                    stage.setY(y);
                }

                stage.toFront();
                stage.requestFocus();
            });
        });
    }

    @Override
    public void stop() {
        if (controller != null) {
            controller.shutdown();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

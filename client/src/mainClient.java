

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class mainClient extends Application {



    @Override
    public void start (Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(
                getClass().getResource("resources/login/Login.fxml")
        );

    Scene scene = new Scene(root, 400,400);
    primaryStage.setTitle("S-Emulator - Login");
    primaryStage.setScene(scene);
    primaryStage.show();
    }


    public static void main(String[] args) {
        launch(args);
    }

}

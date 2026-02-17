package proje;

import javafx.application.Application;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class Game extends Application {

    static int level = 1;
	static IntegerProperty money = new SimpleIntegerProperty();
	static IntegerProperty lives = new SimpleIntegerProperty();
	static Level currentLevel;
    
    @Override
    public void start(Stage stage) {

        startScene(stage);
        stage.setTitle("Tower Game");
        stage.show();
    }

    public static void startScene(Stage stage) {
        StackPane startPane = new StackPane();
		startPane.setStyle("-fx-background-color: #fff4dc;");
		Label startYazisi = new Label("Start Game");
		startYazisi.setFont(Font.font("Arial", FontWeight.BOLD, 23));
		startYazisi.setStyle("-fx-background-color: #f2d79c; " + "-fx-background-radius: 10; -fx-border-color: #8b4513; " + "-fx-border-width: 0.2; " + "-fx-border-radius: 10; ");
		startYazisi.setPadding(new Insets(40, 70, 40, 70));
		startPane.getChildren().addAll(startYazisi);

        startYazisi.setOnMouseClicked(e -> {
			money.set(80);
			lives.set(5);
            currentLevel = new Level(level);
			stage.setScene(currentLevel.startMap(stage));
			currentLevel.mapStartingAnimation(stage);
		});

        Scene startScene = new Scene(startPane, 1280, 720);
        stage.setScene(startScene);
    }

    public static void nextLevelScene(Stage stage) {
        StackPane nextLevelEkrani = new StackPane();

		nextLevelEkrani.setStyle("-fx-background-color: #fff4dc;");
		Label nextLevelYazisi = new Label("Continue to Next Level");
		nextLevelYazisi.setFont(Font.font("Arial", FontWeight.BOLD, 20));
		nextLevelYazisi.setStyle("-fx-background-color: #f2d79c; " + "-fx-background-radius: 10; "
				+ "-fx-border-color: #8b4513; " + "-fx-border-width: 0.2; " + "-fx-border-radius: 10; ");
		nextLevelYazisi.setPadding(new Insets(20, 40, 20, 40));
		Label wonYazisi = new Label("You won!");
		wonYazisi.setFont(Font.font("Arial", 23));
		wonYazisi.setPadding(new Insets(0, 0, 20, 0));

		nextLevelYazisi.setOnMouseClicked(e -> {
			currentLevel.waveTimeline.stop();
            Tower.removeTowers();
			Enemy.removeEnemies();
            currentLevel = new Level(++level);
			stage.setScene(currentLevel.startMap(stage));
			currentLevel.mapStartingAnimation(stage);
		});
		VBox vbox = new VBox();

		vbox.setAlignment(Pos.CENTER);
		vbox.getChildren().addAll(wonYazisi, nextLevelYazisi);
		nextLevelEkrani.getChildren().addAll(vbox);

		Scene nextLevelScene = new Scene(nextLevelEkrani, 1280, 720);
		stage.setScene(nextLevelScene);
    }


    public static void gameOverScene(Stage stage) {
        StackPane gameOverEkrani = new StackPane();

		gameOverEkrani.setStyle("-fx-background-color: #fff4dc;");
		Label menuYazisi = new Label("Back to Main Menu");
		menuYazisi.setFont(Font.font("Arial", FontWeight.BOLD, 20));
		menuYazisi.setStyle("-fx-background-color: #f2d79c; " + "-fx-background-radius: 10; "
				+ "-fx-border-color: #8b4513; " + "-fx-border-width: 0.2; " + "-fx-border-radius: 10; ");
		menuYazisi.setPadding(new Insets(20, 40, 20, 40));
		Label gameOverYazisi = new Label("Game Over!");
		gameOverYazisi.setFont(Font.font("Arial", 23));
		gameOverYazisi.setPadding(new Insets(0, 0, 20, 0));

		menuYazisi.setOnMouseClicked(e -> {
			currentLevel.waveTimeline.stop();
			Tower.removeTowers();
			Enemy.removeEnemies();
			level = 1;
			lives.set(5);
			money.set(80);
			startScene(stage);
		});
		VBox vbox = new VBox();

		vbox.setAlignment(Pos.CENTER);
		vbox.getChildren().addAll(gameOverYazisi, menuYazisi);
		gameOverEkrani.getChildren().addAll(vbox);

		Scene startScene = new Scene(gameOverEkrani, 1280, 720);
		stage.setScene(startScene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}

package proje;

import java.io.File;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

import javafx.stage.Stage;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.util.Duration;
import proje.towers.LazerTower;
import proje.towers.MissileLaunchTower;
import proje.towers.SingleShotTower;
import proje.towers.TripleShotTower;
import javafx.scene.Scene;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

public class Level {

    Scene gameScene;
    Pane pane = new Pane();
    GridPane mapPane = new GridPane();
    static Random random = new Random();
    String levelFile;
    int[][] levelMap;
    int W;
    int H;
    Polyline path = new Polyline();
    int pathLength;
    double size = 40;
    IntegerProperty waveCount = new SimpleIntegerProperty();
    double enemySpeed = 1; // cells per second
    BooleanProperty wavesFinished = new SimpleBooleanProperty(false);

    ArrayList<double[]> waves = new ArrayList<>();
    Timeline waveTimeline = new Timeline();

    public Level(int number) {

        levelFile = "src\\proje\\levels\\level" + number + ".txt";

        try {
            Scanner input = new Scanner(new File(levelFile));
            W = Integer.parseInt((input.nextLine().split(":"))[1]);
            H = Integer.parseInt((input.nextLine().split(":"))[1]);

            levelMap = new int[W][H];

            while (true) {
                String l = input.nextLine();

                if (l.equals("WAVE_DATA:"))
                    break;

                String[] s = l.split(",");
                levelMap[Integer.parseInt(s[0])][Integer.parseInt(s[1])]++;
            }
            while (input.hasNext()) {
                String[] s = input.nextLine().split(", ");
                waves.add(new double[]{Double.parseDouble(s[0]), Double.parseDouble(s[1]), Double.parseDouble(s[2])});
            }

            input.close();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public Scene startMap(Stage stage) {

        BorderPane borderPane = new BorderPane();

        mapPane.setAlignment(Pos.CENTER);
        borderPane.setStyle("-fx-background-color: #fff4dc;");
        borderPane.setCenter(mapPane);

        VBox rightMap = new VBox(10);
        setRightMap(rightMap, stage);

        borderPane.prefWidthProperty().bind(pane.widthProperty());
        borderPane.prefHeightProperty().bind(pane.heightProperty());

        borderPane.setRight(rightMap);

        pane.getChildren().add(borderPane);

        gameScene = new Scene(pane, 1280, 720);
        return gameScene;
    }

    public void mapStartingAnimation(Stage stage) {
    	
    	
        int[][] map = levelMap;
        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length; col++) {
                Cell cell = new Cell(40, 40);
                cell.setStroke(Color.WHITE);
                if (map[row][col] == 0)
                    cell.setFill(Color.hsb(39 + random.nextDouble() * 10, 0.7, 1));
                else if (map[row][col] == 1) {
                    cell.setFill(Color.web("#f4e0c9"));
                    cell.setEmpty(false);
                }

                cell.setScaleX(0);
                cell.setScaleY(0);
                cell.setOpacity(0);
                mapPane.add(cell, col, row);
                ScaleTransition scaleTransition = new ScaleTransition(Duration.seconds(0.8), cell);
                scaleTransition.setToX(1);
                scaleTransition.setToY(1);
                scaleTransition.setDelay(Duration.seconds(row * 0.1 + col * 0.01));
                scaleTransition.play();
                FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.3), cell);
                fadeTransition.setToValue(1);
                fadeTransition.setDelay(Duration.seconds(row * 0.1 + col * 0.01));
                fadeTransition.play();
            }
        }
        pane.getChildren().add(makePath());

        waveCount.set((int) waves.get(0)[2]);
        EventHandler<ActionEvent> eventHandler = e -> {
            executeWave(0);
        };
        Timeline t = new Timeline(new KeyFrame(Duration.seconds(1.3), eventHandler));
        Timeline endOfWaveTimeline = new Timeline();
        
        wavesFinished.addListener(((observable, oldValue, newValue) -> {
            System.out.println(newValue);
            if (newValue) {    
            	
            	
                EventHandler<ActionEvent> endOfWave = e2 -> {
                    if (Enemy.enemyList.size() == 0) {
                    	
                        Game.nextLevelScene(stage);
                        endOfWaveTimeline.stop();
                    }
                };

                endOfWaveTimeline.getKeyFrames().add(new KeyFrame(Duration.seconds(3), endOfWave));
                endOfWaveTimeline.setCycleCount(Timeline.INDEFINITE);
                endOfWaveTimeline.play();
            }
        }));
        Game.lives.addListener((e -> {
            if (Game.lives.get() <= 0) {
                Game.gameOverScene(stage);
                endOfWaveTimeline.stop();
            }
        }));

        t.play();
    }

    public void setRightMap(VBox rightMap, Stage stage) {
        rightMap.setPadding(new Insets(20));

        Label livesLabel = new Label();
        livesLabel.setFont(Font.font("Arial", 20));
        livesLabel.textProperty().bind(Bindings.concat("Lives: ", Game.lives));
        Game.lives.addListener((e -> {
            if (Game.lives.get() <= 0) {
            	
                Game.gameOverScene(stage);
            }
        }));

        Label moneyLabel = new Label();
        moneyLabel.setFont(Font.font("Arial", 20));
        moneyLabel.textProperty().bind(Bindings.concat("Money: ", Game.money, "$"));

        Label nextWaveLabel = new Label();
        nextWaveLabel.setFont(Font.font("Arial", 20));
        nextWaveLabel.textProperty().bind(Bindings.concat("Next Wave: ", waveCount, "s"));

        Pane root = new Pane();
        Rectangle anaDikdortgen = new Rectangle(35, 0, 52.5, 40);
        anaDikdortgen.setFill(Color.web("#d0b494"));
        Rectangle kucukKahve1 = new Rectangle(42, 0, 3.5, 7.5);
        kucukKahve1.setFill(Color.web("#90643c"));
        Rectangle kucukSari1 = new Rectangle(45.5, 0, 3.5, 7.5);
        kucukSari1.setFill(Color.web("#f2d79c"));
        Rectangle kucukKahve2 = new Rectangle(56, 0, 3.5, 7.5);
        kucukKahve2.setFill(Color.web("#90643c"));
        Rectangle kucukSari2 = new Rectangle(59.5, 0, 3.5, 7.5);
        kucukSari2.setFill(Color.web("#f2d79c"));
        Rectangle kucukKahve3 = new Rectangle(70, 0, 3.5, 40);
        kucukKahve3.setFill(Color.web("#90643c"));
        Rectangle kucukSari3 = new Rectangle(73.5, 0, 3.5, 7.5);
        kucukSari3.setFill(Color.web("#f2d79c"));
        Rectangle kucukKahve4 = new Rectangle(84, 0, 3.5, 40);
        kucukKahve4.setFill(Color.web("#90643c"));
        Rectangle buyukKahve1 = new Rectangle(70, 7.5, 17.5, 32.5);
        buyukKahve1.setFill(Color.web("#90643c"));
        Rectangle kapi = new Rectangle(48, 25, 8.5, 15);
        kapi.setFill(Color.web("#90643c"));
        root.getChildren().addAll(anaDikdortgen, kucukKahve1, kucukSari1, kucukKahve2, kucukSari2, kucukKahve3,
                kucukSari3, kucukKahve4, buyukKahve1, kapi);
        root.setTranslateX(2);
        root.setScaleX(0.7);
        root.setScaleY(0.7);

        VBox singleShot = new VBox(0);
        Label singleShotTower = new Label("Single Shot Tower -\n\t     50$");
        singleShot.setStyle("-fx-background-color: #f2d79c;" + "-fx-background-radius: 5; "
                + "-fx-border-color: #8b4513; " + "-fx-border-width: 0.2; " + "-fx-border-radius: 5; ");
        singleShot.getChildren().addAll(root, singleShotTower);
        singleShot.setPadding(new Insets(5, 15, 5, 15));
        singleShot.setAlignment(Pos.CENTER);

        ImageView lazerTowerImage = new ImageView(new Image("file:src\\proje\\resources\\Lazer Tower.png"));
        Label lazerTower = new Label("Lazer Tower - 120$", lazerTowerImage);
//        singleShot.setStyle("-fx-border-color: yellow; -fx-border-width: 2");
        lazerTower.setContentDisplay(ContentDisplay.TOP);
        lazerTower.setStyle("-fx-background-color: #f2d79c;" + "-fx-background-radius: 5; "
                + "-fx-border-color: #8b4513; " + "-fx-border-width: 0.2; " + "-fx-border-radius: 5; ");
        lazerTower.setPadding(new Insets(5, 26, 5, 26));

        ImageView tripleShotTowerImage = new ImageView(new Image("file:src\\proje\\resources\\Triple Shot Tower.png"));
        Label tripleShot = new Label("Triple Shot Tower -\n\t   150$", tripleShotTowerImage);
//        singleShot.setStyle("-fx-border-color: yellow; -fx-border-width: 2");
        tripleShot.setContentDisplay(ContentDisplay.TOP);
        tripleShot.setStyle("-fx-background-color: #f2d79c;" + "-fx-background-radius: 5; "
                + "-fx-border-color: #8b4513; " + "-fx-border-width: 0.2; " + "-fx-border-radius: 5; ");
        tripleShot.setPadding(new Insets(5, 25.5, 5, 25.5));

        ImageView missileLauncherTowerImage = new ImageView(new Image("file:src\\proje\\resources\\Missile Launcher Tower.png"));
        Label missileLauncher = new Label("Missile Launcher Tower -\n\t\t200$", missileLauncherTowerImage);
//        singleShot.setStyle("-fx-border-color: yellow; -fx-border-width: 2");
        missileLauncher.setContentDisplay(ContentDisplay.TOP);
        missileLauncher.setStyle("-fx-background-color: #f2d79c;" + "-fx-background-radius: 5; "
                + "-fx-border-color: #8b4513; " + "-fx-border-width: 0.2; " + "-fx-border-radius: 5; ");
        missileLauncher.setPadding(new Insets(5, 10, 5, 10));

        StackPane pSingleShot = new StackPane(singleShot);
        TowerSpawner singleShotSpawner = new TowerSpawner(155, 85, new SingleShotTower(mapPane, pane));
        pSingleShot.getChildren().add(singleShotSpawner);

        StackPane pLazerTower = new StackPane(lazerTower);
        TowerSpawner lazerTowerSpawner = new TowerSpawner(155, 85, new LazerTower(mapPane, pane));
        pLazerTower.getChildren().add(lazerTowerSpawner);

        StackPane pTripleShot = new StackPane(tripleShot);
        TowerSpawner tripleShotSpawner = new TowerSpawner(155, 100, new TripleShotTower(mapPane, pane));
        pTripleShot.getChildren().add(tripleShotSpawner);

        StackPane pMissileLauncher = new StackPane(missileLauncher);
        TowerSpawner missileLauncherSpawner = new TowerSpawner(155, 100, new MissileLaunchTower(mapPane, pane));
        pMissileLauncher.getChildren().add(missileLauncherSpawner);


        rightMap.getChildren().addAll(livesLabel, moneyLabel, nextWaveLabel, pSingleShot, pLazerTower, pTripleShot, pMissileLauncher);
        rightMap.setAlignment(Pos.CENTER);
    }

    public int enemyCount(int numberOfWave) {
        return (int) waves.get(numberOfWave)[0];
    }

    public double enemyDelay(int numberOfWave) {
        return waves.get(numberOfWave)[1];
    }

    public double waveDelay(int numberOfWave) {
        return waves.get(numberOfWave)[2];
    }

    public Polyline makePath() {
        path.layoutXProperty().bind(mapPane.widthProperty().divide(2).subtract(size * W / 2));
        path.layoutYProperty().bind(mapPane.heightProperty().divide(2).subtract(size * H / 2));
        path.setStroke(Color.TRANSPARENT);

        int row = 0;
        int col = 0;
        int previousDirection = 0;
        /*
         0 = up
         1 = right
         2 = down
         3 = left
         */
        for (int i = 0; i < levelMap.length; i++) { // finding the spawn if it's at first column
            if (levelMap[i][0] == 1) {
                row = i;
                previousDirection = 1;
            }
        }
        for (int i = 0; i < levelMap[0].length; i++) { // finding the spawn if it's at first row
            if (levelMap[0][i] == 1) {
                col = i;
                previousDirection = 0;
            }
        }
        while (true) {
            double x = (size) * (col + 0.5);
            double y = (size + 1) * (row + 0.5) - 10;
            path.getPoints().addAll(x, y);
            pathLength++;

            if (previousDirection != 2 && row + 1 < levelMap.length)
                if (levelMap[row + 1][col] == 1) {
                    row++;
                    previousDirection = 0;
                    continue;
                }
            if (previousDirection != 0 && row - 1 >= 0)
                if (levelMap[row - 1][col] == 1) {
                    row--;
                    previousDirection = 2;
                    continue;
                }
            if (previousDirection != 3 && col + 1 < levelMap[0].length)
                if (levelMap[row][col + 1] == 1) {
                    col++;
                    previousDirection = 1;
                    continue;
                }
            if (previousDirection != 1 && col - 1 >= 0)
                if (levelMap[row][col - 1] == 1) {
                    col--;
                    previousDirection = 3;
                    continue;
                }
            if (col + 1 >= levelMap[0].length)
                break;
        }
        return path;
    }

    public void executeWave(int number) {

        double[] wave = waves.get(number);

        Timeline countdown = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            waveCount.set(waveCount.get() - 1);
        }));

        countdown.setCycleCount((int) (wave[2]));
        countdown.play();

        EventHandler<ActionEvent> eventHandler = e -> {
            waveTimeline.getKeyFrames().clear();

            for (int i = 0; i < wave[0]; i++) {
                KeyFrame keyFrame = new KeyFrame(Duration.seconds(i * wave[1]), e2 -> {
                    spawnEnemy();
                });
                waveTimeline.getKeyFrames().add(keyFrame);
            }

            
            if (number + 1 < waves.size()) {
                KeyFrame nextWaveFrame = new KeyFrame(Duration.seconds(wave[0] * wave[1]), e2 -> {
                    waveCount.set((int) waves.get(number + 1)[2]);
                    executeWave(number + 1);
                });
                waveTimeline.getKeyFrames().add(nextWaveFrame);
            } else {
            	
                KeyFrame finishWave = new KeyFrame(Duration.seconds(wave[0] * wave[1]), e2 -> {
                    wavesFinished.set(true);
                });
                waveTimeline.getKeyFrames().add(finishWave);
            }
            waveTimeline.play();
        };

        Timeline delayTimeline = new Timeline(new KeyFrame(Duration.seconds(wave[2]), eventHandler));
        delayTimeline.play();
    }

    public void spawnEnemy() {
        Enemy test = new Enemy(pane);
        pane.getChildren().add(test);
        test.pt.setPath(path);

        EventHandler<ActionEvent> pathFinished = e -> {
            Game.lives.set(Game.lives.get() - 1);
            Enemy.enemyList.remove(test);
            test.remove();
        };

        test.pt.setDuration(Duration.seconds(pathLength / enemySpeed));
        test.pt.setOnFinished(pathFinished);
        test.pt.setInterpolator(Interpolator.LINEAR);
        test.pt.play();
    }
}

class Cell extends Rectangle {

    private boolean empty;

    public boolean isEmpty() {
        return empty;
    }

    public void setEmpty(boolean empty) {
        this.empty = empty;
    }

    Cell(double w, double l) {
        super(w, l);
        empty = true;
        setFill(Color.TRANSPARENT);
        setStroke(Color.BLACK);
    }
}


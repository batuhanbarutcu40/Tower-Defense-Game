package proje.towers;

import java.util.ArrayList;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import proje.Enemy;
import proje.Tower;

public class LazerTower extends Tower {
    
    Tower t;
    public ArrayList<Enemy> targetEnemies = new ArrayList<>();
    public ArrayList<Line> lazers = new ArrayList<>();
    
    public LazerTower(GridPane gridPane, Pane pane) {
        super(120, 100, gridPane, pane);
        image = new ImageView(new Image("file:src\\proje\\resources\\Lazer TowerT.png"));
        
        attack = new Timeline(new KeyFrame(Duration.millis(10), event -> {
            range.checkEnemies();

            for (Enemy e : range.enemyinRangeList) {
                if (!targetEnemies.contains(e)) {
                    Line lazer = createLazer();
                    targetEnemies.add(e);
                    lazers.add(lazer);

                    lazer.endXProperty().bind(e.translateXProperty());
                    lazer.endYProperty().bind(e.translateYProperty().add(10));
                    pane.getChildren().add(lazer);
                }
            }

            ArrayList<Enemy> enemiesToDelete = new ArrayList<>();
            ArrayList<Line> lazersToDelete = new ArrayList<>();

            for (Enemy e : targetEnemies) {
                if (!range.enemyinRangeList.contains(e)) {
                    enemiesToDelete.add(e);
                    int index = targetEnemies.indexOf(e);
                    lazersToDelete.add(lazers.get(index));
                }
            }

            for (Enemy e : enemiesToDelete) {
                targetEnemies.remove(e);
            }
            for (Line lazer : lazersToDelete) {
                removeLazer(lazer);
                lazers.remove(lazer);
            }
            enemiesToDelete.clear();
            lazersToDelete.clear();

            for (Enemy e : targetEnemies) {
                e.health.set(e.health.get() - 0.08);
            }
		}));
        
        attack.setCycleCount(Timeline.INDEFINITE);
    }
    
    public Line createLazer() {
        Line lazer = new Line();
        lazer.setStroke(Color.RED);
		lazer.setStrokeWidth(2);
		lazer.startXProperty().bind(xProperty().add(getWidth() / 2));
        lazer.startYProperty().bind(yProperty().add(getHeight() / 2));
        return lazer;
    }

    @Override
    public Tower spawnTower() {
        LazerTower newLazerTower = new LazerTower(gridPane, pane);
        Tower.towers.add(newLazerTower);
        //((Pane)gridPane.getParent()).getChildren().add(newLazerTower.lazer);
        return newLazerTower;
    }

    public void removeLazer(Line lazer) {
        lazer.endXProperty().unbind();
        lazer.endYProperty().unbind();
        pane.getChildren().remove(lazer);
    }
}

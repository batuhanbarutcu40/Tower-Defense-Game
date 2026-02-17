package proje.towers;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import proje.Enemy;
import proje.Tower;

public class TripleShotTower extends Tower {

    Enemy target1;
    Enemy target2;
    Enemy target3;

    public TripleShotTower(GridPane gridPane, Pane pane) {
        super(150, 100, gridPane, pane);
        image = new ImageView(new Image("file:src\\proje\\resources\\Triple Shot TowerT.png"));


        attack = new Timeline(new KeyFrame(Duration.millis(500), e -> {
            range.checkEnemies();

            if(range.enemyinRangeList.size() != 0 && range.enemyinRangeList.get(0) != null) {
                target1 = range.enemyinRangeList.get(0);
                shotEnemy(target1);

                if (range.enemyinRangeList.size() >= 2 && range.enemyinRangeList.get(1) != null) {
                    target2 = range.enemyinRangeList.get(1);
                    shotEnemy(target2);

                    if (range.enemyinRangeList.size() >= 3 && range.enemyinRangeList.get(2) != null) {
                        target3 = range.enemyinRangeList.get(2);
                        shotEnemy(target3);
                    }
                    else {
                        target3 = null;
                    }
                }
                else {
                    target2 = null;
                }
            }
            
            else {
                target1 = null;
            }
		}));
        
        attack.setCycleCount(Timeline.INDEFINITE);
    }

    @Override
    public Tower spawnTower() {
        TripleShotTower newTripleShotTower = new TripleShotTower(gridPane, pane);
        Tower.towers.add(newTripleShotTower);
        return newTripleShotTower;
    }

    public void shotEnemy(Enemy e) {
        Circle bullet = new Circle(4);
		bullet.setFill(Color.RED);
		// mermi kulenin merkezinden cıksın diye kordinat ayarlama
		bullet.setCenterX(getX() + getWidth() / 2);
		bullet.setCenterY(getY() + getHeight() / 2);
		pane.getChildren().add(bullet);

        
        double eCenterX = e.localToScene(e.getBoundsInLocal()).getCenterX();
        double eCenterY = e.localToScene(e.getBoundsInLocal()).getCenterY();

		// merminin dusmana gitme animasyonu
		KeyValue kvX = new KeyValue(bullet.centerXProperty(), eCenterX);// dusmanın anlık x
		KeyValue kvY = new KeyValue(bullet.centerYProperty(), eCenterY);// y'si zaten değişmediği için en
																					// baştaki y (getCenterY)
																					// tanımlarken
																					// kulladıgın y'yi döndürüyo
		// merminin düşmana ulaşma süresi
		KeyFrame keyFrame = new KeyFrame(Duration.seconds(0.1), kvX, kvY);
		Timeline bulletTimeline = new Timeline(keyFrame);

		// mermi belirttiğimiz noktaya gelince yok oluyo
		bulletTimeline.setOnFinished(event -> {
			pane.getChildren().remove(bullet);
            e.health.set(e.health.get() - 10);
		});
		bulletTimeline.play();

    }
}

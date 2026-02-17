package proje.towers;

import java.util.ArrayList;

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

public class MissileLaunchTower extends Tower {

    Enemy targetEnemy;
    ArrayList<Enemy> enemyinExplosion = new ArrayList<>();

    public MissileLaunchTower(GridPane gridPane, Pane pane) {
        super(200, 100, gridPane, pane);
        image = new ImageView(new Image("file:src\\proje\\resources\\Missile Launcher TowerT.png"));

        attack = new Timeline(new KeyFrame(Duration.millis(1000), e -> {
            range.checkEnemies();

            if(range.enemyinRangeList.size() != 0 && range.enemyinRangeList.get(0) != null) {
                targetEnemy = range.enemyinRangeList.get(0);
                shotEnemy(targetEnemy);
            }
            
            else {
                targetEnemy = null;
            }
		}));
        
        attack.setCycleCount(Timeline.INDEFINITE);
    }

    @Override
    public Tower spawnTower() {
        MissileLaunchTower newMissileLaunchTower = new MissileLaunchTower(gridPane, pane);
        Tower.towers.add(newMissileLaunchTower);
        return newMissileLaunchTower;
    }
    
    public void shotEnemy(Enemy e) {
        Circle bullet = new Circle(8);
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
		KeyFrame keyFrame = new KeyFrame(Duration.seconds(0.2), kvX, kvY);
		Timeline bulletTimeline = new Timeline(keyFrame);

		// mermi belirttiğimiz noktaya gelince yok oluyo
		bulletTimeline.setOnFinished(event -> {
            
            double centerX = bullet.localToScene(bullet.getBoundsInLocal()).getCenterX();
            double centerY = bullet.localToScene(bullet.getBoundsInLocal()).getCenterY();
            
            for (Enemy enemy : Enemy.enemyList) {
                double enemyCenterX = enemy.localToScene(enemy.getBoundsInLocal()).getCenterX();
                double enemyCenterY = enemy.localToScene(enemy.getBoundsInLocal()).getCenterY();
                
                double deltaX = centerX - enemyCenterX;
                double deltaY = centerY - enemyCenterY;
                
                if ((deltaX * deltaX) + (deltaY * deltaY) <= 1000) {
                    enemyinExplosion.add(enemy);
                }
            }
            
            pane.getChildren().remove(bullet);

            for (Enemy enemy : enemyinExplosion)
                enemy.health.set(enemy.health.get() - 30);
                enemyinExplosion.clear();
		});
		bulletTimeline.play();
    }
}

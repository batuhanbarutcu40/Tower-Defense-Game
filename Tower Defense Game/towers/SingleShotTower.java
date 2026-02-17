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

public class SingleShotTower extends Tower {

    Enemy targetEnemy;

    public SingleShotTower(GridPane gridPane, Pane pane) {
        super(50, 100, gridPane, pane);
        image = new ImageView(new Image("file:src\\proje\\resources\\Single Shot TowerT.png"));

        attack = new Timeline(new KeyFrame(Duration.millis(500), e -> {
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
        SingleShotTower newSingleShotTower = new SingleShotTower(gridPane, pane);
        Tower.towers.add(newSingleShotTower);
        return newSingleShotTower;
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

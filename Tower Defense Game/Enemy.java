package proje;

import java.util.ArrayList;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.PathTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class Enemy extends Group {
	
	//DATA FİELD KISMI
	//BURAYA ANİMASYONDA KULLANILACAK DATALARI PRİVATE OLARAK ALMAK LAZIM
	public PathTransition pt = new PathTransition();
	VBox Enemy;
	public DoubleProperty health = new SimpleDoubleProperty();
	Pane gamePane;

	DoubleProperty enemyX = layoutXProperty();
	DoubleProperty enemyY = layoutYProperty();

	public static ArrayList<Enemy> enemyList = new ArrayList<>();
	
	public Enemy(Pane pane) {
		
		//enemy ve can barını içine alan en geniş vbox
		Enemy = new VBox(10);
		Enemy.setPrefSize(40, 40);
		Enemy.setMinSize(40, 40);
		Enemy.setMaxSize(40, 40);
		//Enemy.setStyle("-fx-background-color: #f2d79c;" + "-fx-background-radius: 5; "
		//		+ "-fx-border-color: #8b4513; " + "-fx-border-width: 0.2; " + "-fx-border-radius: 5; ");
		Enemy.setPadding(new Insets(30));
		Enemy.setAlignment(Pos.CENTER);
		gamePane = pane;
		
		
		//düşmanın can barı rectangle olarak yapıldı
		Rectangle enemyHealthBar = new Rectangle(14,2);
		enemyHealthBar.setStroke(Color.BLACK);
		enemyHealthBar.setFill(Color.RED);

		health.set(30);
		enemyHealthBar.widthProperty().bind(health.multiply(14 / 30.0));
		
		health.addListener(
			(obs, oldVal, newVal) -> {
				if (newVal.doubleValue() <= 0) {
					for (int i = 0; i < 20; i++) {
						Circle patlama = new Circle(3, Color.RED);
						
						double eCenterX = localToScene(getBoundsInLocal()).getCenterX();
						double eCenterY = localToScene(getBoundsInLocal()).getCenterY();
						
						patlama.setCenterX(eCenterX);
						patlama.setCenterY(eCenterY);
						
						//konum değişimi icin animasyon
						TranslateTransition konumDegisimi = new TranslateTransition();
						//opaklık değişimi icin animasyon ( giderek yok oluyo cunku )
						FadeTransition opaklikDegisimi = new FadeTransition();
						pane.getChildren().add(patlama);
						
						opaklikDegisimi.setDuration(Duration.millis(500));
						opaklikDegisimi.setNode(patlama);
						opaklikDegisimi.setToValue(0);
						opaklikDegisimi.play();
						
						konumDegisimi.setDuration(Duration.millis(500));
						konumDegisimi.setNode(patlama);
						//x ekseninde -75 ve 75 arasında değişiyo
						konumDegisimi.setToX((int) (Math.random() * 151) - 75);
						//y ekseninde -75 ve 75 arasında değişiyo
						konumDegisimi.setToY((int) (Math.random() * 151) - 75);
						konumDegisimi.play();
					}
					
					Game.money.set(Game.money.get() + 10);
					enemyList.remove(this);
					remove();
				}
			});
			
			
		// Düşman tasarımı yapıp vbox a koydum
		Pane enemyPicture = new Pane();

		//Düşmanın kafası
		Circle circle =new Circle(4);
		circle.setStroke(Color.BLACK);
		circle.setFill(Color.WHITESMOKE);
				
		//Düşmanın gövdesi
		Polygon triangle =new Polygon();
		triangle.setStroke(Color.BLACK);
		triangle.setFill(Color.GREY);
		triangle.getPoints().addAll(0.0, 0.0, -5.0, 13.0,  5.0, 13.0);  
		
		enemyPicture.getChildren().addAll(circle,triangle);
		



		Enemy.getChildren().addAll(enemyHealthBar,enemyPicture);

        Enemy.setLayoutX(-Enemy.getPrefWidth() / 2);
        Enemy.setLayoutY(-Enemy.getPrefHeight() / 2);
        
        // Group'a ekle
        getChildren().addAll(Enemy);
				
		// düşman path animasyonu
		pt.setDuration(Duration.millis(10000));
		pt.setInterpolator(Interpolator.LINEAR);
		pt.setNode(this);

		enemyList.add(this);
	}

	public void remove() {
		System.out.println(this + " " + enemyList.size());
		if (pt != null) {
			pt.stop();
			pt.setNode(null);
			pt.setOnFinished(null);
			pt = null;
		}


		getChildren().clear();
		gamePane.getChildren().remove(this);
		Enemy = null;
	}

	static void removeEnemies() {
		for (Enemy enemy : enemyList) {

			if (enemy.pt != null) {
				enemy.pt.stop();
				enemy.pt.setNode(null);
				enemy.pt.setOnFinished(null);
				enemy.pt = null;
		}
				
			enemy.getChildren().clear();
			enemy.Enemy = null;
			enemy.gamePane.getChildren().remove(enemy);
		}
		enemyList.clear();
	}
}

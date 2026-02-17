package proje;

import java.util.ArrayList;

import proje.towers.LazerTower;
import javafx.animation.FadeTransition;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import proje.towers.Range;

public abstract class Tower extends Rectangle { // Cem

    int cost;
    Cell cell;
    int attackRange;
    public GridPane gridPane;
    public Pane pane;
    public ImageView image;
    public static ArrayList<Tower> towers = new ArrayList<>();
    public Range range;

    public Timeline attack = new Timeline();
    
    public Tower(int cost, int attackRange, GridPane gridPane, Pane pane) {
        super(40, 40);
        setOpacity(0.1);
        this.cost = cost;
        this.gridPane = gridPane;
        this.pane = pane;
        this.attackRange = attackRange;
        range = new Range(attackRange);

        range.setFill(Color.RED);
        range.setOpacity(0.33);
        range.centerXProperty().bind(xProperty().add(getWidth() / 2));
        range.centerYProperty().bind(yProperty().add(getHeight() / 2));

        final double[] offset = new double[2];
        
        setOnMousePressed(e -> {
            xProperty().unbind();
            yProperty().unbind();
            range.setVisible(true);
            offset[0] = e.getX() - getX();
            offset[1] = e.getY() - getY();
            attack.pause();

            if (this instanceof LazerTower) {
                for (Line lazer : ((LazerTower)this).lazers) {
                    ((LazerTower)this).removeLazer(lazer);
                }
                ((LazerTower)this).lazers.clear();
                ((LazerTower)this).targetEnemies.clear();
            }
        });
    
        setOnMouseDragged(e -> {
            setX(e.getX() - offset[0]);
            setY(e.getY() - offset[1]);
        });
        
        setOnMouseReleased(e -> {
            range.setVisible(false);
            TowerSpawner.towerRelease(e, this, gridPane);
        });
    }

    public static void removeTowers() {
        for (Tower t : towers) {

            t.attack.stop();
            t.cell.setEmpty(true);
            ((Pane)t.getParent()).getChildren().removeAll(t, t.range, t.image);
            t.setOnMousePressed(null);
            t.setOnMouseDragged(null);
            t.setOnMouseReleased(null);
            t.range.centerXProperty().unbind();
            t.range.centerYProperty().unbind();
            t.range.enemyinRangeList.clear();
            t.range = null;
            t.image.xProperty().unbind();
            t.image.yProperty().unbind();
            t.image = null;
            t.xProperty().unbind();
            t.yProperty().unbind();
            Game.money.set(Game.money.get());
        }
        towers.clear();
    }

    public abstract Tower spawnTower();
}

class TowerSpawner extends Rectangle {
    
    Tower t;
    Tower spawned;
    
    TowerSpawner(double w, double h, Tower t) {
        super(w, h);
        this.t = t;
        setFill(Color.RED);
        setOpacity(0);
        setArcHeight(10);
        setArcWidth(10);
        
        setOnMousePressed(e -> {
            if (Game.money.get() >= t.cost) {
                Game.money.set(Game.money.get() - t.cost);
                spawned = t.spawnTower();
                spawned.setX(e.getSceneX() - t.getWidth() / 2);
                spawned.setY(e.getSceneY() - t.getHeight() / 2);
                
                spawned.image.xProperty().bind(spawned.xProperty());
                spawned.image.yProperty().bind(spawned.yProperty());

                t.pane.getChildren().addAll(spawned.range, spawned.image, spawned);
            }
            else {
                FadeTransition ft = new FadeTransition(Duration.seconds(0.75), this);
                ft.setFromValue(0.33);
                ft.setToValue(0);
                ft.setCycleCount(1);
                ft.play();
            }
        });
        
        setOnMouseDragged(e -> {
            if(spawned != null) {
                spawned.setX(e.getSceneX() - spawned.getWidth() / 2);
                spawned.setY(e.getSceneY() - spawned.getHeight() / 2);
            }
        });
        
        setOnMouseReleased(e -> {
            if (spawned != null) {
            spawned.range.setVisible(false);
            towerRelease(e, spawned, t.gridPane);
            spawned = null;
            }
        });
    }
    
    public static void towerRelease(MouseEvent e, Tower t, GridPane gridPane) {
        double releasedX = e.getSceneX();
        double releasedY = e.getSceneY();
        boolean placed = false;
        
        if (t.cell != null) {
        t.cell.setEmpty(true);
        t.xProperty().unbind();
        t.yProperty().unbind();
        }
        
		for (Node node : gridPane.getChildren()) {
            Cell cell = (Cell) node;
            
            double cellMinX = cell.localToScene(cell.getBoundsInLocal()).getMinX();
            double cellMaxX = cell.localToScene(cell.getBoundsInLocal()).getMaxX();
            double cellMinY = cell.localToScene(cell.getBoundsInLocal()).getMinY();
            double cellMaxY = cell.localToScene(cell.getBoundsInLocal()).getMaxY();
            
            if (cell.isEmpty() && releasedX >= cellMinX && releasedX <= cellMaxX &&
                 releasedY >= cellMinY && releasedY <= cellMaxY) {

                t.xProperty().bind(gridPane.layoutXProperty().add(cell.layoutXProperty()));
                t.yProperty().bind(gridPane.layoutYProperty().add(cell.layoutYProperty()));
                
                t.cell = cell;
                placed = true;
                cell.setEmpty(false);
                t.attack.play();
                break;
            }
        }
        if (!placed) {

            if (t instanceof LazerTower) {
                for (Line lazer : ((LazerTower)t).lazers) {
                    ((LazerTower)t).removeLazer(lazer);
                }
                ((LazerTower)t).lazers.clear();
                ((LazerTower)t).targetEnemies.clear();
            }
            
            t.attack.stop();
            Tower.towers.remove(t);
            ((Pane)t.getParent()).getChildren().removeAll(t, t.range, t.image);
            t.setOnMousePressed(null);
            t.setOnMouseDragged(null);
            t.setOnMouseReleased(null);
            t.range.centerXProperty().unbind();
            t.range.centerYProperty().unbind();
            t.range.enemyinRangeList.clear();
            t.range = null;
            t.image.xProperty().unbind();
            t.image.yProperty().unbind();
            t.image = null;
            Game.money.set(Game.money.get() + t.cost);
        }
    }
}
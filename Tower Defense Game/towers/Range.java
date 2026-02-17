package proje.towers;

import java.util.ArrayList;

import javafx.scene.shape.Circle;
import proje.Enemy;

public class Range extends Circle {

    public ArrayList<Enemy> enemyinRangeList = new ArrayList<>();

    public Range(int attackRange) {
        super(attackRange);
    }

    public void checkEnemies() {
        enemyinRangeList.clear();

        double centerX = localToScene(getBoundsInLocal()).getCenterX();
        double centerY = localToScene(getBoundsInLocal()).getCenterY();

        for (Enemy e : Enemy.enemyList) {
            double eCenterX = e.localToScene(e.getBoundsInLocal()).getCenterX();
            double eCenterY = e.localToScene(e.getBoundsInLocal()).getCenterY();

            double deltaX = centerX - eCenterX;
            double deltaY = centerY - eCenterY;

            if ((deltaX * deltaX) + (deltaY * deltaY) <= getRadius() * getRadius()) {
                if (!enemyinRangeList.contains(e)) {
                    enemyinRangeList.add(e);
                }
            }
        }
    }
}
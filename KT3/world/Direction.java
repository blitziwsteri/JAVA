package world;

import java.util.concurrent.ThreadLocalRandom;

public enum Direction {
    UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1);

    private final int rowStep;
    private final int columnStep;

    Direction(int rowStep, int columnStep) {
        this.rowStep = rowStep;
        this.columnStep = columnStep;
    }

    public static Direction random() {
        Direction[] directions = values();
        return directions[ThreadLocalRandom.current().nextInt(directions.length)];
    }

    int rowStep() {
        return rowStep;
    }

    int columnStep() {
        return columnStep;
    }
}

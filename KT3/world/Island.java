package world;

import java.util.*;

public class Island {
    private final Cell[][] cells;

    public Island(int rows, int columns) {
        if (rows < 1 || columns < 1) {
            throw new IllegalArgumentException("Острову нужны хотя бы одна строка и один столбец.");
        }
        cells = new Cell[rows][columns];

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                cells[row][column] = new Cell();
            }
        }
    }

    public Cell getCell(int row, int column) {
        return cells[row][column];
    }

    public boolean contains(int row, int column) {
        return row >= 0 && row < getRows() && column >= 0 && column < getColumns();
    }

    public int getRows() {
        return cells.length;
    }

    public int getColumns() {
        return cells[0].length;
    }

    List<Cell> getCells() {
        List<Cell> result = new ArrayList<>();
        for (Cell[] row : cells) {
            Collections.addAll(result, row);
        }
        return List.copyOf(result);
    }
}

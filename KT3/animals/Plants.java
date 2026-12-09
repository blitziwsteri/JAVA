package animals;

public class Plants {
    private static final int WEIGHT_KG = 1;
    private static final int MAX_PER_CELL = 200;

    private double availableKg;

    public int getWeight() {
        return WEIGHT_KG;
    }
    
    public int getMaxCell() {
        return MAX_PER_CELL;
    }

    public double getAvailableKg() {
        return availableKg;
    }

    public void grow(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Прирост растений должен быть неотрицательным.");
        }
        availableKg = Math.min((double) MAX_PER_CELL * WEIGHT_KG, availableKg + (double) amount * WEIGHT_KG);
    }

    public double consume(double requestedKg) {
        if (requestedKg <= 0) {
            return 0;
        }
        double consumedKg = Math.min(availableKg, requestedKg);
        availableKg -= consumedKg;
        return consumedKg;
    }
}

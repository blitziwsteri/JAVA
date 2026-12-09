package animals;

import java.util.*;
import java.util.function.Supplier;

public abstract class Herbivore extends Animal {
    public Herbivore(int speed, double weight, double eatKg, int maxCell) {
        super(speed, weight, eatKg, maxCell);
    }

    protected Herbivore(int speed, double weight, double eatKg, int maxCell,
                        Supplier<? extends Animal> offspringFactory) {
        this(speed, weight, eatKg, maxCell, offspringFactory, Map.of());
    }

    protected Herbivore(int speed, double weight, double eatKg, int maxCell,
                        Supplier<? extends Animal> offspringFactory, Map<Class<?>, Integer> foodChances) {
        super(speed, weight, eatKg, maxCell, offspringFactory, foodChances);
    }

    @Override
    public int getEatChance(Class<?> foodType) {
        return foodType == Plants.class ? 100 : super.getEatChance(foodType);
    }
}

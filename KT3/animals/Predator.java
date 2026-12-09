package animals;

import java.util.*;
import java.util.function.Supplier;

public abstract class Predator extends Animal {
    public Predator(int speed, double weight, double eatKg, int maxCell) {
        super(speed, weight, eatKg, maxCell);
    }

    protected Predator(int speed, double weight, double eatKg, int maxCell,
                       Supplier<? extends Animal> offspringFactory, Map<Class<?>, Integer> foodChances) {
        super(speed, weight, eatKg, maxCell, offspringFactory, foodChances);
    }
}

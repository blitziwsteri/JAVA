package animals.predators;

import animals.*;
import animals.herbivores.*;
import java.util.*;

public class Wolf extends Predator {
    private static final Map<Class<?>, Integer> FOOD_CHANCES = Map.of(
            Horse.class, 10,
            Deer.class, 15,
            Rabbit.class, 60,
            Mouse.class, 80,
            Goat.class, 60,
            Sheep.class, 70,
            Boar.class, 15,
            Buffalo.class, 10,
            Duck.class, 40
    );

    public Wolf() {
        super(3, 50.0, 8.0, 30, Wolf::new, FOOD_CHANCES);
    }
}

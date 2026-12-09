package animals.predators;

import animals.*;
import animals.herbivores.*;
import java.util.*;

public class Bear extends Predator {
    private static final Map<Class<?>, Integer> FOOD_CHANCES = Map.of(
            Snake.class, 80,
            Horse.class, 40,
            Deer.class, 80,
            Rabbit.class, 80,
            Mouse.class, 90,
            Goat.class, 70,
            Sheep.class, 70,
            Boar.class, 50,
            Buffalo.class, 20,
            Duck.class, 10
    );

    public Bear() {
        super(2, 500.0, 80.0, 5, Bear::new, FOOD_CHANCES);
    }
}

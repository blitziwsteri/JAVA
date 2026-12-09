package animals.predators;

import animals.*;
import animals.herbivores.*;
import java.util.*;

public class Fox extends Predator {
    private static final Map<Class<?>, Integer> FOOD_CHANCES = Map.of(
            Rabbit.class, 70,
            Mouse.class, 90,
            Duck.class, 60,
            Caterpillar.class, 40
    );

    public Fox() {
        super(2, 8.0, 2.0, 30, Fox::new, FOOD_CHANCES);
    }
}

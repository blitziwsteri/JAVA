package animals.predators;

import animals.*;
import animals.herbivores.*;
import java.util.*;

public class Eagle extends Predator {
    private static final Map<Class<?>, Integer> FOOD_CHANCES = Map.of(
            Fox.class, 10,
            Rabbit.class, 90,
            Mouse.class, 90,
            Duck.class, 80
    );

    public Eagle() {
        super(3, 6.0, 1.0, 20, Eagle::new, FOOD_CHANCES);
    }
}

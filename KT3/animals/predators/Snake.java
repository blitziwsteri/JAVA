package animals.predators;

import animals.*;
import animals.herbivores.*;
import java.util.*;

public class Snake extends Predator {
    private static final Map<Class<?>, Integer> FOOD_CHANCES = Map.of(
            Fox.class, 15,
            Rabbit.class, 20,
            Mouse.class, 40,
            Duck.class, 10
    );

    public Snake() {
        super(1, 15.0, 3.0, 30, Snake::new, FOOD_CHANCES);
    }
}

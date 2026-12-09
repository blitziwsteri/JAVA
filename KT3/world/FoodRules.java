package world;

import animals.*;
import java.util.concurrent.ThreadLocalRandom;

public final class FoodRules {
    private FoodRules() {
    }

    public static boolean roll(Animal eater, Class<?> foodType) {
        int chance = eater.getEatChance(foodType);
        return chance > 0 && ThreadLocalRandom.current().nextInt(100) < chance;
    }
}

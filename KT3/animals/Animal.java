package animals;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import world.*;

public abstract class Animal {
    private static final Meal EMPTY_MEAL = new Meal(List.of(), 0);

    private final int speed;
    private final double weight;
    private final double eatKg;
    private final int maxCell;
    private final Supplier<? extends Animal> offspringFactory;
    private final Map<Class<?>, Integer> foodChances;
    private double satietyKg;

    public Animal(int speed, double weight, double eatKg, int maxCell) {
        this(speed, weight, eatKg, maxCell, () -> {
            throw new UnsupportedOperationException("Для этого вида не задано размножение.");
        }, Map.of());
    }

    protected Animal(int speed, double weight, double eatKg, int maxCell,
                     Supplier<? extends Animal> offspringFactory, Map<Class<?>, Integer> foodChances) {
        this.speed = speed;
        this.weight = weight;
        this.eatKg = eatKg;
        this.maxCell = maxCell;
        this.offspringFactory = Objects.requireNonNull(offspringFactory);
        this.foodChances = Map.copyOf(foodChances);
        satietyKg = eatKg;
    }
    
    public int getEatChance(Class<?> foodType) {
        return foodType == null ? 0 : foodChances.getOrDefault(foodType, 0);
    }

    public record Meal(List<Animal> prey, double plantKg) {
        public Meal {
            prey = List.copyOf(prey);
        }
    }

    public Meal eat(Cell cell) {
        if (satietyKg >= eatKg) {
            return EMPTY_MEAL;
        }

        List<Animal> eatenPrey = new ArrayList<>();
        List<Animal> nearbyAnimals = new ArrayList<>(cell.getAnimalsSnapshot());
        Collections.shuffle(nearbyAnimals, ThreadLocalRandom.current());
        for (Animal prey : nearbyAnimals) {
            if (prey != this && FoodRules.roll(this, prey.getClass()) && cell.removeAnimal(prey)) {
                eatenPrey.add(prey);
                satietyKg = Math.min(eatKg, satietyKg + prey.getWeight());
                if (satietyKg >= eatKg) {
                    return new Meal(eatenPrey, 0);
                }
            }
        }

        double plantKg = 0;
        if (cell.getPlantKg() > 0 && FoodRules.roll(this, Plants.class)) {
            plantKg = cell.consumePlants(eatKg - satietyKg);
            satietyKg = Math.min(eatKg, satietyKg + plantKg);
        }
        return new Meal(eatenPrey, plantKg);
    }

    public boolean surviveTick(int ticksOnFullStomach) {
        if (eatKg == 0) {
            return true;
        }
        satietyKg = Math.max(0, satietyKg - eatKg / ticksOnFullStomach);
        return satietyKg > eatKg * 1e-12;
    }

    public Animal reproduction() {
        return offspringFactory.get();
    }

    public Direction pathfinder() {
        return Direction.random();
    }

    public int getSpeed() {
        return speed;
    }
    
    public double getWeight() {
        return weight;
    }
    
    public double getEatKg() {
        return eatKg;
    }
    
    public int getMaxCell() {
        return maxCell;
    }
}

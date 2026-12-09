package world;

import animals.*;
import java.util.*;

public class Cell {
    private final List<Animal> animals = new ArrayList<>();
    private final Plants plants = new Plants();

    public boolean addAnimal(Animal animal) {
        Objects.requireNonNull(animal);
        int sameSpeciesCount = 0;
        for (Animal resident : animals) {
            if (resident == animal) {
                return false;
            }
            if (resident.getClass() == animal.getClass()) {
                sameSpeciesCount++;
            }
        }

        if (sameSpeciesCount >= animal.getMaxCell()) {
            return false;
        }
        animals.add(animal);
        return true;
    }

    public boolean removeAnimal(Animal animal) {
        return animals.remove(animal);
    }

    boolean containsAnimal(Animal animal) {
        return animals.contains(animal);
    }

    boolean moveAnimalTo(Animal animal, Cell destination) {
        if (!containsAnimal(animal) || !destination.addAnimal(animal)) {
            return false;
        }
        removeAnimal(animal);
        return true;
    }

    public List<Animal> getAnimalsSnapshot() {
        return List.copyOf(animals);
    }

    public int getAnimalCount() {
        return animals.size();
    }

    public void growPlants(int amount) {
        plants.grow(amount);
    }

    public double getPlantKg() {
        return plants.getAvailableKg();
    }

    public double consumePlants(double amountKg) {
        return plants.consume(amountKg);
    }
}

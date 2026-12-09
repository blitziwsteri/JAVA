package world;

import animals.*;
import animals.herbivores.*;
import animals.predators.*;
import java.util.*;
import java.util.function.Supplier;

public record SimulationSettings(
        int rows,
        int columns,
        int maxTicks,
        long tickDelayMillis,
        int initialPlantsPerCell,
        int plantGrowthPerTick,
        int ticksOnFullStomach,
        int workerThreads,
        boolean stopWhenEmpty,
        List<Species> species
) {
    public SimulationSettings {
        if (rows < 1 || columns < 1 || maxTicks < 1 || ticksOnFullStomach < 1 || workerThreads < 1) {
            throw new IllegalArgumentException("Размер острова, число тактов и потоков должны быть положительными.");
        }
        if (tickDelayMillis < 0 || initialPlantsPerCell < 0 || plantGrowthPerTick < 0) {
            throw new IllegalArgumentException("Задержка и количество растений должны быть неотрицательными.");
        }
        species = List.copyOf(species);
        Set<Class<? extends Animal>> types = new HashSet<>();
        for (Species entry : species) {
            if (!types.add(entry.type())) {
                throw new IllegalArgumentException("Вид указан дважды: " + entry.label());
            }
        }
    }

    public record Species(
            Class<? extends Animal> type,
            String label,
            Supplier<? extends Animal> factory,
            int initialCount,
            int offspringPerPair
    ) {
        public Species {
            Objects.requireNonNull(type);
            Objects.requireNonNull(label);
            Objects.requireNonNull(factory);
            if (initialCount < 0 || offspringPerPair < 0) {
                throw new IllegalArgumentException("Число животных и детёнышей должно быть неотрицательным.");
            }
        }
    }

    public static SimulationSettings defaults() {
        return new SimulationSettings(
                3, 3,   // Строки и столбцы острова
                12, 250, // Количество тактов и пауза между ними в миллисекундах
                25, 5,  // Растения в начале и прирост за такт в каждой клетке
                4, 4,   // Запас сытости в тактах и число рабочих потоков
                true,   // Остановиться, когда все животные погибли
                List.of(
                        new Species(Wolf.class, "волки", Wolf::new, 3, 1),
                        new Species(Snake.class, "удавы", Snake::new, 2, 1),
                        new Species(Fox.class, "лисы", Fox::new, 3, 1),
                        new Species(Bear.class, "медведи", Bear::new, 2, 1),
                        new Species(Eagle.class, "орлы", Eagle::new, 2, 1),
                        new Species(Horse.class, "лошади", Horse::new, 2, 1),
                        new Species(Deer.class, "олени", Deer::new, 2, 1),
                        new Species(Rabbit.class, "кролики", Rabbit::new, 9, 1),
                        new Species(Mouse.class, "мыши", Mouse::new, 9, 1),
                        new Species(Goat.class, "козы", Goat::new, 2, 1),
                        new Species(Sheep.class, "овцы", Sheep::new, 2, 1),
                        new Species(Boar.class, "кабаны", Boar::new, 2, 1),
                        new Species(Buffalo.class, "буйволы", Buffalo::new, 2, 1),
                        new Species(Duck.class, "утки", Duck::new, 4, 1),
                        new Species(Caterpillar.class, "гусеницы", Caterpillar::new, 9, 1)
                )
        );
    }
}

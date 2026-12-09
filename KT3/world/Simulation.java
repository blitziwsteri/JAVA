package world;

import animals.*;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

public final class Simulation {
    private final SimulationSettings settings;
    private final Island island;
    private final List<Cell> cells;
    private final Map<Class<? extends Animal>, Integer> offspringPerPair;

    public Simulation(SimulationSettings settings) {
        this.settings = settings;
        island = new Island(settings.rows(), settings.columns());
        cells = island.getCells();

        offspringPerPair = settings.species().stream()
                .collect(Collectors.toUnmodifiableMap(SimulationSettings.Species::type,
                        SimulationSettings.Species::offspringPerPair));
        populate();
    }

    private void populate() {
        cells.forEach(cell -> cell.growPlants(settings.initialPlantsPerCell()));
        List<Cell> shuffledCells = new ArrayList<>(cells);
        Collections.shuffle(shuffledCells, ThreadLocalRandom.current());
        int nextCell = 0;
        for (SimulationSettings.Species species : settings.species()) {
            for (int count = 0; count < species.initialCount(); count++) {
                Animal animal = species.factory().get();
                if (animal.getClass() != species.type()) {
                    throw new IllegalArgumentException("Фабрика вернула другой вид: " + species.label());
                }
                if (!shuffledCells.get(nextCell).addAnimal(animal)) {
                    throw new IllegalArgumentException("Превышен лимит при заселении: " + species.label());
                }
                nextCell = (nextCell + 1) % shuffledCells.size();
            }
        }
    }

    public void run() throws InterruptedException {
        if (printStatistics("Старт") == 0 && settings.stopWhenEmpty()) {
            System.out.println("Остановка: на острове нет животных.");
            return;
        }

        try (ExecutorService workers = Executors.newFixedThreadPool(settings.workerThreads());
             ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor()) {
            for (int tick = 0; tick < settings.maxTicks(); tick++) {
                int tickNumber = tick + 1;
                long delay = tick == 0 ? 0 : settings.tickDelayMillis();
                Future<Integer> remainingAnimals = scheduler.schedule(() -> {
                    List<String> events = advanceTick(workers);
                    if (!events.isEmpty()) {
                        System.out.println("\nСобытия такта " + tickNumber);
                        events.forEach(System.out::println);
                    }
                    return printStatistics("Такт " + tickNumber);
                }, delay, TimeUnit.MILLISECONDS);
                if (remainingAnimals.get() == 0 && settings.stopWhenEmpty()) {
                    System.out.println("Остановка: на острове не осталось животных.");
                    return;
                }
            }
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Ошибка при выполнении такта симуляции.", exception.getCause());
        }

        System.out.println("Симуляция завершена.");
    }

    private List<String> advanceTick(ExecutorService workers) throws InterruptedException, ExecutionException {
        cells.forEach(cell -> cell.growPlants(settings.plantGrowthPerTick()));
        List<String> events = new ArrayList<>();
        inEachCell(workers, this::feedAndRemoveStarvingAnimals, events);
        moveAnimals(events);
        inEachCell(workers, this::reproduceAnimals, events);
        return events;
    }

    private record LocatedCell(Cell cell, int row, int column) {
    }

    private void inEachCell(ExecutorService workers, BiConsumer<LocatedCell, List<String>> action, List<String> events)
            throws InterruptedException, ExecutionException {
        List<Callable<List<String>>> tasks = new ArrayList<>();
        int columns = island.getColumns();
        for (int index = 0; index < cells.size(); index++) {
            LocatedCell located = new LocatedCell(cells.get(index), index / columns, index % columns);
            tasks.add(() -> {
                List<String> cellEvents = new ArrayList<>();
                action.accept(located, cellEvents);
                return cellEvents;
            });
        }
        // The scheduler collects complete cell logs before the next phase starts.
        for (Future<List<String>> task : workers.invokeAll(tasks)) {
            events.addAll(task.get());
        }
    }

    private void feedAndRemoveStarvingAnimals(LocatedCell located, List<String> events) {
        Cell cell = located.cell();
        List<Animal> feedingOrder = new ArrayList<>(cell.getAnimalsSnapshot());
        Collections.shuffle(feedingOrder, ThreadLocalRandom.current());
        for (Animal animal : feedingOrder) {
            if (!cell.containsAnimal(animal)) {
                continue;
            }
            Animal.Meal meal = animal.eat(cell);
            meal.prey().forEach(prey -> events.add(
                    SimulationMessages.atePrey(animal, prey, located.row(), located.column())));
            if (meal.plantKg() > 0) {
                events.add(SimulationMessages.atePlants(animal, meal.plantKg(), located.row(), located.column()));
            }
        }
        for (Animal animal : cell.getAnimalsSnapshot()) {
            if (!animal.surviveTick(settings.ticksOnFullStomach()) && cell.removeAnimal(animal)) {
                events.add(SimulationMessages.starved(animal, located.row(), located.column()));
            }
        }
    }

    private record Position(Animal animal, int row, int column) {
    }

    private void moveAnimals(List<String> events) {
        List<Position> positions = new ArrayList<>();
        for (int row = 0; row < island.getRows(); row++) {
            for (int column = 0; column < island.getColumns(); column++) {
                for (Animal animal : island.getCell(row, column).getAnimalsSnapshot()) {
                    positions.add(new Position(animal, row, column));
                }
            }
        }
        Collections.shuffle(positions, ThreadLocalRandom.current());
        positions.forEach(position -> moveAnimal(position, events));
    }

    private void moveAnimal(Position position, List<String> events) {
        Animal animal = position.animal();
        int remainingSteps = ThreadLocalRandom.current().nextInt(animal.getSpeed() + 1);
        Direction direction = animal.pathfinder();
        int row = position.row();
        int column = position.column();
        while (remainingSteps > 0) {
            int nextRow = row + direction.rowStep();
            int nextColumn = column + direction.columnStep();
            if (!island.contains(nextRow, nextColumn)) {
                break;
            }
            Cell destination = island.getCell(nextRow, nextColumn);
            if (!island.getCell(row, column).moveAnimalTo(animal, destination)) {
                break;
            }
            row = nextRow;
            column = nextColumn;
            remainingSteps--;
        }
        if (row != position.row() || column != position.column()) {
            events.add(SimulationMessages.moved(animal, position.row(), position.column(), row, column));
        }
    }

    private void reproduceAnimals(LocatedCell located, List<String> events) {
        Cell cell = located.cell();
        Set<Class<? extends Animal>> unmatchedSpecies = new HashSet<>();
        for (Animal animal : cell.getAnimalsSnapshot()) {
            Class<? extends Animal> species = animal.getClass();
            if (unmatchedSpecies.add(species)) {
                continue;
            }
            unmatchedSpecies.remove(species);
            int offspring = offspringPerPair.getOrDefault(species, 0);
            int born = 0;
            while (born < offspring) {
                if (!cell.addAnimal(animal.reproduction())) {
                    break;
                }
                born++;
            }
            if (born > 0) {
                events.add(SimulationMessages.birth(animal, born, located.row(), located.column()));
            }
        }
    }

    private int printStatistics(String title) {
        Map<Class<? extends Animal>, Integer> counts = new HashMap<>();
        double plantKg = 0;
        int animalCount = 0;
        for (Cell cell : cells) {
            plantKg += cell.getPlantKg();
            animalCount += cell.getAnimalCount();
            cell.getAnimalsSnapshot().forEach(animal -> counts.merge(animal.getClass(), 1, Integer::sum));
        }

        String summary = settings.species().stream()
                .map(species -> species.label() + "=" + counts.getOrDefault(species.type(), 0))
                .collect(Collectors.joining(", "));
        System.out.printf(Locale.forLanguageTag("ru-RU"), "%s | животных: %d | растения: %.2f кг%n",
                title, animalCount, plantKg);
        if (!summary.isEmpty()) {
            System.out.println(summary);
        }
        return animalCount;
    }
}

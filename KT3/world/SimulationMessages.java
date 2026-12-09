package world;

import animals.*;
import animals.herbivores.*;
import animals.predators.*;
import java.text.NumberFormat;
import java.util.*;

final class SimulationMessages {
    private static final Locale RUSSIAN = Locale.forLanguageTag("ru-RU");
    private static final Map<Class<? extends Animal>, Name> NAMES = Map.ofEntries(
            Map.entry(Wolf.class, new Name("Волк", "волка", false)),
            Map.entry(Snake.class, new Name("Удав", "удава", false)),
            Map.entry(Fox.class, new Name("Лиса", "лису", true)),
            Map.entry(Bear.class, new Name("Медведь", "медведя", false)),
            Map.entry(Eagle.class, new Name("Орёл", "орла", false)),
            Map.entry(Horse.class, new Name("Лошадь", "лошадь", true)),
            Map.entry(Deer.class, new Name("Олень", "оленя", false)),
            Map.entry(Rabbit.class, new Name("Кролик", "кролика", false)),
            Map.entry(Mouse.class, new Name("Мышь", "мышь", true)),
            Map.entry(Goat.class, new Name("Коза", "козу", true)),
            Map.entry(Sheep.class, new Name("Овца", "овцу", true)),
            Map.entry(Boar.class, new Name("Кабан", "кабана", false)),
            Map.entry(Buffalo.class, new Name("Буйвол", "буйвола", false)),
            Map.entry(Duck.class, new Name("Утка", "утку", true)),
            Map.entry(Caterpillar.class, new Name("Гусеница", "гусеницу", true))
    );

    private SimulationMessages() {
    }

    static String atePrey(Animal eater, Animal prey, int row, int column) {
        Name name = nameOf(eater);
        return name.subject() + " " + name.verb("съел", "съела") + " " + nameOf(prey).object()
                + " в клетке " + cell(row, column) + ".";
    }

    static String atePlants(Animal animal, double kg, int row, int column) {
        Name name = nameOf(animal);
        NumberFormat number = NumberFormat.getNumberInstance(RUSSIAN);
        number.setMaximumFractionDigits(4);
        String amount = kg < 0.0001 ? "менее 0,0001" : number.format(kg);
        return name.subject() + " " + name.verb("съел", "съела") + " " + amount
                + " кг растений в клетке " + cell(row, column) + ".";
    }

    static String starved(Animal animal, int row, int column) {
        Name name = nameOf(animal);
        return name.subject() + " " + name.verb("умер", "умерла") + " от голода в клетке " + cell(row, column) + ".";
    }

    static String moved(Animal animal, int fromRow, int fromColumn, int toRow, int toColumn) {
        Name name = nameOf(animal);
        return name.subject() + " " + name.verb("переместился", "переместилась") + " из клетки "
                + cell(fromRow, fromColumn) + " в " + cell(toRow, toColumn) + ".";
    }

    static String birth(Animal parent, int count, int row, int column) {
        String species = nameOf(parent).subject().toLowerCase(RUSSIAN);
        return "В клетке " + cell(row, column) + " появилось потомство вида \"" + species + "\". Детёнышей - " + count + ".";
    }

    private static String cell(int row, int column) {
        return "(" + row + ", " + column + ")";
    }

    private static Name nameOf(Animal animal) {
        Name name = NAMES.get(animal.getClass());
        if (name != null) {
            return name;
        }
        String className = animal.getClass().getSimpleName();
        return new Name(className, className, false);
    }

    private record Name(String subject, String object, boolean feminine) {
        String verb(String masculine, String feminineForm) {
            return feminine ? feminineForm : masculine;
        }
    }
}

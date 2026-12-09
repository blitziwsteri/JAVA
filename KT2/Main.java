import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class Main {
	public static void main(String[] args) {
	
	    List<Vehicle> fleet = new ArrayList<>(); //Машинки
	    Set<String> uniquePlates = new HashSet<>(); 
	    Map<String, Vehicle> byPlate = new HashMap<>();
	    Set<Vehicle> set = new HashSet<>(); // Для проверки equals и hashCode
	    Queue<Vehicle> serviceQueue = new LinkedList<>();
	    
	    fleet.add(new Car("A123BC", 2000, 5));
        fleet.add(new Truck("B456DE", 3000, 2.5));
        fleet.add(new Motorcycle("C789FG", 1000, 600));
        fleet.add(new Car("D012HI", 2500, 4));
        fleet.add(new Truck("D012HI", 4000, 3.0));
        
        set.add(new Car("A123BC", 2000, 5));
        set.add(new Car("A123BC", 3000, 3));  
        
        serviceQueue.offer(new Car("A123BC", 2000, 5));
        serviceQueue.offer(new Truck("B456DE", 3000, 2.5));
        serviceQueue.offer(new Motorcycle("C789FG", 1000, 600));
        
        // Благодаря полиморфизму Java сама определяет тип объекта
        // и вызывает его переопределенный метод toString().
        // Поэтому проверки instanceof и if не нужны.    
         
        for (Vehicle vehicle : fleet){        
            
            System.out.println(vehicle);
            
            uniquePlates.add(vehicle.plateNumber); 
            byPlate.put(vehicle.plateNumber, vehicle);
                  
        }
        
        while (!serviceQueue.isEmpty()) {
            System.out.println("Обслуживается: " + serviceQueue.poll());
        }
        
        if (fleet.size() == uniquePlates.size()) {
            System.out.println("\nВсе номера уникальны\n");
        } else {
            System.out.println("\nЕсть дубликаты номеров: " + (fleet.size() - uniquePlates.size()) + " шт.\n");
        }
        
        System.out.println(byPlate.get("C789FG") + "\n");
        System.out.println(byPlate.get("D012HI") + "\n");

        System.out.println(set.size() + "\n");
        
        Collections.sort(fleet);
        System.out.println(fleet + "\n");
        
        Collections.sort(fleet, new ByPlateComparator());
        System.out.println(fleet);
        
        System.out.println("\nСамая дешевая машина: " + Vehicle.findCheapest(fleet, Comparator.naturalOrder()));
	}
}

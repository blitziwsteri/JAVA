import java.util.Comparator;
import java.util.List;
import java.util.Objects ;

abstract class Vehicle implements Comparable<Vehicle> {

    protected String plateNumber; // Гос номер
    protected double dailyRate; // Цена аренды в сутки
    
    Vehicle(String plateNumber, double dailyRate){
        this.plateNumber = plateNumber;
        this.dailyRate = dailyRate;
    }

    abstract double calculateRentalCost(int days); // return days * dailyRate

    public String GetplateNumber(){
        return plateNumber;
    }
    
    public static <T> T findCheapest(List<T> vehicles, Comparator<T> comparator) {
        if (vehicles == null || vehicles.isEmpty()) {
            return null;
        }

        T cheapestVehicle = vehicles.get(0);

        for (T vehicle : vehicles) {
            if (comparator.compare(vehicle, cheapestVehicle) < 0) {
                cheapestVehicle = vehicle;
            }
        }

        return cheapestVehicle;
    }

    @Override 
    public String toString(){
        return plateNumber + " - " + dailyRate + " Р/сутки";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Vehicle)) return false;

        Vehicle other = (Vehicle) obj;
        return Objects.equals(plateNumber, other.plateNumber);
    }
    
    @Override 
    public int hashCode() {
        return Objects.hash(plateNumber);
    }
    
    @Override 
    public int compareTo(Vehicle other) {
        return Double.compare(this.dailyRate, other.dailyRate);
    }

}
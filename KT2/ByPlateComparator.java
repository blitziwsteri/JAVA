import java.util.Comparator;

public class ByPlateComparator implements Comparator<Vehicle> {

    @Override
    public int compare(Vehicle arg0, Vehicle arg1) {
        return arg0.GetplateNumber().compareTo(arg1.GetplateNumber());
    }
}
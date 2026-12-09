class Truck extends Vehicle implements Insurable{

    private double capacityTons;

    Truck(String plateNumber, double dailyRate, double capacityTons){
        super(plateNumber, dailyRate);
        this.capacityTons = capacityTons;
    }

    @Override 
    public double getInsuranceFee() {
        return dailyRate * 0.08;
    }

    @Override
    public double calculateRentalCost(int days){
        return days * dailyRate + 500 * days; 
    }
    
    // @Override 
    // public String toString(){
    //     return super.toString() + " - Грузоподъемность: " + capacityTons + " тонн";
    // }

}
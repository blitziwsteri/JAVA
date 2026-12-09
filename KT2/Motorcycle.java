class Motorcycle extends Vehicle{

    private double engineVolume; // Объем двигателя

    Motorcycle(String plateNumber, double dailyRate, double engineVolume){
        super(plateNumber, dailyRate);
        this.engineVolume = engineVolume;
    }

    @Override
    public double calculateRentalCost(int days){
        return days * dailyRate; 
    }
    
    // @Override 
    // public String toString(){
    //     return super.toString() + " - Объем двигателя: " + engineVolume + " см³";
    // }

}
class Car extends Vehicle implements Insurable{

    private int seats; // Кол-во сидений?

    Car(String plateNumber, double dailyRate, int seats){
        super(plateNumber, dailyRate);
        this.seats = seats;
    }

    @Override 
    public double getInsuranceFee() {
        return dailyRate * 0.05;
    }

    @Override
    public double calculateRentalCost(int days){
        return days > 7 ? days * dailyRate * 0.9 : days * dailyRate; 
    }
    
    // @Override 
    // public String toString(){
    //     return super.toString() + " - Количество сидений: " + seats;
    // }

}
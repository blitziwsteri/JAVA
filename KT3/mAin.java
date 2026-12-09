import world.*;

public class mAin {
    public static void main(String[] args) throws InterruptedException {
        Simulation simulation = new Simulation(SimulationSettings.defaults());
        simulation.run();
    }
}

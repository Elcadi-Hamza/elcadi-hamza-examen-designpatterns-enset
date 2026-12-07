package strategy;

public class TarificationExpress implements Tarification {

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        return 10 + 0.12 * distanceKm + 2 * poidsKg;
    }
}
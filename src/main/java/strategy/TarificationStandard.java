package strategy;

public class TarificationStandard implements Tarification {

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        return 5 + 0.08 * distanceKm + 1.50 * poidsKg;
    }
}
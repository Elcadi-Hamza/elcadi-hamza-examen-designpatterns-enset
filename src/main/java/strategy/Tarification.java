package strategy;

@FunctionalInterface
public interface Tarification {

    double calculerCout(double poidsKg, double distanceKm);
}
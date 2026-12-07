package adapter;

import strategy.Tarification;

import java.util.Objects;

public class AncienCalculateurAdapter implements Tarification {

    private final AncienCalculateur ancienCalculateur;

    public AncienCalculateurAdapter(AncienCalculateur ancienCalculateur) {
        this.ancienCalculateur = Objects.requireNonNull(ancienCalculateur);
    }

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {

        int poidsGrammes = Math.toIntExact(
                Math.round(poidsKg * 1000)
        );

        int prixCentimes = ancienCalculateur.prixCentimes(
                poidsGrammes, distanceKm
        );

        return prixCentimes / 100.0;
    }
}
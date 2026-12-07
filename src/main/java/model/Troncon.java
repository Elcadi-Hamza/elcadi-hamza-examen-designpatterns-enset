package model;

import strategy.Tarification;

import java.util.Objects;

public class Troncon {

    private final Site siteDepart;
    private final Site siteArrivee;
    private final double distanceKm;

    private Tarification tarification;

    public Troncon(Site siteDepart, Site siteArrivee,
                   double distanceKm, Tarification tarification) {

        this.siteDepart = Objects.requireNonNull(siteDepart);
        this.siteArrivee = Objects.requireNonNull(siteArrivee);

        if (!Double.isFinite(distanceKm) || distanceKm <= 0) {
            throw new IllegalArgumentException(
                    "La distance doit être positive"
            );
        }

        this.distanceKm = distanceKm;
        this.tarification = Objects.requireNonNull(tarification);
    }

    public double estimerCout(Colis colis) {
        return tarification.calculerCout(
                colis.getPoidsKg(),
                distanceKm
        );
    }

    public void setTarification(Tarification tarification) {
        this.tarification = Objects.requireNonNull(tarification);
    }

    public Site getSiteDepart() {
        return siteDepart;
    }

    public Site getSiteArrivee() {
        return siteArrivee;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public Tarification getTarification() {
        return tarification;
    }
}
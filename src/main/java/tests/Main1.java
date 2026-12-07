package tests;

import model.*;
import strategy.Tarification;

public class Main1 {

    public static void main(String[] args) {

        // Sites
        Site casablanca = new Site(
                "S1", "Casablanca", TypeSite.DEPOT
        );

        Site rabat = new Site(
                "S2", "Rabat", TypeSite.CENTRE_DE_TRI
        );

        Site kenitra = new Site(
                "S3", "Kenitra", TypeSite.POINT_RELAIS
        );

        // Parcel
        Colis colis = new Colis("COLIS001", 10);

        // Standard pricing (temporary implementation)
        Tarification standard = (poids, distance) ->
                5 + 0.08 * distance + 1.50 * poids;

        // Segments
        Troncon t1 = new Troncon(
                casablanca, rabat, 90, standard
        );

        Troncon t2 = new Troncon(
                rabat, kenitra, 45, standard
        );

        // Expedition
        Expedition expedition = new Expedition(colis);

        expedition.ajouterTroncon(t1);
        expedition.ajouterTroncon(t2);

        // Estimate cost
        System.out.println(
                "Coût : " + expedition.estimerCout() + " DH"
        );

        // Shipment
        expedition.expedier();

        System.out.println("Etat : " + expedition.getEtat());

        // Delivery
        expedition.confirmerLivraison();

        System.out.println("Etat : " + expedition.getEtat());
    }
}
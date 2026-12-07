package tests;

import model.*;
import strategy.Tarification;
import strategy.TarificationExpress;
import strategy.TarificationStandard;

public class Main2 {

    public static void main(String[] args) {

        Site casablanca = new Site(
                "S1", "Casablanca", TypeSite.DEPOT
        );

        Site rabat = new Site(
                "S2", "Rabat", TypeSite.CENTRE_DE_TRI
        );

        Site kenitra = new Site(
                "S3", "Kenitra", TypeSite.POINT_RELAIS
        );

        Colis colis = new Colis("COLIS001", 10);

        // Create pricing strategies
        Tarification standard = new TarificationStandard();
        Tarification express = new TarificationExpress();

        // Create segments
        Troncon t1 = new Troncon(
                casablanca, rabat, 90, standard
        );

        Troncon t2 = new Troncon(
                rabat, kenitra, 45, express
        );

        // Create expedition
        Expedition expedition = new Expedition(colis);

        expedition.ajouterTroncon(t1);
        expedition.ajouterTroncon(t2);

        // Calculate total cost
        System.out.println(
                "Cout initial : " + expedition.estimerCout() + " DH"
        );

        // Replace the pricing strategy of t2
        t2.setTarification(standard);

        System.out.println(
                "Cout apres changement : " + expedition.estimerCout() + " DH"
        );
    }
}

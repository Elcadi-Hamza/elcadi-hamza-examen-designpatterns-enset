package tests;

import decorator.ManutentionSpecialeDecorator;
import decorator.SuiviRenforceDecorator;
import model.*;
import strategy.Tarification;
import strategy.TarificationStandard;

public class Main4 {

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
        Tarification standard = new TarificationStandard();

        Troncon t1 = new Troncon(
                casablanca, rabat, 90, standard
        );
        Troncon t2 = new Troncon(
                rabat, kenitra, 45, standard
        );
        t1.setTarification(
                new SuiviRenforceDecorator(t1.getTarification())
        );
        t1.setTarification(
                new ManutentionSpecialeDecorator(t1.getTarification())
        );
        Expedition expedition = new Expedition(colis);
        expedition.ajouterTroncon(t1);
        expedition.ajouterTroncon(t2);
        System.out.println(
                "Cout total : " + expedition.estimerCout() + " DH"
        );
    }
}
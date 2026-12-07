package tests;

import model.*;
import observer.ObservateurExpedition;
import observer.ServiceInformationClientObserver;
import observer.TableauDeBordObserver;
import strategy.Tarification;
import strategy.TarificationStandard;

public class Main5 {

    public static void main(String[] args) {

        Site casablanca = new Site("S1", "Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("S2", "Rabat", TypeSite.CENTRE_DE_TRI);
        Colis colis = new Colis("COLIS001", 10);
        Tarification standard = new TarificationStandard();
        Troncon t1 = new Troncon(casablanca, rabat, 90, standard);
        Expedition expedition = new Expedition(colis);
        expedition.ajouterTroncon(t1);
        ObservateurExpedition tableau = new TableauDeBordObserver();
        ObservateurExpedition client = new ServiceInformationClientObserver();

        expedition.abonner(tableau);
        expedition.abonner(client);
        expedition.expedier();
        expedition.desabonner(client);
        expedition.confirmerLivraison();
    }
}
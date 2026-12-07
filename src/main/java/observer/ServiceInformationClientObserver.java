package observer;

import model.EtatExpedition;
import model.Expedition;

public class ServiceInformationClientObserver implements ObservateurExpedition {

    @Override
    public void mettreAJour(
            Expedition expedition,
            EtatExpedition ancienEtat,
            EtatExpedition nouvelEtat) {

        System.out.println(
                "[CLIENT] Votre expedition "
                        + expedition.getColis().getReference()
                        + " est maintenant : " + nouvelEtat
        );
    }
}
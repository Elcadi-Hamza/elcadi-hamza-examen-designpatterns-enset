package observer;

import model.EtatExpedition;
import model.Expedition;

public class TableauDeBordObserver implements ObservateurExpedition {

    @Override
    public void mettreAJour(
            Expedition expedition,
            EtatExpedition ancienEtat,
            EtatExpedition nouvelEtat) {

        System.out.println(
                "[TABLEAU DE BORD] Expedition "
                        + expedition.getColis().getReference()
                        + " : " + ancienEtat + " -> " + nouvelEtat
        );
    }
}
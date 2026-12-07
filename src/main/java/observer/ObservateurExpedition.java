package observer;

import model.EtatExpedition;
import model.Expedition;

public interface ObservateurExpedition {
    void mettreAJour(Expedition expedition, EtatExpedition ancienEtat, EtatExpedition nouvelEtat);
}
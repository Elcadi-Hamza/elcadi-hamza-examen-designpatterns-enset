package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Expedition {

    private final Colis colis;

    private final List<Troncon> itineraire = new ArrayList<>();

    private EtatExpedition etat = EtatExpedition.PREPARATION;

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis);
    }

    public void ajouterTroncon(Troncon troncon) {

        verifierEtatPreparation();

        Objects.requireNonNull(troncon);

        if (!itineraire.isEmpty()) {

            Troncon dernier = itineraire.get(itineraire.size() - 1);

            if (!dernier.getSiteArrivee()
                    .equals(troncon.getSiteDepart())) {

                throw new IllegalArgumentException(
                        "Les tronçons ne sont pas connectés"
                );
            }
        }

        itineraire.add(troncon);
    }

    public boolean itineraireValide() {

        if (itineraire.isEmpty()) {
            return false;
        }

        for (int i = 0; i < itineraire.size() - 1; i++) {

            Troncon actuel = itineraire.get(i);
            Troncon suivant = itineraire.get(i + 1);

            if (!actuel.getSiteArrivee()
                    .equals(suivant.getSiteDepart())) {
                return false;
            }
        }

        return true;
    }

    public double estimerCout() {

        if (!itineraireValide()) {
            throw new IllegalStateException(
                    "L'itinéraire n'est pas valide"
            );
        }

        double total = 0;

        for (Troncon troncon : itineraire) {
            total += troncon.estimerCout(colis);
        }

        return total;
    }

    public void expedier() {

        verifierEtatPreparation();

        if (!itineraireValide()) {
            throw new IllegalStateException(
                    "Impossible d'expédier : itinéraire invalide"
            );
        }

        etat = EtatExpedition.EN_TRANSIT;
    }

    public void confirmerLivraison() {

        if (etat != EtatExpedition.EN_TRANSIT) {
            throw new IllegalStateException(
                    "L'expédition doit être en transit"
            );
        }

        etat = EtatExpedition.LIVREE;
    }

    private void verifierEtatPreparation() {

        if (etat != EtatExpedition.PREPARATION) {
            throw new IllegalStateException(
                    "Modification interdite : état différent de PREPARATION"
            );
        }
    }

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getItineraire() {
        return Collections.unmodifiableList(itineraire);
    }

    public EtatExpedition getEtat() {
        return etat;
    }
}

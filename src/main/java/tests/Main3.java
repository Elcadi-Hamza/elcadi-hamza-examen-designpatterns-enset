package tests;

import adapter.AncienCalculateur;
import adapter.AncienCalculateurAdapter;
import strategy.Tarification;

public class Main3 {

    public static void main(String[] args) {

        AncienCalculateur ancien = (poidsGrammes, distanceKm) -> {

            System.out.println("Poids reçu : " + poidsGrammes + " g");

            return 1234; // 1234 centimes
        };

        Tarification tarification =
                new AncienCalculateurAdapter(ancien);

        double cout = tarification.calculerCout(10.0006, 90);

        System.out.println("Coût : " + cout + " DH");
    }
}
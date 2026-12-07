package app;


import model.Expedition;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import security.UtilisateurCourant;

@Component
public class AopTestRunner implements CommandLineRunner {

    private final Expedition expedition;

    public AopTestRunner(Expedition expedition) {
        this.expedition = expedition;
    }

    @Override
    public void run(String... args) {

        try {
            UtilisateurCourant.setRole("CLIENT");
            try {
                expedition.expedier();
            } catch (SecurityException e) {
                System.out.println(e.getMessage());
            }

            System.out.println("Etat apres refus : " + expedition.getEtat());

            UtilisateurCourant.setRole("AGENT");
            expedition.expedier();
            expedition.confirmerLivraison();

            System.out.println("Etat final : " + expedition.getEtat());

        } finally {
            UtilisateurCourant.clear();
        }
    }
}
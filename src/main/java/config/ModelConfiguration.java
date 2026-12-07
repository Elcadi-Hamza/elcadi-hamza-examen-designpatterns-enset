package config;

import model.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import strategy.TarificationStandard;

@Configuration
public class ModelConfiguration {

    @Bean
    public Expedition expedition() {
        Site casablanca = new Site("S1", "Casablanca", TypeSite.DEPOT);

        Site rabat = new Site("S2", "Rabat", TypeSite.CENTRE_DE_TRI);

        Colis colis = new Colis("COLIS001", 10);

        Troncon troncon = new Troncon(casablanca,rabat,90,new TarificationStandard());
        Expedition expedition = new Expedition(colis);
        expedition.ajouterTroncon(troncon);

        return expedition;
    }
}
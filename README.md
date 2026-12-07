```mermaid

classDiagram
direction TB

class Site {
  -String code
  -String nom
  -TypeSite type
  +getCode() String
  +getNom() String
  +getType() TypeSite
}

class TypeSite {
  <<enumeration>>
  DEPOT
  CENTRE_DE_TRI
  POINT_RELAIS
}

class Colis {
  -String reference
  -double poidsKg
  +getReference() String
  +getPoidsKg() double
}

class EtatExpedition {
  <<enumeration>>
  PREPARATION
  EN_TRANSIT
  LIVREE
}

class Expedition {
  -Colis colis
  -List~Troncon~ itineraire
  -EtatExpedition etat
  -List~ObservateurExpedition~ observateurs
  +ajouterTroncon(Troncon) void
  +itineraireValide() boolean
  +estimerCout() double
  +expedier() void
  +confirmerLivraison() void
  +abonner(ObservateurExpedition) void
  +desabonner(ObservateurExpedition) void
  -changerEtat(EtatExpedition) void
  -notifierObservateurs(EtatExpedition, EtatExpedition) void
}

class Troncon {
  -Site siteDepart
  -Site siteArrivee
  -double distanceKm
  -Tarification tarification
  +estimerCout(Colis) double
  +setTarification(Tarification) void
}

class Tarification {
  <<interface>>
  +calculerCout(double, double) double
}

class TarificationStandard {
  +calculerCout(double, double) double
}

class TarificationExpress {
  +calculerCout(double, double) double
}

class AncienCalculateur {
  <<legacy API contract>>
  +prixCentimes(int, double) int
}

class AncienCalculateurAdapter {
  -AncienCalculateur ancienCalculateur
  +calculerCout(double, double) double
}

class OptionTarificationDecorator {
  <<abstract decorator>>
  #Tarification tarification
  +calculerCout(double, double) double
}

class SuiviRenforceDecorator {
  +calculerCout(double, double) double
}

class ManutentionSpecialeDecorator {
  +calculerCout(double, double) double
}

class ObservateurExpedition {
  <<interface>>
  +mettreAJour(Expedition, EtatExpedition, EtatExpedition) void
}

class TableauDeBordObserver {
  +mettreAJour(Expedition, EtatExpedition, EtatExpedition) void
}

class ServiceInformationClientObserver {
  +mettreAJour(Expedition, EtatExpedition, EtatExpedition) void
}

Site --> TypeSite
Expedition "1" *-- "1" Colis : colis
Expedition "1" *-- "1..*" Troncon : itineraire
Expedition --> EtatExpedition
Troncon --> "1" Site : depart
Troncon --> "1" Site : arrivee

Troncon --> Tarification : utilise

Tarification <|.. TarificationStandard
Tarification <|.. TarificationExpress
Tarification <|.. AncienCalculateurAdapter
Tarification <|.. OptionTarificationDecorator

AncienCalculateurAdapter --> AncienCalculateur : adapte

OptionTarificationDecorator o--> Tarification : enveloppe
OptionTarificationDecorator <|-- SuiviRenforceDecorator
OptionTarificationDecorator <|-- ManutentionSpecialeDecorator

Expedition o--> "0..*" ObservateurExpedition : abonnés
ObservateurExpedition <|.. TableauDeBordObserver
ObservateurExpedition <|.. ServiceInformationClientObserver

```
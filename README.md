# Système de préparation et de suivi des expéditions de colis

**Examen Design Patterns — FI GLSID — ENSET Mohammedia**  
**Réalisé par : Elcadi Hamza — GLSID3**

Application Java de gestion des expéditions de colis entre plusieurs sites. Une expédition contient un colis et un itinéraire ordonné composé d'un ou plusieurs tronçons. Le système calcule le coût de l'expédition, gère son cycle de vie et notifie les composants abonnés lors des changements d'état.

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Règles de gestion](#règles-de-gestion)
- [Architecture du projet](#architecture-du-projet)
- [Patterns et mécanismes utilisés](#patterns-et-mécanismes-utilisés)
- [Diagrammes UML](#diagrammes-uml)
- [Technologies](#technologies)
- [Installation et lancement](#installation-et-lancement)
- [Scénarios de test](#scénarios-de-test)
- [Améliorations possibles](#améliorations-possibles)

## Fonctionnalités

- Création d'un colis et d'une expédition.
- Gestion des sites : dépôt, centre de tri et point relais.
- Création d'un itinéraire composé de tronçons connectés.
- Choix d'une politique tarifaire standard ou express pour chaque tronçon.
- Réutilisation d'un ancien calculateur grâce à un adaptateur.
- Ajout cumulable d'options au coût d'un tronçon.
- Estimation du coût total de l'expédition.
- Gestion des états `PREPARATION`, `EN_TRANSIT` et `LIVREE`.
- Notification du tableau de bord et du service d'information client.
- Journalisation des appels et contrôle d'accès avec Spring AOP.
- Interface graphique JavaFX pour manipuler les expéditions.

## Règles de gestion

### Modèle métier

- Un colis possède une référence et un poids strictement positif, exprimé en kilogrammes.
- Un site possède un code, un nom et un type (`DEPOT`, `CENTRE_DE_TRI` ou `POINT_RELAIS`).
- Un tronçon relie un site de départ à un site d'arrivée et possède une distance strictement positive, exprimée en kilomètres.
- Le site d'arrivée d'un tronçon doit être le site de départ du tronçon suivant.
- Une expédition doit posséder un itinéraire valide pour pouvoir être estimée ou expédiée.

### Calcul du coût

Pour un poids `p` en kilogrammes et une distance `d` en kilomètres :

| Politique | Formule |
|---|---|
| Standard | `5 + 0.08 × d + 1.50 × p` DH |
| Express | `10 + 0.12 × d + 2 × p` DH |

Le coût d'une expédition est la somme des coûts de ses tronçons, options comprises.

Options disponibles :

| Option | Coût supplémentaire |
|---|---:|
| Suivi renforcé | +3 DH |
| Manutention spéciale | +7 DH |

Les options peuvent être combinées sur un même tronçon.

### Cycle de vie

```text
PREPARATION  -- expedier() -->  EN_TRANSIT  -- confirmerLivraison() -->  LIVREE
```

- Seul l'état `PREPARATION` permet de modifier l'itinéraire.
- `expedier()` est autorisée uniquement depuis `PREPARATION` et si l'itinéraire est valide.
- `confirmerLivraison()` est autorisée uniquement depuis `EN_TRANSIT`.
- Un appel non autorisé est refusé. L'état reste inchangé.
- Les observateurs sont notifiés uniquement après un changement d'état réussi.

## Architecture du projet

L'arborescence ci-dessous correspond à l'organisation proposée pour le projet :

```text
examen-design-patterns/
├── pom.xml
├── README.md
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── ma/enset/logistique/
    │   │       ├── Application.java
    │   │       ├── model/
    │   │       │   ├── Site.java
    │   │       │   ├── TypeSite.java
    │   │       │   ├── Colis.java
    │   │       │   ├── Troncon.java
    │   │       │   ├── Expedition.java
    │   │       │   └── EtatExpedition.java
    │   │       ├── strategy/
    │   │       │   ├── Tarification.java
    │   │       │   ├── TarificationStandard.java
    │   │       │   └── TarificationExpress.java
    │   │       ├── adapter/
    │   │       │   ├── AncienCalculateur.java
    │   │       │   └── AncienCalculateurAdapter.java
    │   │       ├── decorator/
    │   │       │   ├── OptionTarificationDecorator.java
    │   │       │   ├── SuiviRenforceDecorator.java
    │   │       │   └── ManutentionSpecialeDecorator.java
    │   │       ├── observer/
    │   │       │   ├── ObservateurExpedition.java
    │   │       │   ├── TableauDeBordObserver.java
    │   │       │   └── ServiceInformationClientObserver.java
    │   │       ├── aspect/
    │   │       │   ├── JournalisationAspect.java
    │   │       │   └── ControleAccesAspect.java
    │   │       ├── security/
    │   │       │   └── UtilisateurCourant.java
    │   │       ├── config/
    │   │       │   └── ModelConfiguration.java
    │   │       ├── factory/
    │   │       │   └── ExpeditionFactory.java
    │   │       └── ui/
    │   │           ├── MainApp.java
    │   │           └── ExpeditionController.java
    │   └── resources/
    │       └── ui/
    │           └── main-view.fxml
    │
    └── test/
        └── java/
            └── ma/enset/logistique/
                ├── ExpeditionTest.java
                ├── TarificationTest.java
                ├── AdapterTest.java
                ├── DecoratorTest.java
                └── ObserverTest.java
```

> L'arborescence est une organisation de référence. Adaptez les noms de fichiers ou de packages si votre dépôt contient déjà une structure différente.

## Patterns et mécanismes utilisés

| Contrainte | Pattern / mécanisme | Classes principales | Rôle |
|---|---|---|---|
| a | Strategy | `Tarification`, `TarificationStandard`, `TarificationExpress`, `Troncon` | Encapsuler les politiques tarifaires et permettre leur remplacement à l'exécution. |
| b | Adapter | `AncienCalculateur`, `AncienCalculateurAdapter` | Adapter l'ancien calculateur à l'interface `Tarification`, avec conversion des unités. |
| c | Machine à états avec enum et gardes | `EtatExpedition`, `Expedition` | Contrôler les transitions et refuser les opérations interdites. |
| d | Observer | `ObservateurExpedition`, `TableauDeBordObserver`, `ServiceInformationClientObserver` | Notifier les abonnés après chaque changement d'état réussi. |
| e | Decorator | `OptionTarificationDecorator`, `SuiviRenforceDecorator`, `ManutentionSpecialeDecorator` | Ajouter dynamiquement et cumulativement des options tarifaires. |
| f | AOP | `JournalisationAspect` | Journaliser le nom de la méthode et l'issue de l'appel (succès ou exception). |
| g | AOP | `ControleAccesAspect`, `UtilisateurCourant` | Réserver l'expédition et la confirmation de livraison au rôle `AGENT`. |

### Strategy

`Troncon` utilise l'interface `Tarification`. Les stratégies `TarificationStandard` et `TarificationExpress` implémentent cette interface. La politique peut être remplacée avec `setTarification()` sans modifier la classe `Troncon`.

### Adapter

`AncienCalculateurAdapter` implémente `Tarification` et délègue le calcul à `AncienCalculateur`. Il convertit le poids en kilogrammes vers des grammes avec `Math.round(poidsKg * 1000)`, puis convertit le résultat en centimes vers des dirhams en le divisant par `100.0`.

### Decorator

`OptionTarificationDecorator` enveloppe une autre `Tarification`. `SuiviRenforceDecorator` ajoute 3 DH et `ManutentionSpecialeDecorator` ajoute 7 DH. Les décorateurs peuvent être empilés pour cumuler les options.

### Observer

`Expedition` joue le rôle de sujet. Elle permet aux composants de s'abonner et de se désabonner. Après une transition valide, elle notifie chaque `ObservateurExpedition` avec l'ancien et le nouvel état.

### AOP

- `JournalisationAspect` intercepte les méthodes du modèle et consigne leur issue.
- `ControleAccesAspect` vérifie le rôle avant les appels à `expedier()` et `confirmerLivraison()`.
- L'ordre des aspects est configuré pour que la journalisation englobe le contrôle d'accès : un refus est lui aussi journalisé comme une exception.

**Limite de la configuration proposée :** Spring AOP intercepte les appels effectués à travers des beans Spring proxifiés. Les objets Java créés directement avec `new` ne sont pas automatiquement interceptés. Le rôle stocké dans `UtilisateurCourant` est une simulation pédagogique, et non un système complet d'authentification.

## Diagrammes UML

Les diagrammes suivants utilisent Mermaid. GitHub peut afficher les blocs `mermaid` directement dans le README.

### 1. Diagramme de classes — Modèle et patterns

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

### 2. Diagramme — AOP et interface JavaFX

```mermaid
classDiagram
 direction TB

 class Application {
   +main(String[]) void
 }

 class MainApp {
   -ConfigurableApplicationContext springContext
   +init() void
   +start(Stage) void
   +stop() void
 }

 class ExpeditionController {
   -ExpeditionFactory expeditionFactory
   -Expedition expedition
   +creerExpedition() void
   +ajouterTroncon() void
   +estimerCout() void
   +expedier() void
   +confirmerLivraison() void
   -avecRole(Runnable) void
   -refreshButtons() void
 }

 class ExpeditionFactory {
   -ApplicationContext context
   +creer(Colis) Expedition
 }

 class ModelConfiguration {
   +expedition(Colis) Expedition
 }

 class JournalisationAspect {
   +journaliser(ProceedingJoinPoint) Object
 }

 class ControleAccesAspect {
   +verifierAcces(ProceedingJoinPoint) Object
 }

 class UtilisateurCourant {
   <<utility>>
   -ThreadLocal~String~ ROLE
   +setRole(String) void
   +getRole() String
   +estAgent() boolean
   +clear() void
 }

 class Expedition {
   +expedier() void
   +confirmerLivraison() void
 }

 Application --> MainApp : launches
 MainApp --> ExpeditionController : loads
 ExpeditionController --> ExpeditionFactory : uses
 ExpeditionFactory --> ModelConfiguration : requests bean
 ExpeditionFactory ..> Expedition : creates
 ModelConfiguration ..> Expedition : configures

 JournalisationAspect ..> Expedition : intercepts model methods
 ControleAccesAspect ..> Expedition : controls sensitive methods
 ControleAccesAspect ..> UtilisateurCourant : checks role
 ExpeditionController ..> UtilisateurCourant : sets current role
```

## Technologies

- Java
- Maven
- Spring Boot
- Spring AOP / AspectJ annotations
- JavaFX
- FXML

Les versions exactes des dépendances doivent rester cohérentes avec le JDK et le `pom.xml` du dépôt.

## Installation et lancement

### Prérequis

- JDK installé et configuré dans `JAVA_HOME`.
- Maven installé, ou le Maven Wrapper du projet (`mvnw` / `mvnw.cmd`).
- Dépendances JavaFX et Spring déclarées dans `pom.xml`.

Vérifier les outils :

```bash
java -version
mvn -version
```

### Lancer l'interface JavaFX

Depuis le dossier contenant `pom.xml` :

```bash
mvn clean javafx:run
```

Si le projet utilise Maven Wrapper :

```bash
./mvnw clean javafx:run
```

Sous Windows :

```bat
mvnw.cmd clean javafx:run
```

## Scénarios de test

Les scénarios suivants permettent de vérifier les principales contraintes de l'examen.

| Test | Données / action | Résultat attendu |
|---|---|---|
| Modèle | Casablanca → Rabat (90 km), puis Rabat → Kénitra (45 km), colis de 10 kg, tarif standard | Coût total : 50,80 DH. |
| Strategy | Premier tronçon standard, second express, puis remplacement du tarif express par standard | 62,60 DH avant remplacement, puis 50,80 DH après remplacement. |
| Adapter | Entrée `10.0006 kg`, calculateur retournant `1234` centimes | Poids transmis : `10001 g` ; résultat : `12.34 DH`. |
| Decorator | Tarif standard sur deux tronçons ; deux options sur le premier | Premier tronçon : 37,20 DH ; second : 23,60 DH ; total : 60,80 DH. |
| Observer | Abonner le tableau de bord et le service client, expédier, désabonner le service client, confirmer la livraison | Les deux observateurs sont notifiés à l'expédition ; seul le tableau de bord est notifié à la livraison. |
| AOP | Tenter l'expédition avec `CLIENT`, puis avec `AGENT` | `CLIENT` est refusé et l'état reste `PREPARATION` ; `AGENT` peut expédier et confirmer la livraison. |

## Améliorations possibles

Les patterns suivants peuvent être ajoutés si l'on souhaite étendre le système :

| Pattern | Application possible | Bénéfice |
|---|---|---|
| Builder | `ExpeditionBuilder` | Construire une expédition complète avec des validations regroupées dans `build()`. |
| Prototype | Copie d'itinéraires types | Réutiliser un itinéraire connu pour plusieurs colis sans recréer chaque tronçon. |
| Singleton | `CatalogueSites` | Centraliser le catalogue de sites partagé par l'application. |

Ces éléments sont des pistes d'amélioration et ne sont pas présentés ici comme des patterns déjà implémentés dans le modèle principal. Le scope Spring `prototype` utilisé pour obtenir une nouvelle instance d'un bean `Expedition` est un scope de conteneur ; à lui seul, il ne constitue pas l'implémentation du GoF Prototype.

## Auteur

**Elcadi Hamza**  
Filière Génie du Logiciel et des Systèmes Informatiques Distribués (GLSID3)  
ENSET Mohammedia

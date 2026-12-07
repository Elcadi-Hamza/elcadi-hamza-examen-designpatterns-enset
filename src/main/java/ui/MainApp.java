package ui;

import adapter.AncienCalculateur;
import adapter.AncienCalculateurAdapter;
import decorator.ManutentionSpecialeDecorator;
import decorator.SuiviRenforceDecorator;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.*;
import observer.ObservateurExpedition;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import security.UtilisateurCourant;
import strategy.Tarification;
import strategy.TarificationExpress;
import strategy.TarificationStandard;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainApp extends Application {

    private ConfigurableApplicationContext ctx;
    private Expedition exp;

    private final Map<String, Site> sites = new LinkedHashMap<>();

    private final Label lblEtat = new Label();
    private final Label lblCout = new Label();
    private final TableView<Troncon> table = new TableView<>();
    private final TextArea log = new TextArea();

    private final ComboBox<String> cbRole = new ComboBox<>();
    private final ComboBox<String> cbDepart = new ComboBox<>();
    private final ComboBox<String> cbArrivee = new ComboBox<>();
    private final ComboBox<String> cbTarif = new ComboBox<>();
    private final TextField tfDistance = new TextField("50");
    private final CheckBox chkSuivi = new CheckBox("Suivi renforcé (+3 DH)");
    private final CheckBox chkManut = new CheckBox("Manutention spéciale (+7 DH)");
    private final CheckBox chkTableau = new CheckBox("Tableau de bord");
    private final CheckBox chkClient = new CheckBox("Service client");

    private final ObservateurExpedition tableau = (e, a, n) ->
            log("[TABLEAU DE BORD] " + e.getColis().getReference() + " : " + a + " -> " + n);
    private final ObservateurExpedition client = (e, a, n) ->
            log("[CLIENT] Votre colis " + e.getColis().getReference() + " est maintenant : " + n);

    // ---------- Spring démarre ici ----------
    @Override
    public void init() {
        ctx = new SpringApplicationBuilder(app.Application.class)
                .headless(false)
                .run(getParameters().getRaw().toArray(new String[0]));
    }

    @Override
    public void stop() {
        if (ctx != null) ctx.close();
        UtilisateurCourant.clear();
    }

    @Override
    public void start(Stage stage) {
        sites.put("Casablanca", new Site("S1", "Casablanca", TypeSite.DEPOT));
        sites.put("Rabat", new Site("S2", "Rabat", TypeSite.CENTRE_DE_TRI));
        sites.put("Kenitra", new Site("S3", "Kenitra", TypeSite.POINT_RELAIS));
        sites.put("Tanger", new Site("S4", "Tanger", TypeSite.DEPOT));

        // --- Barre du haut : rôle + état + coût ---
        cbRole.getItems().addAll("AGENT", "CLIENT");
        cbRole.setValue("AGENT");
        UtilisateurCourant.setRole("AGENT");
        cbRole.setOnAction(e -> {
            UtilisateurCourant.setRole(cbRole.getValue());
            log("Rôle courant : " + cbRole.getValue());
        });
        lblEtat.setStyle("-fx-font-weight:bold; -fx-font-size:15px;");
        lblCout.setStyle("-fx-font-weight:bold; -fx-font-size:15px;");
        HBox top = new HBox(15, new Label("Rôle :"), cbRole, new Separator(),
                lblEtat, new Separator(), lblCout);
        top.setPadding(new Insets(10));

        // --- Table des tronçons ---
        table.getColumns().add(col("Départ", t -> t.getSiteDepart().getNom()));
        table.getColumns().add(col("Arrivée", t -> t.getSiteArrivee().getNom()));
        table.getColumns().add(col("Distance (km)", t -> String.valueOf(t.getDistanceKm())));
        table.getColumns().add(col("Coût (DH)", t ->
                String.format("%.2f", t.estimerCout(exp.getColis()))));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // --- Formulaire d'ajout de tronçon ---
        cbDepart.getItems().addAll(sites.keySet());
        cbArrivee.getItems().addAll(sites.keySet());
        cbDepart.setValue("Casablanca");
        cbArrivee.setValue("Rabat");
        cbTarif.getItems().addAll("Standard", "Express", "Ancien calculateur");
        cbTarif.setValue("Standard");

        Button btnAjouter = new Button("Ajouter le tronçon");
        btnAjouter.setOnAction(e -> action("ajouterTroncon", this::ajouterTroncon));

        VBox form = new VBox(8,
                new Label("Nouveau tronçon"),
                new Label("Départ"), cbDepart,
                new Label("Arrivée"), cbArrivee,
                new Label("Distance (km)"), tfDistance,
                new Label("Tarif"), cbTarif,
                chkSuivi, chkManut, btnAjouter,
                new Separator(),
                new Label("Abonnements"), chkTableau, chkClient);
        form.setPadding(new Insets(10));
        form.setPrefWidth(230);

        chkTableau.selectedProperty().addListener((o, a, sel) -> {
            if (sel) exp.abonner(tableau); else exp.desabonner(tableau);
        });
        chkClient.selectedProperty().addListener((o, a, sel) -> {
            if (sel) exp.abonner(client); else exp.desabonner(client);
        });

        // --- Boutons d'action ---
        Button btnExpedier = new Button("Expédier");
        btnExpedier.setOnAction(e -> action("expedier", () -> exp.expedier()));
        Button btnLivrer = new Button("Confirmer livraison");
        btnLivrer.setOnAction(e -> action("confirmerLivraison", () -> exp.confirmerLivraison()));
        Button btnNouvelle = new Button("Nouvelle expédition");
        btnNouvelle.setOnAction(e -> nouvelleExpedition());
        HBox actions = new HBox(10, btnExpedier, btnLivrer, btnNouvelle);
        actions.setPadding(new Insets(10));

        log.setEditable(false);
        log.setPrefRowCount(8);

        VBox center = new VBox(5, table, actions, new Label("Journal :"), log);
        center.setPadding(new Insets(10));
        VBox.setVgrow(table, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setLeft(form);
        root.setCenter(center);

        nouvelleExpedition();

        stage.setTitle("Gestion des expéditions");
        stage.setScene(new Scene(root, 900, 650));
        stage.show();
    }

    // ---------- Logique ----------
    private void nouvelleExpedition() {
        // le bean est "prototype" : on obtient une nouvelle expédition (proxy AOP)
        exp = ctx.getBean(Expedition.class);
        chkTableau.setSelected(false);
        chkClient.setSelected(false);
        chkTableau.setSelected(true);
        chkClient.setSelected(true);
        log("--- Nouvelle expédition " + exp.getColis().getReference() + " ---");
        refresh();
    }

    private void ajouterTroncon() {
        double distance = Double.parseDouble(tfDistance.getText().trim().replace(',', '.'));

        Tarification t = switch (cbTarif.getValue()) {
            case "Express" -> new TarificationExpress();
            case "Ancien calculateur" -> {
                // ancien calculateur : 5 DH + 0,08/km + 1,5 DH/kg, en centimes
                AncienCalculateur ancien = (g, km) -> (int) Math.round(500 + 8 * km + 0.15 * g);
                yield new AncienCalculateurAdapter(ancien);
            }
            default -> new TarificationStandard();
        };
        if (chkSuivi.isSelected()) t = new SuiviRenforceDecorator(t);
        if (chkManut.isSelected()) t = new ManutentionSpecialeDecorator(t);

        Troncon troncon = new Troncon(sites.get(cbDepart.getValue()),
                sites.get(cbArrivee.getValue()), distance, t);
        exp.ajouterTroncon(troncon);
    }

    private void action(String nom, Runnable r) {
        try {
            r.run();
            log(nom + " : SUCCES");
        } catch (RuntimeException ex) {
            log(nom + " : REFUSE -> " + ex.getMessage());
        }
        refresh();
    }

    private void refresh() {
        lblEtat.setText("État : " + exp.getEtat());
        List<Troncon> items = exp.getItineraire();
        table.setItems(FXCollections.observableArrayList(items));
        try {
            lblCout.setText(String.format("Coût total : %.2f DH", exp.estimerCout()));
        } catch (RuntimeException ex) {
            lblCout.setText("Coût total : -");
        }
        if (!items.isEmpty()) { // proposer le prochain départ = dernière arrivée
            cbDepart.setValue(items.get(items.size() - 1).getSiteArrivee().getNom());
        }
    }

    private void log(String msg) {
        log.appendText(msg + "\n");
    }

    private TableColumn<Troncon, String> col(String titre, java.util.function.Function<Troncon, String> f) {
        TableColumn<Troncon, String> c = new TableColumn<>(titre);
        c.setCellValueFactory(cell -> new SimpleStringProperty(f.apply(cell.getValue())));
        return c;
    }
}
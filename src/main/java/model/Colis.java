package model;

public class Colis {

    private final String reference;
    private final double poidsKg;

    public Colis(String reference, double poidsKg) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La référence est obligatoire");
        }

        if (!Double.isFinite(poidsKg) || poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids doit être positif");
        }

        this.reference = reference;
        this.poidsKg = poidsKg;
    }

    public String getReference() {
        return reference;
    }

    public double getPoidsKg() {
        return poidsKg;
    }
}
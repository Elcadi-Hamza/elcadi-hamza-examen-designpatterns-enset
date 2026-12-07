package decorator;

import strategy.Tarification;

import java.util.Objects;

public abstract class OptionTarificationDecorator implements Tarification {

    protected final Tarification tarification;

    public OptionTarificationDecorator(Tarification tarification) {
        this.tarification = Objects.requireNonNull(tarification);
    }

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        return tarification.calculerCout(poidsKg, distanceKm);
    }
}
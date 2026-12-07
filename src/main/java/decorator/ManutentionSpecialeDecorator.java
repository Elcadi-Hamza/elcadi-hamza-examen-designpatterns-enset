package decorator;

import strategy.Tarification;

public class ManutentionSpecialeDecorator
        extends OptionTarificationDecorator {

    public ManutentionSpecialeDecorator(Tarification tarification) {
        super(tarification);
    }

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        return super.calculerCout(poidsKg, distanceKm) + 7;
    }
}
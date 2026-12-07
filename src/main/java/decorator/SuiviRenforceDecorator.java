package decorator;

import strategy.Tarification;

public class SuiviRenforceDecorator extends OptionTarificationDecorator {
    public SuiviRenforceDecorator(Tarification tarification) {
        super(tarification);
    }
    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        return super.calculerCout(poidsKg, distanceKm) + 3;
    }
}

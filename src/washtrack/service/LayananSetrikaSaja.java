package washtrack.service;

import washtrack.model.StatusCucian;

public class LayananSetrikaSaja extends LayananLaundry {

    public LayananSetrikaSaja() {
        super("Setrika Saja", 4000);
    }

    public static final double BERAT_MINIMAL = 1;

    @Override
    public double hitungBiaya(double beratKg) {
        return super.hitungBiaya(Math.max(beratKg, BERAT_MINIMAL));
    }

    @Override
    public String getCatatanTarif() {
        return "Minimal ditagih 1 kg";
    }

    @Override
    public StatusCucian[] getTahapan() {
        return new StatusCucian[] {
            StatusCucian.DISETRIKA
        };
    }

    @Override
    public int getDurasiPerTahap() {
        return 6000;
    }
}
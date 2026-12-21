package washtrack.service;

import washtrack.model.StatusCucian;

public class LayananExpress extends LayananLaundry {

    public LayananExpress() {
        super("Express", 12000);
    }

    @Override
    public int getPrioritas() {
        return PRIORITAS_EXPRESS;
    }

    public static final double BIAYA_PRIORITAS = 5000;

    @Override
    public double hitungBiaya(double beratKg) {
        return super.hitungBiaya(beratKg) + BIAYA_PRIORITAS;
    }

    @Override
    public String getCatatanTarif() {
        return "Termasuk biaya prioritas " + formatRupiah(BIAYA_PRIORITAS);
    }

    @Override
    public StatusCucian[] getTahapan() {
        return new StatusCucian[] {
            StatusCucian.DICUCI,
            StatusCucian.DIKERINGKAN,
            StatusCucian.DISETRIKA
        };
    }

    @Override
    public int getDurasiPerTahap() {
        return 4500;
    }
}

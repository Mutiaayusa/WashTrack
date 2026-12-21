package washtrack.service;

import washtrack.model.StatusCucian;

public class LayananCuciKering extends LayananLaundry {

    public LayananCuciKering() {
        super("Cuci Kering Hemat", 5000);
    }

    public static final double BERAT_DISKON = 5;
    public static final double PERSEN_DISKON = 0.10;

    @Override
    public double hitungBiaya(double beratKg) {
        double biaya = super.hitungBiaya(beratKg);
        return beratKg >= BERAT_DISKON ? biaya * (1 - PERSEN_DISKON) : biaya;
    }

    @Override
    public String getCatatanTarif() {
        return "Diskon 10% untuk cucian 5 kg ke atas";
    }

    @Override
    public StatusCucian[] getTahapan() {
        return new StatusCucian[] {
            StatusCucian.DICUCI,
            StatusCucian.DIKERINGKAN
        };
    }

    @Override
    public int getDurasiPerTahap() {
        return 10000;
    }
}
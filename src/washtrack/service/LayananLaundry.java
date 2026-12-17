package washtrack.service;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import washtrack.model.StatusCucian;

public abstract class LayananLaundry {
    private final String namaLayanan;
    private final double tarifPerKg;

    public LayananLaundry(String namaLayanan, double tarifPerKg) {
        this.namaLayanan = namaLayanan;
        this.tarifPerKg = tarifPerKg;
    }

    public double hitungBiaya(double beratKg) {
        return beratKg * tarifPerKg;
    }

    public String getNamaLayanan() {
        return namaLayanan;
    }

    public double getTarifPerKg() {
        return tarifPerKg;
    }

    public int getEstimasiTotalDetik() {
        int totalMs = getTahapan().length * getDurasiPerTahap();
        return (int) Math.ceil(totalMs / 1000.0);
    }

    public abstract StatusCucian[] getTahapan();

    public abstract int getDurasiPerTahap();

    public static String formatRupiah(double nominal) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols();
        simbol.setGroupingSeparator('.');
        simbol.setDecimalSeparator(',');
        DecimalFormat format = new DecimalFormat("#,##0", simbol);
        return "Rp " + format.format(Math.round(nominal));
    }

    @Override
    public String toString() {
        return namaLayanan + " - " + formatRupiah(tarifPerKg) + "/kg";
    }
}

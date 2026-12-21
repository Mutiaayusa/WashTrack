package washtrack.service;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import washtrack.model.StatusCucian;

public abstract class LayananLaundry {
    public static final int JEDA_PERSIAPAN_MS = 2000;
    public static final int JEDA_ANTAR_TAHAP_MS = 1000;

    public static final int PRIORITAS_EXPRESS = 1;
    public static final int PRIORITAS_REGULER = 2;

    private final String namaLayanan;
    private final double tarifPerKg;

    public LayananLaundry(String namaLayanan, double tarifPerKg) {
        this.namaLayanan = namaLayanan;
        this.tarifPerKg = tarifPerKg;
    }

    public double hitungBiaya(double beratKg) {
        return beratKg * tarifPerKg;
    }

    /** Catatan aturan harga khusus layanan; kosong untuk layanan standar. */
    public String getCatatanTarif() {
        return "Tarif standar per kg";
    }

    public String getNamaLayanan() {
        return namaLayanan;
    }

    public double getTarifPerKg() {
        return tarifPerKg;
    }

    // Semakin kecil angkanya, semakin tinggi prioritas antrean di mesin cuci
    public int getPrioritas() {
        return PRIORITAS_REGULER;
    }

    public boolean isPrioritasExpress() {
        return getPrioritas() == PRIORITAS_EXPRESS;
    }

    public String getKeteranganLayanan() {
        return isPrioritasExpress() ? "Prioritas Antrean + Cepat" : "Antrean Standar";
    }

    public int getEstimasiTotalDetik() {
        int jumlahTahap = getTahapan().length;
        int totalMs = JEDA_PERSIAPAN_MS
            + (jumlahTahap * getDurasiPerTahap())
            + (Math.max(0, jumlahTahap - 1) * JEDA_ANTAR_TAHAP_MS);
        return (int) Math.ceil(totalMs / 1000.0);
    }

    public String getRingkasanTahapan() {
        StatusCucian[] daftar = getTahapan();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftar.length; i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(daftar[i].getLabelLangkah());
        }
        return sb.toString();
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
        if (isPrioritasExpress()) {
            return namaLayanan + " (Prioritas) - " + formatRupiah(tarifPerKg) + "/kg";
        }
        return namaLayanan + " - " + formatRupiah(tarifPerKg) + "/kg";
    }
}

package washtrack.worker;

import washtrack.model.PesananLaundry;
import washtrack.service.LayananLaundry;

/**
 * Menghitung dan memperbarui sisa waktu estimasi serta lama pengerjaan
 * sebuah pesanan selama thread mesin berjalan (di sela Thread.sleep()).
 */
class PelacakEstimasi {
    private final PesananLaundry pesanan;
    private final long waktuMulaiMs;
    private final int totalLangkah;
    private final int jedaMs;

    PelacakEstimasi(PesananLaundry pesanan, int totalLangkah, int jedaMs) {
        this.pesanan = pesanan;
        this.waktuMulaiMs = System.currentTimeMillis();
        this.totalLangkah = totalLangkah;
        this.jedaMs = jedaMs;
    }

    /** Sisa milidetik = langkah tersisa x jeda + jeda antar tahap yang belum dilewati. */
    int hitungSisaMs(int langkahSelesai, int sisaTahapSetelahIni) {
        return ((totalLangkah - langkahSelesai) * jedaMs)
            + (sisaTahapSetelahIni * LayananLaundry.JEDA_ANTAR_TAHAP_MS);
    }

    /** Memperbarui lama pengerjaan (detik) dan sisa estimasi (detik) pada pesanan. */
    void perbarui(int sisaMs) {
        pesanan.setDurasiBerjalanDetik((int) ((System.currentTimeMillis() - waktuMulaiMs) / 1000L));
        pesanan.setEstimasiDetik((int) Math.ceil(sisaMs / 1000.0));
    }

    /** Dipanggil saat cucian selesai: estimasi menjadi 0. */
    void tandaiSelesai() {
        pesanan.setDurasiBerjalanDetik((int) Math.ceil((System.currentTimeMillis() - waktuMulaiMs) / 1000.0));
        pesanan.setEstimasiDetik(0);
    }
}
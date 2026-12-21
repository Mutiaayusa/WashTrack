package washtrack.service;

/**
 * Interface metode pembayaran. Tiap metode punya cara bayar sendiri
 * (INTERFACE + POLYMORPHISM).
 */
public interface Pembayaran {
    /** Nama metode, disimpan ke database (QRIS / Transfer Bank / Tunai). */
    String getNamaMetode();

    /** Petunjuk singkat cara membayar untuk nominal tertentu. */
    String getInstruksiBayar(double total);

    /** Biaya admin tambahan metode ini (0 jika tidak ada). */
    default double getBiayaAdmin() {
        return 0;
    }

    static Pembayaran[] semua() {
        return new Pembayaran[] { new BayarQRIS(), new BayarTransfer(), new BayarTunai() };
    }

    static Pembayaran dariNama(String nama) {
        for (Pembayaran p : semua()) {
            if (p.getNamaMetode().equalsIgnoreCase(nama)) {
                return p;
            }
        }
        return null;
    }
}
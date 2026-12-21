package washtrack.service;

public class BayarTunai implements Pembayaran {
    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    @Override
    public String getInstruksiBayar(double total) {
        return "Serahkan uang tunai " + LayananLaundry.formatRupiah(total) + " ke kasir.";
    }
}
package washtrack.service;

public class BayarTransfer implements Pembayaran {
    @Override
    public String getNamaMetode() {
        return "Transfer Bank";
    }

    @Override
    public String getInstruksiBayar(double total) {
        return "Transfer " + LayananLaundry.formatRupiah(total)
            + " ke rekening WashTrack (contoh: 1234-567-890).";
    }
}
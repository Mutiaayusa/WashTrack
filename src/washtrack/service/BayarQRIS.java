package washtrack.service;

public class BayarQRIS implements Pembayaran {
    @Override
    public String getNamaMetode() {
        return "QRIS";
    }

    @Override
    public String getInstruksiBayar(double total) {
        return "Scan kode QRIS di kasir lalu bayar " + LayananLaundry.formatRupiah(total) + ".";
    }
}
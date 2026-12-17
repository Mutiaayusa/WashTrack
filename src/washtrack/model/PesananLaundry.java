package washtrack.model;

import washtrack.service.LayananLaundry;
import washtrack.service.Trackable;

public class PesananLaundry implements Trackable {
    private static int counterResi = 0;

    private final String kodeResi;
    private final Pelanggan pelanggan;
    private final LayananLaundry layanan;
    private final double beratKg;
    private final double totalBiaya;

    private StatusCucian status;
    private int progres;
    private int estimasiDetik;

    public PesananLaundry(Pelanggan pelanggan, LayananLaundry layanan, double beratKg) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Data pelanggan tidak boleh kosong.");
        }
        if (layanan == null) {
            throw new IllegalArgumentException("Paket layanan harus dipilih.");
        }
        if (beratKg <= 0) {
            throw new IllegalArgumentException("Berat cucian harus lebih dari 0 kg.");
        }

        this.kodeResi = generateKodeResi();
        this.pelanggan = pelanggan;
        this.layanan = layanan;
        this.beratKg = beratKg;
        this.totalBiaya = layanan.hitungBiaya(beratKg);
        this.status = StatusCucian.ANTRE_MESIN;
        this.progres = 0;
        this.estimasiDetik = layanan.getEstimasiTotalDetik();
    }

    private static synchronized String generateKodeResi() {
        counterResi++;
        return String.format("WT-%03d", counterResi);
    }

    public String getKodeResi() {
        return kodeResi;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public LayananLaundry getLayanan() {
        return layanan;
    }

    public double getBeratKg() {
        return beratKg;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    @Override
    public synchronized StatusCucian getStatusTerkini() {
        return status;
    }

    @Override
    public synchronized int getProgres() {
        return progres;
    }

    @Override
    public synchronized int getEstimasiDetik() {
        return estimasiDetik;
    }

    public synchronized void setStatus(StatusCucian status) {
        this.status = status;
    }

    public synchronized void setProgres(int progres) {
        if (progres < 0) {
            this.progres = 0;
        } else if (progres > 100) {
            this.progres = 100;
        } else {
            this.progres = progres;
        }
    }

    public synchronized void setEstimasiDetik(int estimasiDetik) {
        this.estimasiDetik = Math.max(0, estimasiDetik);
    }

    @Override
    public String toString() {
        return kodeResi + " - " + pelanggan.getNama() + " (" + layanan.getNamaLayanan() + ")";
    }
}

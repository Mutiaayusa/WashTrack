package washtrack.model;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import washtrack.service.LayananLaundry;
import washtrack.service.Trackable;

public class PesananLaundry implements Trackable {
    public static final long DURASI_BATAS_BAYAR_MS = 15L * 60L * 1000L; // 15 menit

    public enum StatusPembayaran {
        MENUNGGU_PEMBAYARAN("Menunggu Pembayaran"),
        BERHASIL("Berhasil"),
        GAGAL("Gagal");

        private final String label;

        StatusPembayaran(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public static class CatatanStatus {
        private final StatusCucian status;
        private final String keterangan;
        private final String waktu;

        public CatatanStatus(StatusCucian status, String keterangan, String waktu) {
            this.status = status;
            this.keterangan = (keterangan != null) ? keterangan : "";
            this.waktu = (waktu != null) ? waktu : "-";
        }

        public StatusCucian getStatus() {
            return status;
        }

        public String getKeterangan() {
            return keterangan;
        }

        public String getWaktu() {
            return waktu;
        }
    }

    private static int counterResi = 0;

    private final String kodeResi;
    private final String kodeAkses;
    private final Pelanggan pelanggan;
    private final LayananLaundry layanan;
    private final double beratKg;
    private final double totalBiaya;
    private final String waktuMasuk;
    private final long batasWaktuBayarMillis;

    private StatusCucian status;
    private StatusPembayaran statusPembayaran;
    private int progres;
    private int estimasiDetik;
    private int durasiBerjalanDetik;

    private String metodePembayaran;
    private String waktuBayar;
    private String waktuSelesai;
    private String waktuDiambil;
    private final ArrayList<CatatanStatus> riwayatStatus;

    public PesananLaundry(Pelanggan pelanggan, LayananLaundry layanan, double beratKg) {
        this(pelanggan, layanan, beratKg, null);
    }

    public PesananLaundry(Pelanggan pelanggan, LayananLaundry layanan, double beratKg, String kodeAksesPelanggan) {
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
        this.kodeAkses = (kodeAksesPelanggan != null && !kodeAksesPelanggan.trim().isEmpty())
            ? kodeAksesPelanggan.trim().toUpperCase()
            : buatKodeAksesAcak();
        this.pelanggan = pelanggan;
        this.layanan = layanan;
        this.beratKg = beratKg;
        this.totalBiaya = layanan.hitungBiaya(beratKg);
        this.waktuMasuk = formatWaktuSekarang();
        this.batasWaktuBayarMillis = System.currentTimeMillis() + DURASI_BATAS_BAYAR_MS;
        this.status = StatusCucian.MENUNGGU_PEMBAYARAN;
        this.statusPembayaran = StatusPembayaran.MENUNGGU_PEMBAYARAN;
        this.progres = 0;
        this.estimasiDetik = layanan.getEstimasiTotalDetik();
        this.metodePembayaran = "-";
        this.waktuBayar = "-";
        this.waktuSelesai = "-";
        this.waktuDiambil = "-";
        this.riwayatStatus = new ArrayList<CatatanStatus>();
        this.riwayatStatus.add(
            new CatatanStatus(StatusCucian.MENUNGGU_PEMBAYARAN, "Transaksi dibuat oleh Admin", this.waktuMasuk)
        );
    }

    public PesananLaundry(String kodeResi, String kodeAkses, Pelanggan pelanggan, LayananLaundry layanan,
            double beratKg, double totalBiaya, StatusCucian status, StatusPembayaran statusPembayaran,
            int progres, int estimasiDetik, String metodePembayaran, String waktuMasuk, String waktuBayar,
            String waktuSelesai, String waktuDiambil, long batasWaktuBayarMillis) {
        this.kodeResi = kodeResi;
        this.kodeAkses = (kodeAkses != null && !kodeAkses.trim().isEmpty())
            ? kodeAkses.trim().toUpperCase()
            : buatKodeAksesDariNoHp(pelanggan.getNoHp());
        this.pelanggan = pelanggan;
        this.layanan = layanan;
        this.beratKg = beratKg;
        this.totalBiaya = totalBiaya;
        this.status = (status != null) ? status : StatusCucian.MENUNGGU_PEMBAYARAN;
        this.statusPembayaran = (statusPembayaran != null)
            ? statusPembayaran
            : tentukanStatusBayarDefault(this.status);
        this.progres = Math.max(0, Math.min(100, progres));
        this.estimasiDetik = Math.max(0, estimasiDetik);
        this.waktuMasuk = (waktuMasuk != null && !waktuMasuk.trim().isEmpty())
            ? waktuMasuk.trim()
            : formatWaktuSekarang();
        this.metodePembayaran = (metodePembayaran != null && !metodePembayaran.trim().isEmpty())
            ? metodePembayaran.trim()
            : (this.statusPembayaran == StatusPembayaran.BERHASIL ? "Tunai" : "-");
        this.waktuBayar = (waktuBayar != null && !waktuBayar.trim().isEmpty()) ? waktuBayar.trim() : "-";
        this.waktuSelesai = (waktuSelesai != null && !waktuSelesai.trim().isEmpty()) ? waktuSelesai.trim() : "-";
        this.waktuDiambil = (waktuDiambil != null && !waktuDiambil.trim().isEmpty()) ? waktuDiambil.trim() : "-";
        this.batasWaktuBayarMillis = (batasWaktuBayarMillis > 0)
            ? batasWaktuBayarMillis
            : (this.statusPembayaran == StatusPembayaran.MENUNGGU_PEMBAYARAN
                ? System.currentTimeMillis() + DURASI_BATAS_BAYAR_MS
                : 0L);
        this.riwayatStatus = new ArrayList<CatatanStatus>();
    }

    private static StatusPembayaran tentukanStatusBayarDefault(StatusCucian status) {
        if (status == StatusCucian.DIBATALKAN) {
            return StatusPembayaran.GAGAL;
        }
        if (status == StatusCucian.MENUNGGU_PEMBAYARAN) {
            return StatusPembayaran.MENUNGGU_PEMBAYARAN;
        }
        return StatusPembayaran.BERHASIL;
    }

    private static synchronized String generateKodeResi() {
        counterResi++;
        return String.format("WT-%03d", counterResi);
    }

    public static synchronized void sinkronkanCounter(String kodeResi) {
        if (kodeResi != null && kodeResi.startsWith("WT-")) {
            try {
                int angka = Integer.parseInt(kodeResi.substring(3));
                if (angka > counterResi) {
                    counterResi = angka;
                }
            } catch (NumberFormatException ignored) {
            }
        }
    }

    /** Kode akses acak (WT + 4 angka) supaya tidak bisa ditebak dari nomor HP. */
    public static String buatKodeAksesAcak() {
        int angka = new java.security.SecureRandom().nextInt(10000);
        return String.format("WT%04d", angka);
    }

    public static String buatKodeAksesDariNoHp(String noHp) {
        String digits = (noHp != null) ? noHp.replaceAll("[^0-9]", "") : "0000";
        if (digits.length() < 4) {
            digits = ("0000" + digits);
        }
        String empatAkhir = digits.substring(digits.length() - 4);
        return "WT" + empatAkhir;
    }

    public static String formatTimer(int totalDetik) {
        int d = Math.max(0, totalDetik);
        int menit = d / 60;
        int detik = d % 60;
        return String.format("%02d:%02d", menit, detik);
    }

    public static String formatWaktuSekarang() {
        return new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date());
    }

    public String getKodeResi() {
        return kodeResi;
    }

    public String getKodeAkses() {
        return kodeAkses;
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

    public String getWaktuMasuk() {
        return waktuMasuk;
    }

    public long getBatasWaktuBayarMillis() {
        return batasWaktuBayarMillis;
    }

    public synchronized StatusPembayaran getStatusPembayaran() {
        return statusPembayaran;
    }

    public synchronized boolean isSudahDibayar() {
        return statusPembayaran == StatusPembayaran.BERHASIL;
    }

    public synchronized boolean isDibatalkan() {
        return status == StatusCucian.DIBATALKAN || statusPembayaran == StatusPembayaran.GAGAL;
    }

    public synchronized boolean isBatasWaktuTerlewat() {
        return statusPembayaran == StatusPembayaran.MENUNGGU_PEMBAYARAN
            && batasWaktuBayarMillis > 0
            && System.currentTimeMillis() > batasWaktuBayarMillis;
    }

    public synchronized String getSisaWaktuBayarFormatted() {
        if (statusPembayaran == StatusPembayaran.BERHASIL) {
            return "Lunas";
        }
        if (statusPembayaran == StatusPembayaran.GAGAL || status == StatusCucian.DIBATALKAN) {
            return "Dibatalkan";
        }
        if (batasWaktuBayarMillis <= 0) {
            return "-";
        }
        long sisaMs = batasWaktuBayarMillis - System.currentTimeMillis();
        if (sisaMs <= 0) {
            return "Kedaluwarsa";
        }
        long totalDetik = sisaMs / 1000L;
        long menit = totalDetik / 60L;
        long detik = totalDetik % 60L;
        return String.format("%d menit %02d detik", menit, detik);
    }

    public synchronized boolean bolehDiprosesMesin() {
        return statusPembayaran == StatusPembayaran.BERHASIL
            && status != StatusCucian.DIBATALKAN
            && status != StatusCucian.MENUNGGU_PEMBAYARAN
            && status != StatusCucian.SELESAI
            && status != StatusCucian.DIAMBIL;
    }

    public synchronized String getMetodePembayaran() {
        return metodePembayaran;
    }

    public synchronized String getWaktuBayar() {
        return waktuBayar;
    }

    public synchronized String getWaktuSelesai() {
        return waktuSelesai;
    }

    public synchronized String getWaktuDiambil() {
        return waktuDiambil;
    }

    // Pembayaran hanya dapat diproses satu kali untuk setiap transaksi
    public synchronized boolean konfirmasiPembayaran(String metode) {
        if (statusPembayaran != StatusPembayaran.MENUNGGU_PEMBAYARAN || status == StatusCucian.DIBATALKAN) {
            return false;
        }
        if (isBatasWaktuTerlewat()) {
            batalkanPembayaran("Batas waktu pembayaran telah habis");
            return false;
        }
        this.statusPembayaran = StatusPembayaran.BERHASIL;
        this.metodePembayaran = (metode != null && !metode.trim().isEmpty()) ? metode.trim() : "Tunai";
        this.waktuBayar = formatWaktuSekarang();
        this.status = StatusCucian.DITERIMA;
        tambahRiwayatStatusInternal(
            StatusCucian.DITERIMA,
            "Pembayaran berhasil via " + this.metodePembayaran + " — pesanan diterima"
        );
        return true;
    }

    public synchronized boolean batalkanPembayaran(String alasan) {
        if (statusPembayaran == StatusPembayaran.BERHASIL) {
            return false;
        }
        if (status == StatusCucian.DIBATALKAN && statusPembayaran == StatusPembayaran.GAGAL) {
            return false;
        }
        this.statusPembayaran = StatusPembayaran.GAGAL;
        this.status = StatusCucian.DIBATALKAN;
        this.progres = 0;
        this.estimasiDetik = 0;
        String ket = (alasan != null && !alasan.trim().isEmpty())
            ? alasan.trim()
            : "Pembayaran gagal atau dibatalkan";
        tambahRiwayatStatusInternal(StatusCucian.DIBATALKAN, ket);
        return true;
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
        setStatusDenganCatatan(status, null);
    }

    public synchronized void setStatusDenganCatatan(StatusCucian statusBaru, String keterangan) {
        if (statusBaru == null) {
            return;
        }
        boolean berubah = (this.status != statusBaru);
        this.status = statusBaru;
        if (statusBaru == StatusCucian.SELESAI && "-".equals(this.waktuSelesai)) {
            this.waktuSelesai = formatWaktuSekarang();
        } else if (statusBaru == StatusCucian.DIAMBIL && "-".equals(this.waktuDiambil)) {
            this.waktuDiambil = formatWaktuSekarang();
        }
        if (berubah) {
            String ket = (keterangan != null && !keterangan.trim().isEmpty())
                ? keterangan.trim()
                : deskripsiDefaultStatus(statusBaru);
            tambahRiwayatStatusInternal(statusBaru, ket);
        }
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

    public synchronized int getDurasiBerjalanDetik() {
        return durasiBerjalanDetik;
    }

    public synchronized void setDurasiBerjalanDetik(int durasiBerjalanDetik) {
        this.durasiBerjalanDetik = Math.max(0, durasiBerjalanDetik);
    }

    public synchronized void isiRiwayatStatusDariDb(ArrayList<CatatanStatus> daftar) {
        riwayatStatus.clear();
        if (daftar != null && !daftar.isEmpty()) {
            riwayatStatus.addAll(daftar);
        } else {
            riwayatStatus.add(new CatatanStatus(this.status, deskripsiDefaultStatus(this.status), this.waktuMasuk));
        }
    }

    public synchronized ArrayList<CatatanStatus> getRiwayatStatus() {
        return new ArrayList<CatatanStatus>(riwayatStatus);
    }

    private void tambahRiwayatStatusInternal(StatusCucian st, String keterangan) {
        if (!riwayatStatus.isEmpty()) {
            CatatanStatus terakhir = riwayatStatus.get(riwayatStatus.size() - 1);
            if (terakhir.getStatus() == st) {
                return;
            }
        }
        riwayatStatus.add(new CatatanStatus(st, keterangan, formatWaktuSekarang()));
    }

    public static String deskripsiDefaultStatus(StatusCucian st) {
        if (st == null) {
            return "-";
        }
        switch (st) {
            case MENUNGGU_PEMBAYARAN:
                return "Transaksi dibuat oleh Admin, menunggu pembayaran";
            case DITERIMA:
                return "Pembayaran berhasil, pesanan diterima";
            case DIBATALKAN:
                return "Pesanan dibatalkan karena pembayaran gagal/kedaluwarsa";
            case ANTRE_MESIN:
                return "Masuk antrean mesin laundry";
            case DICUCI:
                return "Cucian sedang dicuci di mesin cuci";
            case DIKERINGKAN:
                return "Cucian sedang dikeringkan";
            case DISETRIKA:
                return "Cucian sedang disetrika & dirapikan";
            case SELESAI:
                return "Cucian selesai dan siap diambil";
            case DIAMBIL:
                return "Cucian telah diambil oleh pelanggan";
            default:
                return st.getLabelStatus();
        }
    }

    public synchronized String buatTeksStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("            WASHTRACK LAUNDRY           \n");
        sb.append("     Struk Pembayaran & Bukti Nota      \n");
        sb.append("========================================\n");
        sb.append(String.format("No. Nota     : %s\n", kodeResi));
        sb.append(String.format("Tgl Transaksi: %s\n", waktuMasuk));
        sb.append(String.format("Waktu Bayar  : %s\n", waktuBayar));
        sb.append("----------------------------------------\n");
        sb.append(String.format("Pelanggan    : %s\n", pelanggan.getNama()));
        sb.append(String.format("No. HP       : %s\n", pelanggan.getNoHp()));
        sb.append("----------------------------------------\n");
        sb.append(String.format("Layanan      : %s\n", layanan.getNamaLayanan()));
        sb.append(String.format("Prioritas    : %s\n",
            layanan.isPrioritasExpress() ? "EXPRESS (Prioritas Antrean)" : "Standar"));
        sb.append(String.format("Tahapan      : %s\n", layanan.getRingkasanTahapan()));
        sb.append(String.format("Harga / kg   : %s\n", LayananLaundry.formatRupiah(layanan.getTarifPerKg())));
        sb.append(String.format("Berat Cucian : %.1f kg\n", beratKg));
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL BIAYA  : %s\n", LayananLaundry.formatRupiah(totalBiaya)));
        sb.append(String.format("Metode Bayar : %s\n", metodePembayaran));
        sb.append(String.format("Status Bayar : %s\n", statusPembayaran.getLabel()));
        sb.append(String.format("Status Cucian: %s (%d%%)\n", status.getLabelStatus(), progres));
        sb.append("========================================\n");
        sb.append("  Terima kasih telah menggunakan        \n");
        sb.append("  layanan WashTrack Laundry!            \n");
        sb.append("  Simpan nota ini saat pengambilan.     \n");
        sb.append("========================================\n");
        return sb.toString();
    }

    @Override
    public String toString() {
        return kodeResi + " - " + pelanggan.getNama() + " (" + layanan.getNamaLayanan() + ")";
    }
}

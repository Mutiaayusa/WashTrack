package washtrack.model;

import java.util.ArrayList;
import washtrack.db.DatabaseConnection;
import washtrack.db.PesananDAO;

public class ManajerPesanan {
    private final ArrayList<PesananLaundry> daftarPesanan;
    private final PesananDAO pesananDAO;
    private final boolean terhubungDatabase;

    public ManajerPesanan() {
        this.daftarPesanan = new ArrayList<PesananLaundry>();
        this.pesananDAO = new PesananDAO();
        this.terhubungDatabase = DatabaseConnection.tesKoneksi();
        if (this.terhubungDatabase) {
            this.daftarPesanan.addAll(this.pesananDAO.ambilSemuaPesanan());
        }
    }

    public boolean isTerhubungDatabase() {
        return terhubungDatabase;
    }

    public synchronized void periksaSemuaKedaluwarsa() {
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            if (p.isBatasWaktuTerlewat()) {
                if (p.batalkanPembayaran("Batas waktu pembayaran habis (kedaluwarsa)")) {
                    if (terhubungDatabase) {
                        pesananDAO.updatePembayaranGagal(p, "Batas waktu pembayaran habis (kedaluwarsa)");
                    }
                }
            }
        }
    }

    public synchronized PesananLaundry cariByResi(String kodeResi) {
        periksaSemuaKedaluwarsa();
        if (kodeResi == null || kodeResi.trim().isEmpty()) {
            return null;
        }
        String target = kodeResi.trim();
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            if (p.getKodeResi().equalsIgnoreCase(target)) {
                return p;
            }
        }
        return null;
    }

    // Muat ulang status & riwayat terbaru dari DB jika tersedia (sumber data sama dengan Admin)
    public synchronized PesananLaundry cariByResiTerbaru(String kodeResi) {
        PesananLaundry lokal = cariByResi(kodeResi);
        if (lokal != null && terhubungDatabase) {
            ArrayList<PesananLaundry.CatatanStatus> riwayatDb = pesananDAO.ambilRiwayatStatus(lokal.getKodeResi());
            if (!riwayatDb.isEmpty() && riwayatDb.size() > lokal.getRiwayatStatus().size()) {
                lokal.isiRiwayatStatusDariDb(riwayatDb);
            }
        }
        return lokal;
    }

    public synchronized String cariKodeAksesByNoHp(String noHp) {
        String target = normalisasiNoHp(noHp);
        if (target.isEmpty()) {
            return null;
        }
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            if (normalisasiNoHp(p.getPelanggan().getNoHp()).equals(target)) {
                return p.getKodeAkses();
            }
        }
        return null;
    }

    public synchronized ArrayList<PesananLaundry> getPesananByNoHp(String noHp) {
        ArrayList<PesananLaundry> hasil = new ArrayList<PesananLaundry>();
        String targetHp = normalisasiNoHp(noHp);
        if (targetHp.isEmpty()) {
            return hasil;
        }
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            if (normalisasiNoHp(p.getPelanggan().getNoHp()).equals(targetHp)) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    // Akses riwayat pelanggan TANPA login: menggunakan Nomor HP + Kode Akses Khusus
    public synchronized ArrayList<PesananLaundry> getRiwayatByNoHpDanKodeAkses(String noHp, String kodeAkses) {
        periksaSemuaKedaluwarsa();
        ArrayList<PesananLaundry> hasil = new ArrayList<PesananLaundry>();
        String targetHp = normalisasiNoHp(noHp);
        String targetKode = (kodeAkses != null) ? kodeAkses.trim().toUpperCase() : "";
        if (targetHp.isEmpty() || targetKode.isEmpty()) {
            return hasil;
        }
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            if (normalisasiNoHp(p.getPelanggan().getNoHp()).equals(targetHp)
                    && p.getKodeAkses().equalsIgnoreCase(targetKode)) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public synchronized ArrayList<PesananLaundry> getSemuaAktif() {
        periksaSemuaKedaluwarsa();
        ArrayList<PesananLaundry> hasil = new ArrayList<PesananLaundry>();
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            StatusCucian status = p.getStatusTerkini();
            if (status != StatusCucian.SELESAI && status != StatusCucian.DIAMBIL
                    && status != StatusCucian.DIBATALKAN) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public synchronized ArrayList<PesananLaundry> getSemuaDiprosesDanWaitingList() {
        periksaSemuaKedaluwarsa();
        ArrayList<PesananLaundry> sedangJalan = new ArrayList<PesananLaundry>();
        ArrayList<PesananLaundry> waitingExpress = new ArrayList<PesananLaundry>();
        ArrayList<PesananLaundry> waitingStandar = new ArrayList<PesananLaundry>();

        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            if (!p.bolehDiprosesMesin()) {
                continue;
            }
            StatusCucian status = p.getStatusTerkini();
            if (status == StatusCucian.DICUCI || status == StatusCucian.DIKERINGKAN
                    || status == StatusCucian.DISETRIKA) {
                sedangJalan.add(p);
            } else if (status == StatusCucian.ANTRE_MESIN || status == StatusCucian.DITERIMA) {
                if (p.getLayanan().isPrioritasExpress()) {
                    waitingExpress.add(p);
                } else {
                    waitingStandar.add(p);
                }
            }
        }

        ArrayList<PesananLaundry> hasil = new ArrayList<PesananLaundry>();
        hasil.addAll(sedangJalan);
        hasil.addAll(waitingExpress);
        hasil.addAll(waitingStandar);
        return hasil;
    }

    /** Mengembalikan pelanggan yang sudah terdaftar dengan No. HP ini (null jika belum ada). */
    public synchronized Pelanggan cariPelangganByNoHp(String noHp) {
        String target = normalisasiNoHp(noHp);
        if (target.isEmpty()) {
            return null;
        }
        for (int i = 0; i < daftarPesanan.size(); i++) {
            Pelanggan p = daftarPesanan.get(i).getPelanggan();
            if (normalisasiNoHp(p.getNoHp()).equals(target)) {
                return p;
            }
        }
        return null;
    }

    /** Daftar pelanggan unik (satu per No. HP), diurutkan berdasarkan nama. */
    public synchronized ArrayList<Pelanggan> getDaftarPelanggan() {
        java.util.LinkedHashMap<String, Pelanggan> unik = new java.util.LinkedHashMap<String, Pelanggan>();
        for (int i = 0; i < daftarPesanan.size(); i++) {
            Pelanggan p = daftarPesanan.get(i).getPelanggan();
            String kunci = normalisasiNoHp(p.getNoHp());
            if (!unik.containsKey(kunci)) {
                unik.put(kunci, p);
            }
        }
        ArrayList<Pelanggan> hasil = new ArrayList<Pelanggan>(unik.values());
        java.util.Collections.sort(hasil, new java.util.Comparator<Pelanggan>() {
            @Override
            public int compare(Pelanggan a, Pelanggan b) {
                return a.getNama().compareToIgnoreCase(b.getNama());
            }
        });
        return hasil;
    }

    public synchronized ArrayList<PesananLaundry> getPesananPelanggan(Pelanggan pelanggan) {
        return getPesananByNoHp(pelanggan.getNoHp());
    }

    /**
     * Membuat pesanan baru. Jika No. HP sudah terdaftar, pelanggan lama dipakai ulang
     * (tidak membuat pelanggan ganda). Melempar IllegalStateException jika gagal menyimpan ke database.
     */
    public synchronized PesananLaundry buatPesananBaru(String nama, String noHp,
            washtrack.service.LayananLaundry layanan, double beratKg) {
        String hpBersih = normalisasiNoHp(noHp);
        Pelanggan pelanggan = cariPelangganByNoHp(hpBersih);
        if (pelanggan == null) {
            pelanggan = new Pelanggan(nama, hpBersih);
        }
        PesananLaundry pesanan = new PesananLaundry(pelanggan, layanan, beratKg, cariKodeAksesByNoHp(hpBersih));
        if (!tambahPesanan(pesanan)) {
            throw new IllegalStateException("Pesanan gagal disimpan ke database MySQL. Coba lagi.");
        }
        return pesanan;
    }

    public synchronized boolean tambahPesanan(PesananLaundry pesanan) {
        if (pesanan == null) {
            return false;
        }
        // Hindari duplikasi nomor nota
        if (cariByResi(pesanan.getKodeResi()) != null) {
            return false;
        }
        if (terhubungDatabase && !pesananDAO.simpanPesanan(pesanan)) {
            return false;
        }
        daftarPesanan.add(pesanan);
        return true;
    }

    public synchronized boolean konfirmasiPembayaran(String kodeResi, String metodePembayaran) {
        PesananLaundry pesanan = cariByResi(kodeResi);
        if (pesanan == null) {
            return false;
        }
        if (pesanan.isBatasWaktuTerlewat()) {
            batalkanPesananKarenaGagalBayar(kodeResi, "Batas waktu pembayaran habis (kedaluwarsa)");
            return false;
        }
        boolean berhasil = pesanan.konfirmasiPembayaran(metodePembayaran);
        if (berhasil && terhubungDatabase && !pesananDAO.updatePembayaranBerhasil(pesanan)) {
            System.err.println("[WashTrack] Pembayaran " + kodeResi + " belum tersimpan di database.");
        }
        return berhasil;
    }

    public synchronized boolean batalkanPesananKarenaGagalBayar(String kodeResi, String alasan) {
        PesananLaundry pesanan = cariByResi(kodeResi);
        if (pesanan == null) {
            return false;
        }
        boolean dibatalkan = pesanan.batalkanPembayaran(alasan);
        if (dibatalkan && terhubungDatabase) {
            pesananDAO.updatePembayaranGagal(pesanan, alasan);
        }
        return dibatalkan;
    }

    public synchronized ArrayList<PesananLaundry> getSemuaPesanan() {
        periksaSemuaKedaluwarsa();
        return new ArrayList<PesananLaundry>(daftarPesanan);
    }

    public synchronized ArrayList<PesananLaundry> getSemuaSelesai() {
        ArrayList<PesananLaundry> hasil = new ArrayList<PesananLaundry>();
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            StatusCucian status = p.getStatusTerkini();
            if (status == StatusCucian.SELESAI || status == StatusCucian.DIAMBIL) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public synchronized boolean ubahStatusDiambil(String kodeResi) {
        PesananLaundry pesanan = cariByResi(kodeResi);
        if (pesanan != null && pesanan.getStatusTerkini() == StatusCucian.SELESAI) {
            pesanan.setStatusDenganCatatan(
                StatusCucian.DIAMBIL,
                "Admin mengonfirmasi cucian telah diambil pelanggan"
            );
            if (terhubungDatabase) {
                pesananDAO.updateStatusDiambil(kodeResi);
            }
            return true;
        }
        return false;
    }

    public synchronized int hitungTotalPesanan() {
        return daftarPesanan.size();
    }

    public synchronized int hitungMenungguPembayaran() {
        periksaSemuaKedaluwarsa();
        int jumlah = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            if (daftarPesanan.get(i).getStatusTerkini() == StatusCucian.MENUNGGU_PEMBAYARAN) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public synchronized int hitungSedangDiproses() {
        int jumlah = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            StatusCucian s = daftarPesanan.get(i).getStatusTerkini();
            if (s == StatusCucian.DICUCI || s == StatusCucian.DIKERINGKAN || s == StatusCucian.DISETRIKA) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public synchronized int hitungAntre() {
        int jumlah = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            StatusCucian s = daftarPesanan.get(i).getStatusTerkini();
            if (s == StatusCucian.ANTRE_MESIN || s == StatusCucian.DITERIMA) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public synchronized int hitungSelesai() {
        int jumlah = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            StatusCucian s = daftarPesanan.get(i).getStatusTerkini();
            if (s == StatusCucian.SELESAI || s == StatusCucian.DIAMBIL) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public synchronized int hitungMenungguDiambil() {
        int jumlah = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            if (daftarPesanan.get(i).getStatusTerkini() == StatusCucian.SELESAI) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public synchronized int hitungSudahDiambil() {
        int jumlah = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            if (daftarPesanan.get(i).getStatusTerkini() == StatusCucian.DIAMBIL) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public synchronized double hitungTotalPendapatanSelesai() {
        double total = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            if (p.isSudahDibayar()) {
                total += p.getTotalBiaya();
            }
        }
        return total;
    }

    private String normalisasiNoHp(String noHp) {
        if (noHp == null) {
            return "";
        }
        return noHp.replaceAll("[^0-9]", "");
    }
}
package washtrack.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import washtrack.model.Pelanggan;
import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;
import washtrack.service.LayananCuciKering;
import washtrack.service.LayananExpress;
import washtrack.service.LayananLaundry;
import washtrack.service.LayananReguler;
import washtrack.service.LayananSetrikaSaja;

public class PesananDAO {

    public ArrayList<PesananLaundry> ambilSemuaPesanan() {
        ArrayList<PesananLaundry> hasil = new ArrayList<PesananLaundry>();
        String sql =
            "SELECT p.kode_resi, p.kode_akses, p.berat_kg, p.total_biaya, p.status, p.status_bayar, "
                + "p.metode_pembayaran, p.progres, p.estimasi_detik, p.waktu_masuk, "
                + "p.batas_waktu_bayar, p.waktu_bayar, p.waktu_selesai, p.waktu_diambil, "
                + "pl.id_pelanggan, pl.nama, pl.no_hp, l.nama_layanan "
                + "FROM pesanan_laundry p "
                + "JOIN pelanggan pl ON p.id_pelanggan = pl.id_pelanggan "
                + "JOIN layanan l ON p.id_layanan = l.id_layanan "
                + "ORDER BY p.waktu_masuk ASC, p.kode_resi ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                PesananLaundry p = bacaBarisPesanan(rs, true);
                p.isiRiwayatStatusDariDb(ambilRiwayatStatusInternal(conn, p.getKodeResi()));
                hasil.add(p);
            }
        } catch (SQLException e) {
            return ambilSemuaPesananSkemaLama();
        }
        return hasil;
    }

    private ArrayList<PesananLaundry> ambilSemuaPesananSkemaLama() {
        ArrayList<PesananLaundry> hasil = new ArrayList<PesananLaundry>();
        String sql =
            "SELECT p.kode_resi, p.berat_kg, p.total_biaya, p.status, p.progres, p.estimasi_detik, "
                + "p.waktu_masuk, p.waktu_selesai, p.waktu_diambil, "
                + "pl.id_pelanggan, pl.nama, pl.no_hp, l.nama_layanan "
                + "FROM pesanan_laundry p "
                + "JOIN pelanggan pl ON p.id_pelanggan = pl.id_pelanggan "
                + "JOIN layanan l ON p.id_layanan = l.id_layanan "
                + "ORDER BY p.waktu_masuk ASC, p.kode_resi ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PesananLaundry p = bacaBarisPesanan(rs, false);
                p.isiRiwayatStatusDariDb(null);
                hasil.add(p);
            }
        } catch (SQLException ex) {
            System.err.println("[WashTrack DB] Gagal memuat data pesanan: " + ex.getMessage());
        }
        return hasil;
    }

    private PesananLaundry bacaBarisPesanan(ResultSet rs, boolean skemaBaru) throws SQLException {
        String idPelanggan = rs.getString("id_pelanggan");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        Pelanggan pelanggan = new Pelanggan(idPelanggan, nama, noHp);
        Pelanggan.sinkronkanCounter(idPelanggan);

        String namaLayanan = rs.getString("nama_layanan");
        LayananLaundry layanan = buatLayananDariNama(namaLayanan);

        String kodeResi = rs.getString("kode_resi");
        String kodeAkses = skemaBaru ? rs.getString("kode_akses") : PesananLaundry.buatKodeAksesDariNoHp(noHp);
        double beratKg = rs.getDouble("berat_kg");
        double totalBiaya = rs.getDouble("total_biaya");
        StatusCucian status = parseStatusAman(rs.getString("status"));
        int progres = rs.getInt("progres");
        int estimasiDetik = rs.getInt("estimasi_detik");
        String waktuMasuk = formatTimestamp(rs.getTimestamp("waktu_masuk"));
        String waktuSelesai = formatTimestamp(rs.getTimestamp("waktu_selesai"));
        String waktuDiambil = formatTimestamp(rs.getTimestamp("waktu_diambil"));

        PesananLaundry.StatusPembayaran statusBayar = null;
        String metode = "-";
        String waktuBayar = "-";
        long batasWaktuMillis = 0L;

        if (skemaBaru) {
            statusBayar = parseStatusBayarAman(rs.getString("status_bayar"), status);
            metode = rs.getString("metode_pembayaran");
            waktuBayar = formatTimestamp(rs.getTimestamp("waktu_bayar"));
            Timestamp tsBatas = rs.getTimestamp("batas_waktu_bayar");
            if (tsBatas != null) {
                batasWaktuMillis = tsBatas.getTime();
            }
        }

        PesananLaundry pesanan = new PesananLaundry(
            kodeResi, kodeAkses, pelanggan, layanan, beratKg, totalBiaya, status, statusBayar,
            progres, estimasiDetik, metode, waktuMasuk, waktuBayar, waktuSelesai, waktuDiambil,
            batasWaktuMillis
        );
        PesananLaundry.sinkronkanCounter(kodeResi);
        return pesanan;
    }

    public ArrayList<PesananLaundry.CatatanStatus> ambilRiwayatStatus(String kodeResi) {
        if (kodeResi == null || kodeResi.trim().isEmpty()) {
            return new ArrayList<PesananLaundry.CatatanStatus>();
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            return ambilRiwayatStatusInternal(conn, kodeResi.trim());
        } catch (SQLException e) {
            return new ArrayList<PesananLaundry.CatatanStatus>();
        }
    }

    private ArrayList<PesananLaundry.CatatanStatus> ambilRiwayatStatusInternal(Connection conn, String kodeResi) {
        ArrayList<PesananLaundry.CatatanStatus> daftar = new ArrayList<PesananLaundry.CatatanStatus>();
        String sql =
            "SELECT status, keterangan, waktu_perubahan FROM riwayat_status "
                + "WHERE kode_resi = ? ORDER BY id_riwayat ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeResi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StatusCucian st = parseStatusAman(rs.getString("status"));
                    String ket = rs.getString("keterangan");
                    String waktu = formatTimestamp(rs.getTimestamp("waktu_perubahan"));
                    daftar.add(new PesananLaundry.CatatanStatus(st, ket, waktu));
                }
            }
        } catch (SQLException e) {
            System.err.println("[WashTrack DB] Gagal membaca riwayat " + kodeResi + ": " + e.getMessage());
        }
        return daftar;
    }

    public boolean simpanPesanan(PesananLaundry pesanan) {
        if (pesanan == null) {
            return false;
        }

        String sqlPelanggan =
            "INSERT INTO pelanggan (id_pelanggan, nama, no_hp) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE nama = VALUES(nama), no_hp = VALUES(no_hp)";

        String sqlCariLayanan = "SELECT id_layanan FROM layanan WHERE nama_layanan = ?";

        String sqlPesanan =
            "INSERT INTO pesanan_laundry "
                + "(kode_resi, kode_akses, id_pelanggan, id_layanan, berat_kg, total_biaya, status, "
                + "status_bayar, metode_pembayaran, progres, estimasi_detik, batas_waktu_bayar) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE status = VALUES(status), status_bayar = VALUES(status_bayar)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psPelanggan = conn.prepareStatement(sqlPelanggan)) {
                    psPelanggan.setString(1, pesanan.getPelanggan().getIdPelanggan());
                    psPelanggan.setString(2, pesanan.getPelanggan().getNama());
                    psPelanggan.setString(3, pesanan.getPelanggan().getNoHp());
                    psPelanggan.executeUpdate();
                }

                int idLayanan = cariIdLayanan(conn, sqlCariLayanan, pesanan.getLayanan());

                try (PreparedStatement psPesanan = conn.prepareStatement(sqlPesanan)) {
                    psPesanan.setString(1, pesanan.getKodeResi());
                    psPesanan.setString(2, pesanan.getKodeAkses());
                    psPesanan.setString(3, pesanan.getPelanggan().getIdPelanggan());
                    psPesanan.setInt(4, idLayanan);
                    psPesanan.setDouble(5, pesanan.getBeratKg());
                    psPesanan.setDouble(6, pesanan.getTotalBiaya());
                    psPesanan.setString(7, pesanan.getStatusTerkini().name());
                    psPesanan.setString(8, pesanan.getStatusPembayaran().name());
                    psPesanan.setString(9, pesanan.isSudahDibayar() ? pesanan.getMetodePembayaran() : null);
                    psPesanan.setInt(10, pesanan.getProgres());
                    psPesanan.setInt(11, pesanan.getEstimasiDetik());
                    psPesanan.setTimestamp(12,
                        pesanan.getBatasWaktuBayarMillis() > 0
                            ? new Timestamp(pesanan.getBatasWaktuBayarMillis())
                            : null);
                    psPesanan.executeUpdate();
                }

                catatRiwayatInternal(conn, pesanan.getKodeResi(), StatusCucian.MENUNGGU_PEMBAYARAN,
                    "Transaksi dibuat oleh Admin");

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            System.err.println("[WashTrack DB] Gagal menyimpan pesanan " + pesanan.getKodeResi() + ": " + e.getMessage());
            return false;
        }
    }

    public boolean updatePembayaranBerhasil(PesananLaundry pesanan) {
        if (pesanan == null) {
            return false;
        }

        String sql =
            "UPDATE pesanan_laundry SET status = ?, status_bayar = 'BERHASIL', "
                + "metode_pembayaran = ?, waktu_bayar = NOW() WHERE kode_resi = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pesanan.getStatusTerkini().name());
            ps.setString(2, pesanan.getMetodePembayaran());
            ps.setString(3, pesanan.getKodeResi());
            ps.executeUpdate();
            catatRiwayatInternal(conn, pesanan.getKodeResi(), StatusCucian.DITERIMA,
                "Pembayaran berhasil via " + pesanan.getMetodePembayaran());
            return true;
        } catch (SQLException e) {
            System.err.println("[WashTrack DB] Gagal menyimpan pembayaran " + pesanan.getKodeResi() + ": " + e.getMessage());
        }
        return false;
    }

    public boolean updatePembayaranGagal(PesananLaundry pesanan, String alasan) {
        if (pesanan == null) {
            return false;
        }

        String sql =
            "UPDATE pesanan_laundry SET status = 'DIBATALKAN', status_bayar = 'GAGAL', "
                + "progres = 0, estimasi_detik = 0 WHERE kode_resi = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pesanan.getKodeResi());
            ps.executeUpdate();
            catatRiwayatInternal(conn, pesanan.getKodeResi(), StatusCucian.DIBATALKAN,
                (alasan != null && !alasan.trim().isEmpty()) ? alasan : "Pembayaran gagal");
            return true;
        } catch (SQLException e) {
            System.err.println("[WashTrack DB] Gagal memperbarui pembatalan " + pesanan.getKodeResi() + ": " + e.getMessage());
        }
        return false;
    }

    public void updateProgresDanStatus(PesananLaundry pesanan, boolean catatRiwayat) {
        if (pesanan == null) {
            return;
        }

        StatusCucian status = pesanan.getStatusTerkini();
        String sql;
        if (status == StatusCucian.SELESAI) {
            sql = "UPDATE pesanan_laundry SET status = ?, progres = ?, estimasi_detik = ?, waktu_selesai = NOW() "
                + "WHERE kode_resi = ?";
        } else {
            sql = "UPDATE pesanan_laundry SET status = ?, progres = ?, estimasi_detik = ? "
                + "WHERE kode_resi = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, pesanan.getProgres());
            ps.setInt(3, pesanan.getEstimasiDetik());
            ps.setString(4, pesanan.getKodeResi());
            ps.executeUpdate();
            if (catatRiwayat) {
                catatRiwayatInternal(conn, pesanan.getKodeResi(), status,
                    PesananLaundry.deskripsiDefaultStatus(status));
            }
        } catch (SQLException e) {
            System.err.println("[WashTrack DB] Gagal memperbarui progres " + pesanan.getKodeResi() + ": " + e.getMessage());
        }
    }

    public boolean updateStatusDiambil(String kodeResi) {
        if (kodeResi == null || kodeResi.trim().isEmpty()) {
            return false;
        }

        String sql = "UPDATE pesanan_laundry SET status = 'DIAMBIL', waktu_diambil = NOW() WHERE kode_resi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeResi.trim());
            ps.executeUpdate();
            catatRiwayatInternal(conn, kodeResi.trim(), StatusCucian.DIAMBIL,
                "Admin mengonfirmasi cucian telah diambil pelanggan");
            return true;
        } catch (SQLException e) {
            System.err.println("[WashTrack DB] Gagal memperbarui status diambil " + kodeResi + ": " + e.getMessage());
        }
        return false;
    }

    private void catatRiwayatInternal(Connection conn, String kodeResi, StatusCucian status, String keterangan) {
        String sql = "INSERT INTO riwayat_status (kode_resi, status, keterangan) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeResi);
            ps.setString(2, status.name());
            ps.setString(3, keterangan);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[WashTrack DB] Gagal mencatat riwayat " + kodeResi + ": " + e.getMessage());
        }
    }

    private int cariIdLayanan(Connection conn, String sqlCariLayanan, LayananLaundry layanan) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sqlCariLayanan)) {
            ps.setString(1, layanan.getNamaLayanan());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_layanan");
                }
            }
        }

        String sqlInsert =
            "INSERT INTO layanan (nama_layanan, tarif_per_kg, durasi_per_tahap_ms, tahapan) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsert, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, layanan.getNamaLayanan());
            ps.setDouble(2, layanan.getTarifPerKg());
            ps.setInt(3, layanan.getDurasiPerTahap());
            ps.setString(4, gabungTahapan(layanan.getTahapan()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 1;
    }

    private String gabungTahapan(StatusCucian[] tahapan) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tahapan.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(tahapan[i].name());
        }
        return sb.toString();
    }

    private String formatTimestamp(Timestamp ts) {
        if (ts == null) {
            return "-";
        }
        return new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(ts);
    }

    private StatusCucian parseStatusAman(String rawStatus) {
        if (rawStatus == null || rawStatus.trim().isEmpty()) {
            return StatusCucian.MENUNGGU_PEMBAYARAN;
        }
        try {
            return StatusCucian.valueOf(rawStatus.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return StatusCucian.MENUNGGU_PEMBAYARAN;
        }
    }

    private PesananLaundry.StatusPembayaran parseStatusBayarAman(String raw, StatusCucian status) {
        if (raw != null && !raw.trim().isEmpty()) {
            String clean = raw.trim().toUpperCase();
            if ("BERHASIL".equals(clean) || "LUNAS".equals(clean)) {
                return PesananLaundry.StatusPembayaran.BERHASIL;
            }
            if ("GAGAL".equals(clean)) {
                return PesananLaundry.StatusPembayaran.GAGAL;
            }
            if ("MENUNGGU_PEMBAYARAN".equals(clean) || "BELUM_BAYAR".equals(clean)) {
                return PesananLaundry.StatusPembayaran.MENUNGGU_PEMBAYARAN;
            }
        }
        if (status == StatusCucian.DIBATALKAN) {
            return PesananLaundry.StatusPembayaran.GAGAL;
        }
        if (status == StatusCucian.MENUNGGU_PEMBAYARAN) {
            return PesananLaundry.StatusPembayaran.MENUNGGU_PEMBAYARAN;
        }
        return PesananLaundry.StatusPembayaran.BERHASIL;
    }

    private LayananLaundry buatLayananDariNama(String namaLayanan) {
        if ("Express".equalsIgnoreCase(namaLayanan)) {
            return new LayananExpress();
        } else if (namaLayanan != null && namaLayanan.toLowerCase().contains("cuci kering")) {
            return new LayananCuciKering();
        } else if (namaLayanan != null && namaLayanan.toLowerCase().contains("setrika")) {
            return new LayananSetrikaSaja();
        }
        return new LayananReguler();
    }
}

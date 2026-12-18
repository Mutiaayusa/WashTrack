package washtrack.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import washtrack.model.ManajerPesanan;
import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;
import washtrack.service.ProgressListener;
import washtrack.worker.MesinLaundryPool;

public class PanelMonitoring extends JPanel implements ProgressListener {

    private final ManajerPesanan manajerPesanan;
    private final MesinLaundryPool mesinPool;

    private final IndikatorTitik titikMesin;
    private final JLabel lblStatusMesin;
    private final JLabel lblRingkasanAtas;

    private final JPanel panelDaftarKartu;
    private final HashMap<String, KartuPesananMonitoring> petaKartu;

    public PanelMonitoring(ManajerPesanan manajerPesanan, MesinLaundryPool mesinPool) {
        this.manajerPesanan = manajerPesanan;
        this.mesinPool = mesinPool;
        this.petaKartu = new HashMap<String, KartuPesananMonitoring>();

        setBackground(MainFrame.WARNA_BG_UTAMA);
        setBorder(new EmptyBorder(20, 24, 24, 24));
        setLayout(new BorderLayout(0, 16));

        JPanel kartuHeader = MainFrame.buatPanelKartu();
        kartuHeader.setLayout(new BorderLayout());
        kartuHeader.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel panelKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelKiri.setOpaque(false);

        titikMesin = new IndikatorTitik();
        lblStatusMesin = new JLabel("Mesin Aktif: 0/" + mesinPool.getKapasitasMesin() + " (Menunggu Pesanan)");
        lblStatusMesin.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblStatusMesin.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        panelKiri.add(titikMesin);
        panelKiri.add(lblStatusMesin);

        lblRingkasanAtas = new JLabel("Total Cucian: 0   |   Sedang Diproses: 0   |   Antre: 0");
        lblRingkasanAtas.setFont(MainFrame.FONT_REGULAR_14);
        lblRingkasanAtas.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        kartuHeader.add(panelKiri, BorderLayout.WEST);
        kartuHeader.add(lblRingkasanAtas, BorderLayout.EAST);

        panelDaftarKartu = new JPanel();
        panelDaftarKartu.setLayout(new BoxLayout(panelDaftarKartu, BoxLayout.Y_AXIS));
        panelDaftarKartu.setBackground(MainFrame.WARNA_BG_UTAMA);

        JScrollPane scrollPane = new JScrollPane(panelDaftarKartu);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(MainFrame.WARNA_BG_UTAMA);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(kartuHeader, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        muatUlangDaftar();
    }

    public void muatUlangDaftar() {
        perbaruiHeaderStatistik(mesinPool.getMesinAktif(), mesinPool.getKapasitasMesin());

        panelDaftarKartu.removeAll();
        petaKartu.clear();

        ArrayList<PesananLaundry> daftarAktif = manajerPesanan.getSemuaAktif();
        if (daftarAktif.isEmpty()) {
            JPanel kartuKosong = MainFrame.buatPanelKartu();
            kartuKosong.setLayout(new BorderLayout());
            kartuKosong.setBorder(new EmptyBorder(40, 24, 40, 24));
            kartuKosong.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

            JLabel lblKosong = new JLabel(
                "Belum ada cucian yang sedang diproses. Silakan input pesanan baru di menu Kasir.",
                SwingConstants.CENTER
            );
            lblKosong.setFont(MainFrame.FONT_REGULAR_14);
            lblKosong.setForeground(MainFrame.WARNA_TEKS_REDUP);
            kartuKosong.add(lblKosong, BorderLayout.CENTER);

            panelDaftarKartu.add(kartuKosong);
        } else {
            for (int i = 0; i < daftarAktif.size(); i++) {
                PesananLaundry p = daftarAktif.get(i);
                KartuPesananMonitoring kartu = new KartuPesananMonitoring(p);
                petaKartu.put(p.getKodeResi(), kartu);
                panelDaftarKartu.add(kartu);
                if (i < daftarAktif.size() - 1) {
                    panelDaftarKartu.add(Box.createVerticalStrut(12));
                }
            }
        }

        panelDaftarKartu.revalidate();
        panelDaftarKartu.repaint();
    }

    private void perbaruiHeaderStatistik(int mesinAktif, int kapasitas) {
        titikMesin.setAktif(mesinAktif > 0);
        String keterangan = (mesinAktif > 0) ? "Multithreading Berjalan" : "Menunggu Pesanan";
        lblStatusMesin.setText("Mesin Aktif: " + mesinAktif + "/" + kapasitas + " (" + keterangan + ")");

        int total = manajerPesanan.hitungTotalPesanan();
        int diproses = manajerPesanan.hitungSedangDiproses();
        int antre = manajerPesanan.hitungAntre();
        lblRingkasanAtas.setText(
            "Total Cucian: " + total + "   |   Sedang Diproses: " + diproses + "   |   Antre: " + antre
        );
    }

    @Override
    public void onProgressUpdate(PesananLaundry pesanan) {
        perbaruiHeaderStatistik(mesinPool.getMesinAktif(), mesinPool.getKapasitasMesin());
        KartuPesananMonitoring kartu = petaKartu.get(pesanan.getKodeResi());
        if (kartu != null) {
            kartu.perbaruiTampilan(pesanan);
        } else {
            muatUlangDaftar();
        }
    }

    @Override
    public void onPesananSelesai(PesananLaundry pesanan) {
        muatUlangDaftar();
    }

    @Override
    public void onStatusMesinBerubah(int mesinAktif, int kapasitasMesin) {
        perbaruiHeaderStatistik(mesinAktif, kapasitasMesin);
    }

    private static class KartuPesananMonitoring extends JPanel {
        private final JLabel badgeStatus;
        private final JLabel lblPersen;
        private final JProgressBar progressBar;
        private final JLabel lblKeteranganBawah;

        private StatusCucian statusTerakhir;

        public KartuPesananMonitoring(PesananLaundry pesanan) {
            setOpaque(false);
            setBackground(MainFrame.WARNA_PUTIH);
            setLayout(new BorderLayout(0, 10));
            setBorder(new EmptyBorder(16, 20, 16, 20));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel barisAtas = new JPanel(new BorderLayout());
            barisAtas.setOpaque(false);

            JPanel infoKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            infoKiri.setOpaque(false);

            JLabel badgeResi = MainFrame.buatBadge(
                pesanan.getKodeResi(),
                MainFrame.WARNA_ABU_MUDA,
                MainFrame.WARNA_TEKS_UTAMA,
                MainFrame.WARNA_BORDER
            );
            badgeResi.setFont(new Font("Segoe UI", Font.BOLD, 13));

            JLabel lblPelanggan = new JLabel(
                "<html>Pelanggan: <b>" + pesanan.getPelanggan().getNama() + "</b></html>"
            );
            lblPelanggan.setFont(MainFrame.FONT_REGULAR_14);
            lblPelanggan.setForeground(MainFrame.WARNA_TEKS_UTAMA);

            JLabel lblPaket = new JLabel(
                "<html>Paket: <b>" + pesanan.getLayanan().getNamaLayanan() + "</b></html>"
            );
            lblPaket.setFont(MainFrame.FONT_REGULAR_14);
            lblPaket.setForeground(MainFrame.WARNA_TEKS_UTAMA);

            badgeStatus = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                    g2.setColor(MainFrame.warnaBorderStatus(statusTerakhir));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            badgeStatus.setOpaque(false);
            badgeStatus.setFont(MainFrame.FONT_BOLD_12);
            badgeStatus.setBorder(new EmptyBorder(4, 10, 4, 10));

            infoKiri.add(badgeResi);
            infoKiri.add(lblPelanggan);
            infoKiri.add(lblPaket);
            infoKiri.add(badgeStatus);

            lblPersen = new JLabel("0%");
            lblPersen.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblPersen.setForeground(MainFrame.WARNA_TEKS_UTAMA);

            barisAtas.add(infoKiri, BorderLayout.WEST);
            barisAtas.add(lblPersen, BorderLayout.EAST);

            progressBar = MainFrame.buatProgressBarModern();

            lblKeteranganBawah = new JLabel();
            lblKeteranganBawah.setFont(MainFrame.FONT_REGULAR_12);
            lblKeteranganBawah.setForeground(MainFrame.WARNA_TEKS_REDUP);

            add(barisAtas, BorderLayout.NORTH);
            add(progressBar, BorderLayout.CENTER);
            add(lblKeteranganBawah, BorderLayout.SOUTH);

            perbaruiTampilan(pesanan);
        }

        public void perbaruiTampilan(PesananLaundry pesanan) {
            StatusCucian status = pesanan.getStatusTerkini();
            int progres = pesanan.getProgres();
            int estimasi = pesanan.getEstimasiDetik();

            this.statusTerakhir = status;
            badgeStatus.setText(status.getLabelStatus());
            badgeStatus.setBackground(MainFrame.warnaBgStatus(status));
            badgeStatus.setForeground(MainFrame.warnaTeksStatus(status));

            lblPersen.setText(progres + "%");
            progressBar.setValue(progres);

            if (status == StatusCucian.ANTRE_MESIN) {
                lblKeteranganBawah.setText("Tahap: Antre Mesin (0%)  •  Menunggu Mesin Tersedia");
            } else {
                lblKeteranganBawah.setText(
                    "Tahap: " + status.getNamaTahap() + " (" + progres + "%)  •  Estimasi Sisa Waktu: ~"
                        + estimasi + " detik"
                );
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(MainFrame.WARNA_BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
        }
    }

    private static class IndikatorTitik extends JPanel {
        private boolean aktif = false;

        public IndikatorTitik() {
            setOpaque(false);
            setPreferredSize(new Dimension(12, 12));
        }

        public void setAktif(boolean aktif) {
            this.aktif = aktif;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(aktif ? new Color(34, 197, 94) : new Color(148, 163, 184));
            g2.fillOval(1, 1, 10, 10);
            g2.dispose();
        }
    }
}

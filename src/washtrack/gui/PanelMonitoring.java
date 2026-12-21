package washtrack.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import washtrack.model.ManajerPesanan;
import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;
import washtrack.service.ProgressListener;
import washtrack.worker.MesinLaundryPool;

/**
 * Halaman Monitoring: 3 kartu mesin di atas (selalu terlihat, tanpa scroll)
 * dan tabel Waiting List di bawahnya.
 */
public final class PanelMonitoring extends JPanel implements ProgressListener {
    private static final long serialVersionUID = 1L;

    private final transient ManajerPesanan manajerPesanan;
    private final transient MesinLaundryPool mesinPool;

    private final KartuMesin[] kartuMesin;
    private final DefaultTableModel modelWaiting;
    private final JLabel lblJudulWaiting;
    private final JLabel lblKosongWaiting;
    private final JLabel badgeMesin;

    public PanelMonitoring(ManajerPesanan manajerPesanan, MesinLaundryPool mesinPool) {
        this.manajerPesanan = manajerPesanan;
        this.mesinPool = mesinPool;

        setBackground(MainFrame.WARNA_BG_UTAMA);
        setBorder(new EmptyBorder(18, 24, 20, 24));
        setLayout(new BorderLayout(0, 16));

        // ---- Baris judul ----
        JPanel barisJudul = new JPanel(new BorderLayout());
        barisJudul.setOpaque(false);
        JLabel lblJudul = new JLabel("Mesin Cuci");
        lblJudul.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudul.setForeground(MainFrame.WARNA_TEKS_UTAMA);
        badgeMesin = MainFrame.buatBadge("", new Color(239, 246, 255),
            MainFrame.WARNA_TAB_AKTIF, new Color(147, 197, 253));
        JPanel kananJudul = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kananJudul.setOpaque(false);
        kananJudul.add(badgeMesin);
        barisJudul.add(lblJudul, BorderLayout.WEST);
        barisJudul.add(kananJudul, BorderLayout.EAST);

        // ---- 3 kartu mesin ----
        int kapasitas = mesinPool.getKapasitasMesin();
        JPanel barisMesin = new JPanel(new GridLayout(1, kapasitas, 16, 0));
        barisMesin.setOpaque(false);
        kartuMesin = new KartuMesin[kapasitas];
        for (int i = 0; i < kapasitas; i++) {
            kartuMesin[i] = new KartuMesin(i + 1);
            barisMesin.add(kartuMesin[i]);
        }

        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.setOpaque(false);
        atas.add(barisJudul, BorderLayout.NORTH);
        atas.add(barisMesin, BorderLayout.CENTER);
        atas.setPreferredSize(new Dimension(100, 232));

        // ---- Waiting list ----
        JPanel kartuWaiting = MainFrame.buatPanelKartu();
        kartuWaiting.setLayout(new BorderLayout(0, 10));
        kartuWaiting.setBorder(new EmptyBorder(16, 20, 16, 20));

        lblJudulWaiting = new JLabel("Waiting List");
        lblJudulWaiting.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudulWaiting.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        JLabel lblCatatan = new JLabel("Express otomatis masuk lebih dulu saat ada mesin kosong");
        lblCatatan.setFont(MainFrame.FONT_REGULAR_12);
        lblCatatan.setForeground(MainFrame.WARNA_TEKS_REDUP);

        JPanel headerWaiting = new JPanel(new BorderLayout());
        headerWaiting.setOpaque(false);
        headerWaiting.add(lblJudulWaiting, BorderLayout.WEST);
        headerWaiting.add(lblCatatan, BorderLayout.EAST);

        String[] kolom = { "Urutan", "No. Nota", "Pelanggan", "Paket", "Berat", "Estimasi" };
        modelWaiting = new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(modelWaiting);
        MainFrame.rapikanTabelModern(tabel);
        tabel.setRowHeight(34);
        int[] lebar = { 70, 90, 220, 190, 80, 100 };
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        lblKosongWaiting = new JLabel("Tidak ada antrean. Semua cucian langsung dikerjakan mesin.",
            SwingConstants.CENTER);
        lblKosongWaiting.setFont(MainFrame.FONT_REGULAR_13);
        lblKosongWaiting.setForeground(MainFrame.WARNA_TEKS_REDUP);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(MainFrame.WARNA_BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel isiWaiting = new JPanel(new BorderLayout());
        isiWaiting.setOpaque(false);
        isiWaiting.add(scroll, BorderLayout.CENTER);
        isiWaiting.add(lblKosongWaiting, BorderLayout.SOUTH);

        kartuWaiting.add(headerWaiting, BorderLayout.NORTH);
        kartuWaiting.add(isiWaiting, BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(kartuWaiting, BorderLayout.CENTER);

        muatUlangDaftar();
    }

    /** Menyegarkan semua kartu mesin dan tabel waiting list. Dipanggil dari EDT. */
    public void muatUlangDaftar() {
        ArrayList<PesananLaundry> aktif = manajerPesanan.getSemuaDiprosesDanWaitingList();
        PesananLaundry[] diMesin = new PesananLaundry[kartuMesin.length];
        ArrayList<PesananLaundry> waiting = new ArrayList<PesananLaundry>();

        for (int i = 0; i < aktif.size(); i++) {
            PesananLaundry p = aktif.get(i);
            int nomor = mesinPool.getNomorMesin(p.getKodeResi());
            if (nomor >= 1 && nomor <= diMesin.length) {
                diMesin[nomor - 1] = p;
            } else {
                StatusCucian st = p.getStatusTerkini();
                if (st == StatusCucian.ANTRE_MESIN || st == StatusCucian.DITERIMA) {
                    waiting.add(p);
                }
            }
        }

        int terpakai = 0;
        for (int i = 0; i < kartuMesin.length; i++) {
            kartuMesin[i].tampilkan(diMesin[i]);
            if (diMesin[i] != null) {
                terpakai++;
            }
        }
        badgeMesin.setText("Mesin terpakai: " + terpakai + " dari " + kartuMesin.length);

        modelWaiting.setRowCount(0);
        for (int i = 0; i < waiting.size(); i++) {
            PesananLaundry p = waiting.get(i);
            modelWaiting.addRow(new Object[] {
                "#" + (i + 1),
                p.getKodeResi(),
                p.getPelanggan().getNama(),
                p.getLayanan().getNamaLayanan() + (p.getLayanan().isPrioritasExpress() ? "  (Prioritas)" : ""),
                String.format("%.1f kg", p.getBeratKg()),
                "~" + PesananLaundry.formatTimer(p.getLayanan().getEstimasiTotalDetik())
            });
        }
        lblJudulWaiting.setText("Waiting List (" + waiting.size() + ")");
        lblKosongWaiting.setVisible(waiting.isEmpty());
    }

    @Override
    public void onProgressUpdate(PesananLaundry pesanan) {
        if (pesanan == null) {
            return;
        }
        // Kartu mesin cukup diperbarui; daftar dibangun ulang hanya jika susunan berubah
        int nomor = mesinPool.getNomorMesin(pesanan.getKodeResi());
        if (nomor >= 1 && nomor <= kartuMesin.length && kartuMesin[nomor - 1].isMenampilkan(pesanan)) {
            kartuMesin[nomor - 1].tampilkan(pesanan);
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
        muatUlangDaftar();
    }

    /** Kartu satu mesin cuci: kosong atau sedang mengerjakan satu pesanan. */
    private static final class KartuMesin extends JPanel {
        private static final long serialVersionUID = 1L;

        private final JLabel lblNama;
        private final JLabel badgeStatus;
        private final JLabel lblPesanan;
        private final JLabel lblPaket;
        private final JLabel lblTahap;
        private final JProgressBar bar;
        private final JLabel lblInfo;
        private String resiTampil;

        KartuMesin(int nomor) {
            setOpaque(false);
            setBackground(Color.WHITE);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(14, 18, 14, 18));

            lblNama = new JLabel("Mesin " + nomor, MainFrame.ikon("mesin", 22), SwingConstants.LEFT);
            lblNama.setIconTextGap(8);
            lblNama.setFont(MainFrame.FONT_BOLD_14);
            lblNama.setForeground(MainFrame.WARNA_TEKS_UTAMA);

            badgeStatus = MainFrame.buatBadge("Kosong", MainFrame.WARNA_ABU_MUDA,
                MainFrame.WARNA_TEKS_REDUP, MainFrame.WARNA_BORDER);

            JPanel kananBadge = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            kananBadge.setOpaque(false);
            kananBadge.add(badgeStatus);
            JPanel baris1 = new JPanel(new BorderLayout());
            baris1.setOpaque(false);
            baris1.setAlignmentX(Component.LEFT_ALIGNMENT);
            baris1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
            baris1.add(lblNama, BorderLayout.WEST);
            baris1.add(kananBadge, BorderLayout.EAST);

            lblPesanan = new JLabel(" ");
            lblPesanan.setFont(new Font("Segoe UI", Font.BOLD, 16));
            lblPesanan.setForeground(MainFrame.WARNA_TEKS_UTAMA);
            lblPesanan.setAlignmentX(Component.LEFT_ALIGNMENT);

            lblPaket = new JLabel(" ");
            lblPaket.setFont(MainFrame.FONT_REGULAR_13);
            lblPaket.setForeground(MainFrame.WARNA_TEKS_REDUP);
            lblPaket.setAlignmentX(Component.LEFT_ALIGNMENT);

            lblTahap = new JLabel(" ");
            lblTahap.setFont(MainFrame.FONT_BOLD_12);
            lblTahap.setAlignmentX(Component.LEFT_ALIGNMENT);

            bar = MainFrame.buatProgressBarModern();
            bar.setAlignmentX(Component.LEFT_ALIGNMENT);
            bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));

            lblInfo = new JLabel(" ");
            lblInfo.setFont(MainFrame.FONT_REGULAR_12);
            lblInfo.setForeground(MainFrame.WARNA_TEKS_REDUP);
            lblInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

            add(baris1);
            add(Box.createVerticalStrut(14));
            add(lblPesanan);
            add(Box.createVerticalStrut(2));
            add(lblPaket);
            add(Box.createVerticalStrut(10));
            add(lblTahap);
            add(Box.createVerticalStrut(8));
            add(bar);
            add(Box.createVerticalStrut(6));
            add(lblInfo);
            add(Box.createVerticalGlue());

            tampilkan(null);
        }

        boolean isMenampilkan(PesananLaundry p) {
            return resiTampil != null && resiTampil.equals(p.getKodeResi());
        }

        void tampilkan(PesananLaundry p) {
            if (p == null) {
                resiTampil = null;
                badgeStatus.setText("Kosong");
                badgeStatus.setBackground(MainFrame.WARNA_ABU_MUDA);
                badgeStatus.setForeground(MainFrame.WARNA_TEKS_REDUP);
                lblPesanan.setText("Siap dipakai");
                lblPesanan.setForeground(MainFrame.WARNA_TEKS_REDUP);
                lblPaket.setText("Menunggu cucian berikutnya");
                lblTahap.setText(" ");
                bar.setValue(0);
                lblInfo.setText(" ");
                repaint();
                return;
            }

            resiTampil = p.getKodeResi();
            StatusCucian st = p.getStatusTerkini();
            badgeStatus.setText(st == StatusCucian.ANTRE_MESIN ? "Menyiapkan" : st.getLabelStatus());
            badgeStatus.setBackground(MainFrame.warnaBgStatus(st));
            badgeStatus.setForeground(MainFrame.warnaTeksStatus(st));

            lblPesanan.setText(p.getKodeResi() + "  \u2022  " + p.getPelanggan().getNama());
            lblPesanan.setForeground(MainFrame.WARNA_TEKS_UTAMA);
            lblPaket.setText(p.getLayanan().getNamaLayanan() + "  \u2022  "
                + String.format("%.1f kg", p.getBeratKg()));

            StatusCucian[] tahapan = p.getLayanan().getTahapan();
            StringBuilder sb = new StringBuilder("<html>");
            for (int i = 0; i < tahapan.length; i++) {
                if (i > 0) {
                    sb.append(" <font color='#94a3b8'>\u203A</font> ");
                }
                if (tahapan[i] == st) {
                    sb.append("<font color='#1d4ed8'><b>").append(tahapan[i].getLabelLangkah()).append("</b></font>");
                } else if (tahapIndeks(tahapan, st) > i) {
                    sb.append("<font color='#15803d'>").append(tahapan[i].getLabelLangkah()).append("</font>");
                } else {
                    sb.append("<font color='#94a3b8'>").append(tahapan[i].getLabelLangkah()).append("</font>");
                }
            }
            sb.append("</html>");
            lblTahap.setText(sb.toString());

            bar.setValue(p.getProgres());
            lblInfo.setText(p.getProgres() + "%   \u2022   sisa "
                + PesananLaundry.formatTimer(p.getEstimasiDetik()));
            repaint();
        }

        private static int tahapIndeks(StatusCucian[] tahapan, StatusCucian st) {
            for (int i = 0; i < tahapan.length; i++) {
                if (tahapan[i] == st) {
                    return i;
                }
            }
            return -1;
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            boolean aktif = resiTampil != null;
            g2.setColor(aktif ? Color.WHITE : new Color(248, 250, 252));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(aktif ? new Color(147, 197, 253) : MainFrame.WARNA_BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
        }
    }
}

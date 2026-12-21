package washtrack.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;
import washtrack.service.Pembayaran;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import washtrack.model.ManajerPesanan;
import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;
import washtrack.service.LayananLaundry;
import washtrack.service.ProgressListener;
import washtrack.worker.MesinLaundryPool;

public final class PanelPelanggan extends JPanel implements ProgressListener {
    private static final long serialVersionUID = 1L;

    private static final String TAB_NOTA = "NOTA";
    private static final String TAB_RIWAYAT = "RIWAYAT";

    private final MainFrame mainFrame;
    private final transient ManajerPesanan manajerPesanan;
    private final transient MesinLaundryPool mesinPool;

    private String tabAktif = TAB_NOTA;

    private final JButton btnTabNota;
    private final JButton btnTabRiwayat;

    private final CardLayout cardLayout;
    private final JPanel panelKonten;

    // ============================================================
    // TAB 1: CEK & BAYAR NOTA (LAYOUT 2 KOLOM BERSIH & LEGA)
    // ============================================================
    private final JTextField txtCariNota;
    private final JPanel panelIsiNota;
    private final JPanel panelKosongNota;
    private final JLabel lblKosongNota;
    private final JPanel panelDuaKolom;

    // Kolom Kiri: Info Nota, Pembayaran, & Progres
    private final JLabel lblNotaJudul;
    private final JPanel panelBadgeUtama;
    private final JLabel lblValNama;
    private final JLabel lblValHp;
    private final JLabel lblValLayanan;
    private final JLabel lblValBerat;
    private final JLabel lblValTanggal;
    private final JLabel lblValPembayaran;

    private final JLabel lblTotalBiaya;
    private final JLabel lblKetBayar;
    private final JButton btnBayarSekarang;
    private final JButton btnBatalkan;
    private final JButton btnCetakStruk;

    private final JPanel panelStepper;
    private final JLabel lblStatusProgres;
    private final JLabel lblPersen;
    private final JProgressBar barProgres;

    private final JPanel panelInfoPengambilan;
    private final JLabel lblInfoPengambilan;

    // Kolom Kanan: Riwayat Perubahan Status (tinggi penuh, tidak terpotong)
    private final DefaultTableModel modelRiwayatStatus;

    private transient PesananLaundry pesananAktif;
    private StatusCucian statusTerakhir;

    // ============================================================
    // TAB 2: RIWAYAT PESANAN (CUKUP NO. HP / CARI NOTA)
    // ============================================================
    private final JTextField txtNoHp;
    private final JTextField txtFilterNota;
    private final JLabel lblInfoRiwayat;
    private final DefaultTableModel modelTabelRiwayat;
    private final JTable tabelRiwayat;
    private final JButton btnBukaDetailRiwayat;
    private final JButton btnStrukRiwayat;
    private final transient ArrayList<PesananLaundry> daftarRiwayat;
    private transient PesananLaundry pesananRiwayatTerpilih;

    public PanelPelanggan(MainFrame mainFrame, ManajerPesanan manajerPesanan, MesinLaundryPool mesinPool) {
        this.mainFrame = mainFrame;
        this.manajerPesanan = manajerPesanan;
        this.mesinPool = mesinPool;
        this.daftarRiwayat = new ArrayList<PesananLaundry>();

        setBackground(MainFrame.WARNA_BG_UTAMA);
        setLayout(new BorderLayout());

        // Navigasi 2 tab yang bersih (tanpa banner bertumpuk)
        JPanel barNav = new JPanel(new BorderLayout());
        barNav.setBackground(MainFrame.WARNA_PUTIH);
        barNav.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.WARNA_BORDER));

        JPanel panelTabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTabs.setBackground(MainFrame.WARNA_PUTIH);
        panelTabs.setBorder(new EmptyBorder(0, 16, 0, 0));

        btnTabNota = buatTombolTab("Cek Nota", TAB_NOTA);
        btnTabRiwayat = buatTombolTab("Riwayat Pesanan", TAB_RIWAYAT);
        panelTabs.add(btnTabNota);
        panelTabs.add(btnTabRiwayat);

        barNav.add(panelTabs, BorderLayout.WEST);

        // Inisialisasi Tab 1
        txtCariNota = buatTextField(230);
        panelIsiNota = new JPanel(new BorderLayout());
        panelIsiNota.setOpaque(false);

        panelKosongNota = MainFrame.buatPanelKartu();
        panelKosongNota.setLayout(new BorderLayout());
        lblKosongNota = new JLabel(
            "Masukkan Nomor Nota dari kasir (contoh: WT-001) lalu klik Cari Nota.",
            SwingConstants.CENTER
        );
        lblKosongNota.setFont(MainFrame.FONT_REGULAR_14);
        lblKosongNota.setForeground(MainFrame.WARNA_TEKS_REDUP);
        lblKosongNota.setBorder(new EmptyBorder(60, 24, 60, 24));
        panelKosongNota.add(lblKosongNota, BorderLayout.CENTER);

        panelDuaKolom = new JPanel(new GridBagLayout());
        panelDuaKolom.setOpaque(false);

        lblNotaJudul = new JLabel("-");
        lblNotaJudul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblNotaJudul.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        panelBadgeUtama = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelBadgeUtama.setOpaque(false);

        lblValNama = buatNilai();
        lblValHp = buatNilai();
        lblValLayanan = buatNilai();
        lblValBerat = buatNilai();
        lblValTanggal = buatNilai();
        lblValPembayaran = buatNilai();

        lblTotalBiaya = new JLabel("Rp 0");
        lblTotalBiaya.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotalBiaya.setForeground(new Color(21, 128, 61));

        lblKetBayar = new JLabel("-");
        lblKetBayar.setFont(MainFrame.FONT_REGULAR_12);
        lblKetBayar.setForeground(MainFrame.WARNA_TEKS_REDUP);

        btnBayarSekarang = MainFrame.buatTombolHijau("Bayar Sekarang");
        btnBatalkan = MainFrame.buatTombolKeluar("Batalkan");
        btnCetakStruk = MainFrame.buatTombolBiru("Cetak Struk");

        panelStepper = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        panelStepper.setOpaque(false);

        lblStatusProgres = new JLabel("-");
        lblStatusProgres.setFont(MainFrame.FONT_REGULAR_13);
        lblStatusProgres.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        lblPersen = new JLabel("0%", SwingConstants.RIGHT);
        lblPersen.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPersen.setForeground(MainFrame.WARNA_BIRU_UTAMA);

        barProgres = MainFrame.buatProgressBarModern();

        panelInfoPengambilan = new JPanel(new BorderLayout());
        lblInfoPengambilan = new JLabel("-");
        lblInfoPengambilan.setFont(MainFrame.FONT_BOLD_12);
        panelInfoPengambilan.add(lblInfoPengambilan, BorderLayout.CENTER);
        panelInfoPengambilan.setVisible(false);

        modelRiwayatStatus = new DefaultTableModel(new String[] { "Tahap", "Keterangan" }, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Inisialisasi Tab 2
        txtNoHp = buatTextField(200);
        txtFilterNota = buatTextField(150);
        lblInfoRiwayat = new JLabel("Masukkan No. HP untuk melihat semua riwayat pesanan Anda.");
        lblInfoRiwayat.setFont(MainFrame.FONT_REGULAR_12);
        lblInfoRiwayat.setForeground(MainFrame.WARNA_TEKS_REDUP);

        modelTabelRiwayat = new DefaultTableModel(
            new String[] { "No. Nota", "Tanggal", "Layanan", "Berat", "Total", "Pembayaran", "Status" },
            0
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelRiwayat = new JTable(modelTabelRiwayat);
        btnBukaDetailRiwayat = MainFrame.buatTombolHijau("Lihat Detail");
        btnStrukRiwayat = MainFrame.buatTombolBiru("Cetak Struk");
        btnBukaDetailRiwayat.setEnabled(false);
        btnStrukRiwayat.setEnabled(false);

        cardLayout = new CardLayout();
        panelKonten = new JPanel(cardLayout);
        panelKonten.setBackground(MainFrame.WARNA_BG_UTAMA);
        panelKonten.add(bangunTabNota(), TAB_NOTA);
        panelKonten.add(bangunTabRiwayat(), TAB_RIWAYAT);

        add(barNav, BorderLayout.NORTH);
        add(panelKonten, BorderLayout.CENTER);

        tampilkanTab(TAB_NOTA);
    }

    // ============================================================
    // TAB 1: LAYOUT 2 KOLOM CLEAN (KIRI: DETAIL & PROGRES | KANAN: RIWAYAT STATUS)
    // ============================================================

    private JPanel bangunTabNota() {
        JPanel halaman = new JPanel(new BorderLayout(0, 16));
        halaman.setBackground(MainFrame.WARNA_BG_UTAMA);
        halaman.setBorder(new EmptyBorder(18, 24, 22, 24));

        // Bar pencarian bersih
        JPanel barCari = MainFrame.buatPanelKartu();
        barCari.setLayout(new BorderLayout(12, 0));
        barCari.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel lblJudulCari = new JLabel("Cek Transaksi & Status Cucian");
        lblJudulCari.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudulCari.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        JPanel kananCari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kananCari.setOpaque(false);
        JButton btnCari = MainFrame.buatTombolBiru("Cari Nota");
        btnCari.setPreferredSize(new Dimension(115, 38));

        kananCari.add(buatLabelKecil("No. Nota:"));
        kananCari.add(txtCariNota);
        kananCari.add(btnCari);

        barCari.add(lblJudulCari, BorderLayout.WEST);
        barCari.add(kananCari, BorderLayout.EAST);

        // --- KARTU KIRI: Detail Nota, Pembayaran, & Progres ---
        JPanel kartuKiri = MainFrame.buatPanelKartu();
        kartuKiri.setLayout(new BoxLayout(kartuKiri, BoxLayout.Y_AXIS));
        kartuKiri.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel headerKiri = new JPanel(new BorderLayout(10, 0));
        headerKiri.setOpaque(false);
        headerKiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerKiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        headerKiri.add(lblNotaJudul, BorderLayout.WEST);
        headerKiri.add(panelBadgeUtama, BorderLayout.EAST);

        // Info transaksi rapi 3 baris x 2 kolom (mudah dipindai mata)
        JPanel gridInfo = new JPanel(new GridLayout(3, 2, 16, 10));
        gridInfo.setOpaque(false);
        gridInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        gridInfo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 126));
        gridInfo.add(buatPasanganInfo("Pelanggan", lblValNama));
        gridInfo.add(buatPasanganInfo("No. HP", lblValHp));
        gridInfo.add(buatPasanganInfo("Paket Layanan", lblValLayanan));
        gridInfo.add(buatPasanganInfo("Berat Cucian", lblValBerat));
        gridInfo.add(buatPasanganInfo("Tanggal Transaksi", lblValTanggal));
        gridInfo.add(buatPasanganInfo("Status Pembayaran", lblValPembayaran));

        // Kotak Total & Tombol Aksi
        JPanel kotakBayar = new JPanel(new BorderLayout(12, 0));
        kotakBayar.setBackground(new Color(248, 250, 252));
        kotakBayar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.WARNA_BORDER),
            new EmptyBorder(14, 16, 14, 16)
        ));
        kotakBayar.setAlignmentX(Component.LEFT_ALIGNMENT);
        kotakBayar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        JPanel kiriBayar = new JPanel();
        kiriBayar.setOpaque(false);
        kiriBayar.setLayout(new BoxLayout(kiriBayar, BoxLayout.Y_AXIS));
        lblTotalBiaya.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblKetBayar.setAlignmentX(Component.LEFT_ALIGNMENT);
        kiriBayar.add(lblTotalBiaya);
        kiriBayar.add(Box.createVerticalStrut(2));
        kiriBayar.add(lblKetBayar);

        JPanel kananBayar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        kananBayar.setOpaque(false);
        kananBayar.add(btnBatalkan);
        kananBayar.add(btnBayarSekarang);
        kananBayar.add(btnCetakStruk);

        kotakBayar.add(kiriBayar, BorderLayout.WEST);
        kotakBayar.add(kananBayar, BorderLayout.EAST);

        // Bagian Progres Cucian
        JLabel lblJudulProgres = new JLabel("Progres Cucian");
        lblJudulProgres.setFont(MainFrame.FONT_BOLD_14);
        lblJudulProgres.setForeground(MainFrame.WARNA_TEKS_UTAMA);
        lblJudulProgres.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelStepper.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelStepper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JPanel boxBar = new JPanel(new BorderLayout(0, 6));
        boxBar.setOpaque(false);
        boxBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        boxBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JPanel barisLabelBar = new JPanel(new BorderLayout());
        barisLabelBar.setOpaque(false);
        barisLabelBar.add(lblStatusProgres, BorderLayout.WEST);
        barisLabelBar.add(lblPersen, BorderLayout.EAST);

        boxBar.add(barisLabelBar, BorderLayout.NORTH);
        boxBar.add(barProgres, BorderLayout.CENTER);

        panelInfoPengambilan.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelInfoPengambilan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        kartuKiri.add(headerKiri);
        kartuKiri.add(Box.createVerticalStrut(14));
        kartuKiri.add(gridInfo);
        kartuKiri.add(Box.createVerticalStrut(16));
        kartuKiri.add(kotakBayar);
        kartuKiri.add(Box.createVerticalStrut(18));
        kartuKiri.add(lblJudulProgres);
        kartuKiri.add(Box.createVerticalStrut(8));
        kartuKiri.add(panelStepper);
        kartuKiri.add(Box.createVerticalStrut(10));
        kartuKiri.add(boxBar);
        kartuKiri.add(Box.createVerticalStrut(14));
        kartuKiri.add(panelInfoPengambilan);
        kartuKiri.add(Box.createVerticalGlue());

        // --- KARTU KANAN: Riwayat Perubahan Status (tinggi penuh & bersih) ---
        JPanel kartuKanan = MainFrame.buatPanelKartu();
        kartuKanan.setLayout(new BorderLayout(0, 12));
        kartuKanan.setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel lblJudulKanan = new JLabel("Riwayat Perubahan Status");
        lblJudulKanan.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudulKanan.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        JTable tabelLog = new JTable(modelRiwayatStatus);
        MainFrame.rapikanTabelModern(tabelLog);
        tabelLog.setRowHeight(46);

        tabelLog.getColumnModel().getColumn(0).setPreferredWidth(115);
        tabelLog.getColumnModel().getColumn(0).setMaxWidth(130);
        tabelLog.getColumnModel().getColumn(1).setPreferredWidth(240);

        DefaultTableCellRenderer padRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
                );
                lbl.setBorder(new EmptyBorder(0, 8, 0, 8));
                if (column == 0 && value != null) {
                    // Baris 1: nama tahap (tebal), baris 2: waktu singkat (abu-abu)
                    String[] bagian = String.valueOf(value).split("\\|", 2);
                    lbl.setText("<html><b>" + bagian[0] + "</b>"
                        + (bagian.length > 1 ? "<br><font color='#64748b' size='2'>" + bagian[1] + "</font>" : "")
                        + "</html>");
                }
                if (column == 1 && value != null) {
                    // Teks panjang dibungkus ke baris berikutnya, tidak dipotong "..."
                    int lebar = Math.max(120, table.getColumnModel().getColumn(1).getWidth() - 55);
                    lbl.setText("<html><body style='width:" + lebar + "px'>" + value + "</body></html>");
                    lbl.setToolTipText(String.valueOf(value));
                }
                return lbl;
            }
        };
        tabelLog.getColumnModel().getColumn(0).setCellRenderer(padRenderer);
        tabelLog.getColumnModel().getColumn(1).setCellRenderer(padRenderer);

        JScrollPane scrollLog = new JScrollPane(tabelLog);
        scrollLog.setBorder(BorderFactory.createLineBorder(MainFrame.WARNA_BORDER));
        scrollLog.getViewport().setBackground(Color.WHITE);

        kartuKanan.add(lblJudulKanan, BorderLayout.NORTH);
        kartuKanan.add(scrollLog, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.5;
        gbc.insets = new Insets(0, 0, 0, 10);
        panelDuaKolom.add(kartuKiri, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.5;
        gbc.insets = new Insets(0, 10, 0, 0);
        panelDuaKolom.add(kartuKanan, gbc);

        panelIsiNota.add(panelKosongNota, BorderLayout.CENTER);

        halaman.add(barCari, BorderLayout.NORTH);
        halaman.add(panelIsiNota, BorderLayout.CENTER);

        ActionListener aksiCari = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cariNota(txtCariNota.getText().trim(), true);
            }
        };
        btnCari.addActionListener(aksiCari);
        txtCariNota.addActionListener(aksiCari);

        btnBayarSekarang.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesBayarSekarang();
            }
        });

        btnBatalkan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesBatalkanPesanan();
            }
        });

        btnCetakStruk.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tampilkanDialogStruk(pesananAktif);
            }
        });

        return halaman;
    }

    // ============================================================
    // TAB 2: RIWAYAT PESANAN (NO. HP + KODE AKSES / CARI NOTA)
    // ============================================================

    private JPanel bangunTabRiwayat() {
        JPanel halaman = new JPanel(new BorderLayout(0, 16));
        halaman.setBackground(MainFrame.WARNA_BG_UTAMA);
        halaman.setBorder(new EmptyBorder(18, 24, 22, 24));

        JPanel kartuAkses = MainFrame.buatPanelKartu();
        kartuAkses.setLayout(new BorderLayout(0, 8));
        kartuAkses.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel barisAtas = new JPanel(new BorderLayout(12, 0));
        barisAtas.setOpaque(false);

        JLabel lblJudul = new JLabel("Riwayat Pesanan");
        lblJudul.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudul.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        JPanel formAkses = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        formAkses.setOpaque(false);
        JButton btnLihat = MainFrame.buatTombolHijau("Lihat Riwayat");
        btnLihat.setPreferredSize(new Dimension(130, 38));

        formAkses.add(buatLabelKecil("No. HP:"));
        formAkses.add(txtNoHp);
        formAkses.add(btnLihat);

        barisAtas.add(lblJudul, BorderLayout.WEST);
        barisAtas.add(formAkses, BorderLayout.EAST);

        kartuAkses.add(barisAtas, BorderLayout.NORTH);
        kartuAkses.add(lblInfoRiwayat, BorderLayout.SOUTH);

        JPanel kartuTabel = MainFrame.buatPanelKartu();
        kartuTabel.setLayout(new BorderLayout(0, 12));
        kartuTabel.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel headerTabel = new JPanel(new BorderLayout());
        headerTabel.setOpaque(false);

        JLabel lblDaftar = new JLabel("Daftar Transaksi");
        lblDaftar.setFont(MainFrame.FONT_BOLD_14);
        lblDaftar.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        JPanel boxFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        boxFilter.setOpaque(false);
        JButton btnCariNota = MainFrame.buatTombolBiru("Cari");
        btnCariNota.setFont(MainFrame.FONT_BOLD_12);
        btnCariNota.setPreferredSize(new Dimension(76, 34));
        txtFilterNota.setPreferredSize(new Dimension(145, 34));

        boxFilter.add(buatLabelKecil("Cari Nota:"));
        boxFilter.add(txtFilterNota);
        boxFilter.add(btnCariNota);

        headerTabel.add(lblDaftar, BorderLayout.WEST);
        headerTabel.add(boxFilter, BorderLayout.EAST);

        MainFrame.rapikanTabelModern(tabelRiwayat);
        tabelRiwayat.setRowHeight(36);
        tabelRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabelRiwayat);
        scroll.setBorder(BorderFactory.createLineBorder(MainFrame.WARNA_BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel footerTabel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footerTabel.setOpaque(false);
        btnBukaDetailRiwayat.setFont(MainFrame.FONT_BOLD_12);
        btnStrukRiwayat.setFont(MainFrame.FONT_BOLD_12);
        footerTabel.add(btnStrukRiwayat);
        footerTabel.add(btnBukaDetailRiwayat);

        kartuTabel.add(headerTabel, BorderLayout.NORTH);
        kartuTabel.add(scroll, BorderLayout.CENTER);
        kartuTabel.add(footerTabel, BorderLayout.SOUTH);

        halaman.add(kartuAkses, BorderLayout.NORTH);
        halaman.add(kartuTabel, BorderLayout.CENTER);

        ActionListener aksiLihat = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                muatRiwayat();
            }
        };
        btnLihat.addActionListener(aksiLihat);
        txtNoHp.addActionListener(aksiLihat);

        ActionListener aksiFilter = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cariRiwayatByNota();
            }
        };
        btnCariNota.addActionListener(aksiFilter);
        txtFilterNota.addActionListener(aksiFilter);

        tabelRiwayat.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int row = tabelRiwayat.getSelectedRow();
                    if (row >= 0 && row < modelTabelRiwayat.getRowCount()) {
                        String nota = String.valueOf(modelTabelRiwayat.getValueAt(row, 0));
                        pesananRiwayatTerpilih = manajerPesanan.cariByResiTerbaru(nota);
                        btnBukaDetailRiwayat.setEnabled(pesananRiwayatTerpilih != null);
                        btnStrukRiwayat.setEnabled(pesananRiwayatTerpilih != null && pesananRiwayatTerpilih.isSudahDibayar());
                    }
                }
            }
        });

        btnBukaDetailRiwayat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (pesananRiwayatTerpilih != null) {
                    txtCariNota.setText(pesananRiwayatTerpilih.getKodeResi());
                    cariNota(pesananRiwayatTerpilih.getKodeResi(), false);
                    tampilkanTab(TAB_NOTA);
                }
            }
        });

        btnStrukRiwayat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (pesananRiwayatTerpilih != null) {
                    tampilkanDialogStruk(pesananRiwayatTerpilih);
                }
            }
        });

        return halaman;
    }

    // ============================================================
    // LOGIKA PELANGGAN
    // ============================================================

    public void bukaDenganNomorNota(String nomorNota) {
        tampilkanTab(TAB_NOTA);
        if (nomorNota != null && !nomorNota.trim().isEmpty()) {
            String kode = nomorNota.trim().toUpperCase();
            txtCariNota.setText(kode);
            cariNota(kode, false);
        }
        perbaruiTampilanAktif();
    }

    public void tampilkanTab(String namaTab) {
        this.tabAktif = namaTab;
        cardLayout.show(panelKonten, namaTab);
        aturGayaTab(btnTabNota, TAB_NOTA.equals(tabAktif));
        aturGayaTab(btnTabRiwayat, TAB_RIWAYAT.equals(tabAktif));
        perbaruiTampilanAktif();
    }

    public void perbaruiTampilanAktif() {
        if (pesananAktif != null) {
            renderDetailNota(pesananAktif);
        }
        if (!daftarRiwayat.isEmpty()) {
            renderTabelRiwayat();
        }
    }

    private void cariNota(String nomorNota, boolean tampilkanPopup) {
        if (nomorNota.isEmpty()) {
            pesananAktif = null;
            statusTerakhir = null;
            tampilkanKosong("Masukkan Nomor Nota dari kasir (contoh: WT-001) lalu klik Cari Nota.");
            return;
        }
        PesananLaundry hasil = manajerPesanan.cariByResiTerbaru(nomorNota);
        if (hasil == null) {
            pesananAktif = null;
            statusTerakhir = null;
            String pesan = "Transaksi dengan Nomor Nota \"" + nomorNota + "\" tidak ditemukan.";
            tampilkanKosong(pesan);
            if (tampilkanPopup) {
                JOptionPane.showMessageDialog(this, pesan, "Nota Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
            }
            return;
        }
        pesananAktif = hasil;
        statusTerakhir = hasil.getStatusTerkini();
        renderDetailNota(hasil);
    }

    private void tampilkanKosong(String pesan) {
        lblKosongNota.setText(pesan);
        panelIsiNota.removeAll();
        panelIsiNota.add(panelKosongNota, BorderLayout.CENTER);
        panelIsiNota.revalidate();
        panelIsiNota.repaint();
    }

    private void renderDetailNota(PesananLaundry p) {
        manajerPesanan.periksaSemuaKedaluwarsa();

        StatusCucian status = p.getStatusTerkini();
        PesananLaundry.StatusPembayaran stBayar = p.getStatusPembayaran();
        int progres = p.getProgres();

        // Header Nota
        lblNotaJudul.setText("Nota " + p.getKodeResi());
        panelBadgeUtama.removeAll();
        panelBadgeUtama.add(MainFrame.buatBadge(
            status.getLabelStatus(),
            MainFrame.warnaBgStatus(status),
            MainFrame.warnaTeksStatus(status),
            MainFrame.warnaBorderStatus(status)
        ));
        panelBadgeUtama.revalidate();
        panelBadgeUtama.repaint();

        // Info Rapi 2x3
        lblValNama.setText(p.getPelanggan().getNama());
        lblValHp.setText(p.getPelanggan().getNoHp());
        lblValLayanan.setText(p.getLayanan().getNamaLayanan()
            + " (" + LayananLaundry.formatRupiah(p.getLayanan().getTarifPerKg()) + "/kg)");
        lblValBerat.setText(String.format("%.1f kg", p.getBeratKg()));
        lblValTanggal.setText(p.getWaktuMasuk());
        lblValPembayaran.setText(stBayar.getLabel());

        // Total & Aksi
        lblTotalBiaya.setText(LayananLaundry.formatRupiah(p.getTotalBiaya()));
        if (stBayar == PesananLaundry.StatusPembayaran.MENUNGGU_PEMBAYARAN) {
            lblKetBayar.setText("Menunggu pembayaran untuk mulai diproses");
            lblKetBayar.setForeground(new Color(180, 83, 9));
        } else if (stBayar == PesananLaundry.StatusPembayaran.BERHASIL) {
            lblKetBayar.setText("Lunas via " + p.getMetodePembayaran() + "  \u2022  " + p.getWaktuBayar());
            lblKetBayar.setForeground(new Color(21, 128, 61));
        } else {
            lblKetBayar.setText("Pembayaran Gagal / Dibatalkan");
            lblKetBayar.setForeground(new Color(185, 28, 28));
        }

        boolean bisaBayar = (stBayar == PesananLaundry.StatusPembayaran.MENUNGGU_PEMBAYARAN) && !p.isDibatalkan();
        btnBayarSekarang.setVisible(bisaBayar);
        btnBatalkan.setVisible(bisaBayar);
        btnCetakStruk.setVisible(p.isSudahDibayar());

        // Stepper 6 tahap (bersih tanpa simbol kotak rusak)
        panelStepper.removeAll();
        if (status != StatusCucian.DIBATALKAN) {
            StatusCucian[] enamTahap = new StatusCucian[] {
                StatusCucian.ANTRE_MESIN, StatusCucian.DICUCI, StatusCucian.DIKERINGKAN,
                StatusCucian.DISETRIKA, StatusCucian.SELESAI, StatusCucian.DIAMBIL
            };
            int idxAktif = -1;
            for (int i = 0; i < enamTahap.length; i++) {
                if (enamTahap[i] == status) {
                    idxAktif = i;
                    break;
                }
            }
            for (int i = 0; i < enamTahap.length; i++) {
                StatusCucian tahap = enamTahap[i];
                String teks = tahap.getLabelLangkah();
                JLabel badge;
                if (idxAktif > i || status == StatusCucian.DIAMBIL) {
                    badge = MainFrame.buatBadge(
                        teks,
                        new Color(220, 252, 231),
                        new Color(21, 128, 61),
                        new Color(134, 239, 172)
                    );
                } else if (i == idxAktif) {
                    badge = MainFrame.buatBadge(
                        teks,
                        MainFrame.WARNA_BIRU_UTAMA,
                        Color.WHITE,
                        MainFrame.WARNA_TAB_AKTIF
                    );
                } else {
                    badge = MainFrame.buatBadge(
                        teks,
                        MainFrame.WARNA_ABU_MUDA,
                        MainFrame.WARNA_TEKS_REDUP,
                        MainFrame.WARNA_BORDER
                    );
                }
                panelStepper.add(badge);
                if (i < enamTahap.length - 1) {
                    JLabel panah = new JLabel(">");
                    panah.setFont(MainFrame.FONT_BOLD_12);
                    panah.setForeground(MainFrame.WARNA_TEKS_REDUP);
                    panelStepper.add(panah);
                }
            }
        }
        panelStepper.revalidate();
        panelStepper.repaint();

        // Progress bar & Timer Pengerjaan (MM:SS)
        String timerBerjalan = PesananLaundry.formatTimer(p.getDurasiBerjalanDetik());
        String timerSisa = PesananLaundry.formatTimer(p.getEstimasiDetik());

        lblPersen.setText(progres + "%");
        barProgres.setValue(progres);
        if (status == StatusCucian.MENUNGGU_PEMBAYARAN) {
            lblStatusProgres.setText("Menunggu pembayaran  \u2022  Estimasi pengerjaan " + timerSisa);
        } else if (status == StatusCucian.DIBATALKAN) {
            lblStatusProgres.setText("Pesanan dibatalkan");
        } else if (status == StatusCucian.SELESAI) {
            String durasiInfo = p.getDurasiBerjalanDetik() > 0 ? " (Durasi " + timerBerjalan + ")" : "";
            lblStatusProgres.setText("Selesai pada " + p.getWaktuSelesai() + durasiInfo);
        } else if (status == StatusCucian.DIAMBIL) {
            lblStatusProgres.setText("Sudah diambil pada " + p.getWaktuDiambil());
        } else if (status == StatusCucian.ANTRE_MESIN || status == StatusCucian.DITERIMA) {
            lblStatusProgres.setText("Antre Mesin  \u2022  Timer " + timerBerjalan + "  |  Estimasi " + timerSisa);
        } else {
            lblStatusProgres.setText(
                status.getNamaTahap() + "  \u2022  Timer " + timerBerjalan + "  |  Sisa " + timerSisa
            );
        }

        // Info Pengambilan (hanya 1 kotak jelas, tidak pernah dobel)
        if (status == StatusCucian.SELESAI) {
            aturBoxPengambilan(
                new Color(220, 252, 231), new Color(134, 239, 172), new Color(21, 128, 61),
                "Siap Diambil (Belum Diambil) — Tunjukkan nota " + p.getKodeResi() + " di kasir."
            );
        } else if (status == StatusCucian.DIAMBIL) {
            aturBoxPengambilan(
                new Color(209, 250, 229), new Color(110, 231, 183), new Color(4, 120, 87),
                "Status Pengambilan: Sudah Diambil (Dikonfirmasi Admin)."
            );
        } else if (status == StatusCucian.DIBATALKAN) {
            aturBoxPengambilan(
                new Color(254, 226, 226), new Color(252, 165, 165), new Color(185, 28, 28),
                "Pesanan dibatalkan — tidak diproses oleh mesin."
            );
        } else {
            panelInfoPengambilan.setVisible(false);
        }

        // Tabel Riwayat Perubahan Status (kolom kanan tinggi penuh)
        modelRiwayatStatus.setRowCount(0);
        ArrayList<PesananLaundry.CatatanStatus> logs = p.getRiwayatStatus();
        for (int i = 0; i < logs.size(); i++) {
            PesananLaundry.CatatanStatus c = logs.get(i);
            modelRiwayatStatus.addRow(new Object[] {
                c.getStatus().getLabelStatus() + "|" + waktuSingkat(c.getWaktu()),
                c.getKeterangan()
            });
        }

        if (panelDuaKolom.getParent() != panelIsiNota) {
            panelIsiNota.removeAll();
            panelIsiNota.add(panelDuaKolom, BorderLayout.CENTER);
            panelIsiNota.revalidate();
        }
        panelIsiNota.repaint();
    }

    /** "18-12-2026 19:46:12" -> "18/12 19:46" agar muat di kolom sempit. */
    private static String waktuSingkat(String waktu) {
        if (waktu != null && waktu.matches("\\d{2}-\\d{2}-\\d{4} \\d{2}:\\d{2}.*")) {
            return waktu.substring(0, 2) + "/" + waktu.substring(3, 5) + " " + waktu.substring(11, 16);
        }
        return waktu;
    }

    private void prosesBayarSekarang() {
        if (pesananAktif == null) {
            return;
        }
        manajerPesanan.periksaSemuaKedaluwarsa();
        if (pesananAktif.isSudahDibayar() || pesananAktif.isDibatalkan()) {
            renderDetailNota(pesananAktif);
            return;
        }

        final Pembayaran[] metodePilihan = Pembayaran.semua();
        final JComboBox<String> cmbMetode = new JComboBox<String>();
        for (int i = 0; i < metodePilihan.length; i++) {
            cmbMetode.addItem(metodePilihan[i].getNamaMetode());
        }
        cmbMetode.setFont(MainFrame.FONT_REGULAR_14);
        cmbMetode.setAlignmentX(Component.LEFT_ALIGNMENT);

        final double total = pesananAktif.getTotalBiaya();
        final JLabel lblInstruksi = new JLabel();
        lblInstruksi.setFont(MainFrame.FONT_REGULAR_13);
        lblInstruksi.setForeground(MainFrame.WARNA_TEKS_REDUP);
        lblInstruksi.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbMetode.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int idx = cmbMetode.getSelectedIndex();
                lblInstruksi.setText("<html><body style='width:280px'>"
                    + metodePilihan[idx].getInstruksiBayar(total) + "</body></html>");
            }
        });
        cmbMetode.setSelectedIndex(0);
        lblInstruksi.setText("<html><body style='width:280px'>"
            + metodePilihan[0].getInstruksiBayar(total) + "</body></html>");

        JPanel panelDialog = new JPanel();
        panelDialog.setLayout(new BoxLayout(panelDialog, BoxLayout.Y_AXIS));
        JLabel lblInfo = new JLabel("<html>Nota: <b>" + pesananAktif.getKodeResi() + "</b><br>"
            + "Total bayar: <b style='color:#15803d'>"
            + LayananLaundry.formatRupiah(total) + "</b></html>");
        lblInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelDialog.add(lblInfo);
        panelDialog.add(Box.createVerticalStrut(12));
        JLabel lblMetode = new JLabel("Metode pembayaran:");
        lblMetode.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelDialog.add(lblMetode);
        panelDialog.add(Box.createVerticalStrut(6));
        panelDialog.add(cmbMetode);
        panelDialog.add(Box.createVerticalStrut(10));
        panelDialog.add(lblInstruksi);

        int konfirm = JOptionPane.showConfirmDialog(
            this, panelDialog, "Konfirmasi Pembayaran", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (konfirm != JOptionPane.OK_OPTION) {
            return;
        }

        final String metode = metodePilihan[cmbMetode.getSelectedIndex()].getNamaMetode();
        final PesananLaundry target = pesananAktif;
        // Simpan pembayaran ke database di thread terpisah (tidak membekukan layar)
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return manajerPesanan.konfirmasiPembayaran(target.getKodeResi(), metode);
            }

            @Override
            protected void done() {
                boolean sukses = false;
                try {
                    sukses = get();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    sukses = false;
                }
                if (sukses) {
                    mesinPool.tambahKeAntrean(target);
                    mainFrame.perbaruiSemuaPanel();
                } else {
                    mainFrame.perbaruiSemuaPanel();
                    JOptionPane.showMessageDialog(PanelPelanggan.this,
                        "Pembayaran gagal atau batas waktu telah habis.",
                        "Pembayaran Gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void prosesBatalkanPesanan() {
        if (pesananAktif == null || pesananAktif.isSudahDibayar() || pesananAktif.isDibatalkan()) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(
            this,
            "Batalkan pesanan " + pesananAktif.getKodeResi() + "?",
            "Batalkan Pesanan",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (jawab == JOptionPane.YES_OPTION) {
            final String resi = pesananAktif.getKodeResi();
            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return manajerPesanan.batalkanPesananKarenaGagalBayar(
                        resi, "Pembayaran dibatalkan oleh pelanggan");
                }

                @Override
                protected void done() {
                    mainFrame.perbaruiSemuaPanel();
                }
            }.execute();
        }
    }

    private void muatRiwayat() {
        String noHp = txtNoHp.getText().trim();
        if (noHp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan No. HP terlebih dahulu.",
                "Riwayat Pesanan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ArrayList<PesananLaundry> hasil = manajerPesanan.getPesananByNoHp(noHp);
        daftarRiwayat.clear();
        daftarRiwayat.addAll(hasil);
        pesananRiwayatTerpilih = null;
        btnBukaDetailRiwayat.setEnabled(false);
        btnStrukRiwayat.setEnabled(false);

        if (hasil.isEmpty()) {
            modelTabelRiwayat.setRowCount(0);
            JOptionPane.showMessageDialog(this, "Riwayat tidak ditemukan untuk No. HP tersebut.",
                "Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        lblInfoRiwayat.setText("Ditemukan " + hasil.size() + " pesanan untuk No. HP " + noHp);
        renderTabelRiwayat();
    }

    private void cariRiwayatByNota() {
        String nota = txtFilterNota.getText().trim();
        if (nota.isEmpty()) {
            renderTabelRiwayat();
            return;
        }
        if (!daftarRiwayat.isEmpty()) {
            modelTabelRiwayat.setRowCount(0);
            for (int i = 0; i < daftarRiwayat.size(); i++) {
                PesananLaundry p = daftarRiwayat.get(i);
                if (p.getKodeResi().toUpperCase().contains(nota.toUpperCase())) {
                    tambahBarisRiwayat(p);
                }
            }
        } else {
            PesananLaundry hasil = manajerPesanan.cariByResiTerbaru(nota);
            if (hasil == null) {
                JOptionPane.showMessageDialog(this, "Nota \"" + nota + "\" tidak ditemukan.",
                    "Cari Nota", JOptionPane.WARNING_MESSAGE);
                return;
            }
            daftarRiwayat.clear();
            daftarRiwayat.add(hasil);
            lblInfoRiwayat.setText("Hasil pencarian Nota: " + hasil.getKodeResi());
            renderTabelRiwayat();
        }
    }

    private void renderTabelRiwayat() {
        modelTabelRiwayat.setRowCount(0);
        for (int i = daftarRiwayat.size() - 1; i >= 0; i--) {
            tambahBarisRiwayat(daftarRiwayat.get(i));
        }
    }

    private void tambahBarisRiwayat(PesananLaundry p) {
        modelTabelRiwayat.addRow(new Object[] {
            p.getKodeResi(),
            p.getWaktuMasuk(),
            p.getLayanan().getNamaLayanan(),
            String.format("%.1f kg", p.getBeratKg()),
            LayananLaundry.formatRupiah(p.getTotalBiaya()),
            p.getStatusPembayaran().getLabel(),
            p.getStatusTerkini().getLabelStatus()
        });
    }

    public void tampilkanDialogStruk(final PesananLaundry pesanan) {
        if (pesanan == null) {
            return;
        }
        final JDialog dialog = new JDialog(mainFrame, "Struk " + pesanan.getKodeResi(), true);
        dialog.setSize(430, 520);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout(0, 10));

        final JTextArea area = new JTextArea(pesanan.buatTeksStruk());
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        JButton btnSimpan = MainFrame.buatTombolBiru("Simpan (.txt)");
        btnSimpan.setFont(MainFrame.FONT_BOLD_12);
        btnSimpan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setSelectedFile(new File("Nota_" + pesanan.getKodeResi() + ".txt"));
                if (chooser.showSaveDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                    try (OutputStreamWriter w = new OutputStreamWriter(
                            new FileOutputStream(chooser.getSelectedFile()), StandardCharsets.UTF_8)) {
                        w.write(area.getText());
                        JOptionPane.showMessageDialog(dialog, "Struk berhasil disimpan.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "Gagal menyimpan: " + ex.getMessage());
                    }
                }
            }
        });

        JButton btnPrint = MainFrame.buatTombolHijau("Print");
        btnPrint.setFont(MainFrame.FONT_BOLD_12);
        btnPrint.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    area.print();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Gagal print: " + ex.getMessage());
                }
            }
        });

        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        tombol.add(btnSimpan);
        tombol.add(btnPrint);
        tombol.add(btnTutup);

        dialog.add(new JScrollPane(area), BorderLayout.CENTER);
        dialog.add(tombol, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ============================================================
    // LISTENER REAL-TIME
    // ============================================================

    @Override
    public void onProgressUpdate(PesananLaundry pesanan) {
        if (pesanan == null) {
            return;
        }
        if (pesananAktif != null && pesananAktif.getKodeResi().equalsIgnoreCase(pesanan.getKodeResi())) {
            statusTerakhir = pesanan.getStatusTerkini();
        }
        perbaruiTampilanAktif();
    }

    @Override
    public void onPesananSelesai(PesananLaundry pesanan) {
        if (pesanan == null) {
            return;
        }
        perbaruiTampilanAktif();
        if (pesananAktif != null && pesananAktif.getKodeResi().equalsIgnoreCase(pesanan.getKodeResi())
                && statusTerakhir != StatusCucian.SELESAI) {
            statusTerakhir = StatusCucian.SELESAI;
            if (isShowing()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Cucian Nota " + pesanan.getKodeResi() + " sudah SELESAI!\nSilakan ambil di kasir.",
                    "Cucian Siap Diambil",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
    }

    @Override
    public void onStatusMesinBerubah(int mesinAktif, int kapasitasMesin) {
    }

    // ============================================================
    // HELPER UI
    // ============================================================

    private void aturBoxPengambilan(Color bg, Color border, Color fg, String teks) {
        panelInfoPengambilan.setBackground(bg);
        panelInfoPengambilan.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(border),
            new EmptyBorder(12, 14, 12, 14)
        ));
        lblInfoPengambilan.setForeground(fg);
        lblInfoPengambilan.setText(teks);
        panelInfoPengambilan.setVisible(true);
    }

    private JPanel buatPasanganInfo(String label, JLabel nilai) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel lbl = buatLabelKecil(label);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        nilai.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(2));
        p.add(nilai);
        return p;
    }

    private JLabel buatNilai() {
        JLabel lbl = new JLabel("-");
        lbl.setFont(MainFrame.FONT_BOLD_12);
        lbl.setForeground(MainFrame.WARNA_TEKS_UTAMA);
        return lbl;
    }

    private JLabel buatLabelKecil(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(MainFrame.FONT_REGULAR_12);
        lbl.setForeground(MainFrame.WARNA_TEKS_REDUP);
        return lbl;
    }

    private JTextField buatTextField(int lebar) {
        JTextField field = new JTextField();
        field.setFont(MainFrame.FONT_REGULAR_14);
        field.setPreferredSize(new Dimension(lebar, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.WARNA_BORDER),
            new EmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    private JButton buatTombolTab(String teks, final String targetTab) {
        JButton tombol = new JButton(teks) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(java.awt.Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        tombol.setFont(MainFrame.FONT_BOLD_14);
        tombol.setFocusPainted(false);
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombol.setBorder(new EmptyBorder(12, 20, 12, 20));
        tombol.setContentAreaFilled(false);
        tombol.setOpaque(false);
        tombol.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tampilkanTab(targetTab);
            }
        });
        return tombol;
    }

    private void aturGayaTab(JButton tombol, boolean aktif) {
        if (aktif) {
            tombol.setBackground(new Color(21, 128, 61));
            tombol.setForeground(Color.WHITE);
            tombol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, new Color(34, 197, 94)),
                new EmptyBorder(12, 20, 9, 20)
            ));
        } else {
            tombol.setBackground(MainFrame.WARNA_PUTIH);
            tombol.setForeground(MainFrame.WARNA_TEKS_REDUP);
            tombol.setBorder(new EmptyBorder(12, 20, 12, 20));
        }
    }
}
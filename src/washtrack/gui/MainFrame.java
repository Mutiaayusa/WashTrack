package washtrack.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import washtrack.model.ManajerPesanan;
import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;
import washtrack.model.User;
import washtrack.service.ProgressListener;
import washtrack.worker.MesinLaundryPool;

public final class MainFrame extends JFrame implements ProgressListener {
    private static final long serialVersionUID = 1L;

    static final Color WARNA_BG_UTAMA = new Color(243, 246, 250);
    static final Color WARNA_PUTIH = Color.WHITE;
    static final Color WARNA_BORDER = new Color(220, 227, 236);
    static final Color WARNA_BIRU_UTAMA = new Color(37, 99, 235);
    static final Color WARNA_BIRU_HOVER = new Color(29, 78, 216);
    static final Color WARNA_HIJAU_UTAMA = new Color(22, 163, 74);
    static final Color WARNA_HIJAU_HOVER = new Color(21, 128, 61);
    static final Color WARNA_TAB_AKTIF = new Color(30, 64, 175);
    static final Color WARNA_TEKS_UTAMA = new Color(30, 41, 59);
    static final Color WARNA_TEKS_REDUP = new Color(100, 116, 139);
    static final Color WARNA_ABU_MUDA = new Color(241, 245, 249);
    static final Color WARNA_TRACK_PROGRESS = new Color(226, 232, 240);

    static final Font FONT_JUDUL_APP = new Font("Segoe UI", Font.BOLD, 20);
    static final Font FONT_JUDUL_KARTU = new Font("Segoe UI", Font.BOLD, 16);
    static final Font FONT_BOLD_14 = new Font("Segoe UI", Font.BOLD, 14);
    static final Font FONT_REGULAR_14 = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font FONT_REGULAR_13 = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FONT_BOLD_12 = new Font("Segoe UI", Font.BOLD, 12);
    static final Font FONT_REGULAR_12 = new Font("Segoe UI", Font.PLAIN, 12);

    private static final String VIEW_LOGIN = "VIEW_LOGIN";
    private static final String VIEW_ADMIN = "VIEW_ADMIN";
    private static final String VIEW_PELANGGAN = "VIEW_PELANGGAN";

    private static final String HALAMAN_KASIR = "KASIR";
    private static final String HALAMAN_MONITORING = "MONITORING";
    private static final String HALAMAN_RIWAYAT = "RIWAYAT";
    private static final String HALAMAN_PELANGGAN = "DATA_PELANGGAN";

    private final transient ManajerPesanan manajerPesanan;
    private final transient MesinLaundryPool mesinPool;

    private final CardLayout rootLayout;
    private final JPanel panelRoot;

    private final PanelLogin panelLogin;
    private final PanelPelanggan panelPelanggan;

    private final CardLayout cardLayout;
    private final JPanel panelKonten;

    private final PanelKasir panelKasir;
    private final PanelMonitoring panelMonitoring;
    private final PanelRiwayat panelRiwayat;
    private final PanelDataPelanggan panelDataPelanggan;
    private transient User penggunaAktif;

    private final JButton btnTabKasir;
    private final JButton btnTabMonitoring;
    private final JButton btnTabRiwayat;
    private final JButton btnTabPelanggan;
    private final JLabel lblInfoHeaderKanan;

    private String halamanAktif = HALAMAN_KASIR;

    public MainFrame() {
        this.manajerPesanan = new ManajerPesanan();
        this.mesinPool = new MesinLaundryPool(manajerPesanan.isTerhubungDatabase());

        setTitle("WashTrack - Sistem Informasi Laundry");
        setSize(1160, 720);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(WARNA_BG_UTAMA);
        setLayout(new BorderLayout());

        this.panelLogin = new PanelLogin(this, manajerPesanan);
        this.panelPelanggan = new PanelPelanggan(this, manajerPesanan, mesinPool);

        this.panelKasir = new PanelKasir(this, manajerPesanan, mesinPool);
        this.panelMonitoring = new PanelMonitoring(manajerPesanan, mesinPool);
        this.panelRiwayat = new PanelRiwayat(this, manajerPesanan);
        this.panelDataPelanggan = new PanelDataPelanggan(manajerPesanan);

        mesinPool.tambahListener(this);
        mesinPool.tambahListener(panelKasir);
        mesinPool.tambahListener(panelMonitoring);
        mesinPool.tambahListener(panelRiwayat);
        mesinPool.tambahListener(panelPelanggan);

        // ============================================================
        // 1. INTERFACE KASIR / ADMIN
        // ============================================================
        JPanel viewAdmin = new JPanel(new BorderLayout());
        viewAdmin.setBackground(WARNA_BG_UTAMA);

        JPanel panelAtasAdmin = new JPanel();
        panelAtasAdmin.setLayout(new BoxLayout(panelAtasAdmin, BoxLayout.Y_AXIS));
        panelAtasAdmin.setBackground(WARNA_PUTIH);

        JPanel panelJudulAdmin = new JPanel(new BorderLayout());
        panelJudulAdmin.setBackground(WARNA_PUTIH);
        panelJudulAdmin.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, WARNA_BORDER));

        JPanel judulKiriAdmin = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        judulKiriAdmin.setBackground(WARNA_PUTIH);
        judulKiriAdmin.add(Box.createHorizontalStrut(4));
        judulKiriAdmin.add(new JLabel(buatIkonMesinCuci()));

        JLabel lblJudulApp = new JLabel("WashTrack  |  Admin");
        lblJudulApp.setFont(FONT_JUDUL_APP);
        lblJudulApp.setForeground(WARNA_TEKS_UTAMA);
        judulKiriAdmin.add(lblJudulApp);
        judulKiriAdmin.add(buatBadgeStatusDb());

        JPanel judulKananAdmin = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        judulKananAdmin.setBackground(WARNA_PUTIH);

        JButton btnKePelanggan = buatTombolHijau("Mode Pelanggan");
        btnKePelanggan.setFont(FONT_BOLD_12);
        btnKePelanggan.setBorder(new EmptyBorder(8, 14, 8, 14));
        btnKePelanggan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                masukSebagaiPelanggan("");
            }
        });

        JButton btnLogoutAdmin = buatTombolKeluar("Keluar");
        btnLogoutAdmin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                kembaliKeLogin(null);
            }
        });
        judulKananAdmin.add(btnKePelanggan);
        judulKananAdmin.add(btnLogoutAdmin);

        panelJudulAdmin.add(judulKiriAdmin, BorderLayout.WEST);
        panelJudulAdmin.add(judulKananAdmin, BorderLayout.EAST);

        JPanel panelNav = new JPanel(new BorderLayout());
        panelNav.setBackground(WARNA_PUTIH);
        panelNav.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, WARNA_BORDER));

        JPanel panelTabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTabs.setBackground(WARNA_PUTIH);
        panelTabs.setBorder(new EmptyBorder(0, 16, 0, 0));

        btnTabKasir = buatTombolTab("Kasir", HALAMAN_KASIR, "kasir");
        btnTabMonitoring = buatTombolTab("Mesin & Antrean", HALAMAN_MONITORING, "mesin");
        btnTabPelanggan = buatTombolTab("Pelanggan", HALAMAN_PELANGGAN, "pelanggan");
        btnTabRiwayat = buatTombolTab("Riwayat", HALAMAN_RIWAYAT, "riwayat");

        panelTabs.add(btnTabKasir);
        panelTabs.add(btnTabMonitoring);
        panelTabs.add(btnTabPelanggan);
        panelTabs.add(btnTabRiwayat);

        JPanel panelInfoKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 8));
        panelInfoKanan.setBackground(WARNA_PUTIH);

        lblInfoHeaderKanan = buatBadge(
            teksInfoHeader(0, mesinPool.getKapasitasMesin()),
            WARNA_ABU_MUDA,
            WARNA_TEKS_UTAMA,
            WARNA_BORDER
        );
        lblInfoHeaderKanan.setFont(FONT_REGULAR_13);
        panelInfoKanan.add(lblInfoHeaderKanan);

        panelNav.add(panelTabs, BorderLayout.WEST);
        panelNav.add(panelInfoKanan, BorderLayout.EAST);

        panelAtasAdmin.add(panelJudulAdmin);
        panelAtasAdmin.add(panelNav);

        cardLayout = new CardLayout();
        panelKonten = new JPanel(cardLayout);
        panelKonten.setBackground(WARNA_BG_UTAMA);
        panelKonten.add(panelKasir, HALAMAN_KASIR);
        panelKonten.add(panelMonitoring, HALAMAN_MONITORING);
        panelKonten.add(panelDataPelanggan, HALAMAN_PELANGGAN);
        panelKonten.add(panelRiwayat, HALAMAN_RIWAYAT);

        viewAdmin.add(panelAtasAdmin, BorderLayout.NORTH);
        viewAdmin.add(panelKonten, BorderLayout.CENTER);

        // ============================================================
        // 2. INTERFACE PELANGGAN (PENGGUNA)
        // ============================================================
        JPanel viewPelanggan = new JPanel(new BorderLayout());
        viewPelanggan.setBackground(WARNA_BG_UTAMA);

        JPanel panelJudulPelanggan = new JPanel(new BorderLayout());
        panelJudulPelanggan.setBackground(WARNA_PUTIH);
        panelJudulPelanggan.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, WARNA_BORDER));

        JPanel kiriPelanggan = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        kiriPelanggan.setBackground(WARNA_PUTIH);
        kiriPelanggan.add(Box.createHorizontalStrut(4));
        kiriPelanggan.add(new JLabel(buatIkonMesinCuci()));

        JLabel lblJudulPelanggan = new JLabel("WashTrack  |  Pelanggan");
        lblJudulPelanggan.setFont(FONT_JUDUL_APP);
        lblJudulPelanggan.setForeground(WARNA_TEKS_UTAMA);
        kiriPelanggan.add(lblJudulPelanggan);

        JPanel kananPelanggan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        kananPelanggan.setBackground(WARNA_PUTIH);
        JButton btnKeAdmin = buatTombolBiru("Login Admin");
        btnKeAdmin.setFont(FONT_BOLD_12);
        btnKeAdmin.setBorder(new EmptyBorder(8, 14, 8, 14));
        btnKeAdmin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                kembaliKeLogin(null);
            }
        });
        kananPelanggan.add(btnKeAdmin);

        panelJudulPelanggan.add(kiriPelanggan, BorderLayout.WEST);
        panelJudulPelanggan.add(kananPelanggan, BorderLayout.EAST);

        viewPelanggan.add(panelJudulPelanggan, BorderLayout.NORTH);
        viewPelanggan.add(panelPelanggan, BorderLayout.CENTER);

        // ============================================================
        // ROOT CARD LAYOUT (LOGIN <-> ADMIN <-> PELANGGAN)
        // ============================================================
        rootLayout = new CardLayout();
        panelRoot = new JPanel(rootLayout);
        panelRoot.add(panelLogin, VIEW_LOGIN);
        panelRoot.add(viewAdmin, VIEW_ADMIN);
        panelRoot.add(viewPelanggan, VIEW_PELANGGAN);

        add(panelRoot, BorderLayout.CENTER);

        tampilkanHalaman(HALAMAN_KASIR);
        rootLayout.show(panelRoot, VIEW_LOGIN);

        // Lanjutkan otomatis hanya pesanan yang SUDAH DIBAYAR dan boleh diproses mesin
        ArrayList<PesananLaundry> pesananAktifDb = manajerPesanan.getSemuaDiprosesDanWaitingList();
        for (int i = 0; i < pesananAktifDb.size(); i++) {
            PesananLaundry p = pesananAktifDb.get(i);
            if (p.bolehDiprosesMesin()) {
                mesinPool.tambahKeAntrean(p);
            }
        }

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                mesinPool.matikanMesin();
            }
        });
    }

    private JLabel buatBadgeStatusDb() {
        return manajerPesanan.isTerhubungDatabase()
            ? buatBadge("MySQL: Terhubung", new Color(220, 252, 231), new Color(21, 128, 61), new Color(134, 239, 172))
            : buatBadge("MySQL: Offline", new Color(255, 237, 213), new Color(194, 65, 12), new Color(253, 186, 116));
    }

    private String teksInfoHeader(int mesinAktif, int kapasitas) {
        String peran = (penggunaAktif != null) ? penggunaAktif.getPeran() : "Admin";
        return peran + "   |   Mesin aktif: " + mesinAktif + "/" + kapasitas;
    }

    /** Masuk sebagai pengguna (polimorfisme: hanya yang boleh mengelola transaksi bisa masuk). */
    public void masukSebagaiAdmin(User pengguna) {
        if (pengguna == null || !pengguna.bolehKelolaTransaksi()) {
            return;
        }
        this.penggunaAktif = pengguna;
        lblInfoHeaderKanan.setText(teksInfoHeader(mesinPool.getMesinAktif(), mesinPool.getKapasitasMesin()));
        rootLayout.show(panelRoot, VIEW_ADMIN);
        tampilkanHalaman(HALAMAN_KASIR);
    }

    public void masukSebagaiPelanggan(String nomorNotaAwal) {
        panelPelanggan.bukaDenganNomorNota(nomorNotaAwal);
        rootLayout.show(panelRoot, VIEW_PELANGGAN);
    }

    public void kembaliKeLogin(String nomorNotaPrefill) {
        rootLayout.show(panelRoot, VIEW_LOGIN);
    }

    public void tampilkanHalaman(String namaHalaman) {
        this.halamanAktif = namaHalaman;
        cardLayout.show(panelKonten, namaHalaman);
        perbaruiGayaTab();

        if (HALAMAN_KASIR.equals(namaHalaman)) {
            panelKasir.perbaruiTabelAntrean();
        } else if (HALAMAN_MONITORING.equals(namaHalaman)) {
            panelMonitoring.muatUlangDaftar();
        } else if (HALAMAN_PELANGGAN.equals(namaHalaman)) {
            panelDataPelanggan.perbaruiData();
        } else if (HALAMAN_RIWAYAT.equals(namaHalaman)) {
            panelRiwayat.perbaruiData();
        }
    }

    public void tampilkanMonitoring() {
        tampilkanHalaman(HALAMAN_MONITORING);
    }

    public void perbaruiSemuaPanel() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    perbaruiSemuaPanel();
                }
            });
            return;
        }
        panelKasir.perbaruiTabelAntrean();
        panelMonitoring.muatUlangDaftar();
        panelDataPelanggan.perbaruiData();
        panelRiwayat.perbaruiData();
        panelPelanggan.perbaruiTampilanAktif();
    }

    private JButton buatTombolTab(String teks, final String targetHalaman, String namaIkon) {
        final JButton tombol = new JButton(teks) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        tombol.setFont(FONT_BOLD_14);
        tombol.putClientProperty("ikon", namaIkon);
        tombol.setIcon(ikon(namaIkon, 20));
        tombol.setIconTextGap(8);
        tombol.setFocusPainted(false);
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombol.setBorder(new EmptyBorder(12, 20, 12, 20));
        tombol.setContentAreaFilled(false);
        tombol.setOpaque(false);

        tombol.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tampilkanHalaman(targetHalaman);
            }
        });

        tombol.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!targetHalaman.equals(halamanAktif)) {
                    tombol.setBackground(WARNA_ABU_MUDA);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!targetHalaman.equals(halamanAktif)) {
                    tombol.setBackground(WARNA_PUTIH);
                }
            }
        });

        return tombol;
    }

    private void perbaruiGayaTab() {
        aturStatusTab(btnTabKasir, HALAMAN_KASIR.equals(halamanAktif));
        aturStatusTab(btnTabMonitoring, HALAMAN_MONITORING.equals(halamanAktif));
        aturStatusTab(btnTabPelanggan, HALAMAN_PELANGGAN.equals(halamanAktif));
        aturStatusTab(btnTabRiwayat, HALAMAN_RIWAYAT.equals(halamanAktif));
    }

    private void aturStatusTab(JButton tombol, boolean aktif) {
        String namaIkon = String.valueOf(tombol.getClientProperty("ikon"));
        tombol.setIcon(aktif ? ikonPutih(namaIkon, 20) : ikon(namaIkon, 20));
        if (aktif) {
            tombol.setBackground(WARNA_TAB_AKTIF);
            tombol.setForeground(Color.WHITE);
            tombol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, WARNA_BIRU_UTAMA),
                new EmptyBorder(12, 20, 9, 20)
            ));
        } else {
            tombol.setBackground(WARNA_PUTIH);
            tombol.setForeground(WARNA_TEKS_REDUP);
            tombol.setBorder(new EmptyBorder(12, 20, 12, 20));
        }
    }

    @Override
    public void onProgressUpdate(PesananLaundry pesanan) {
    }

    @Override
    public void onPesananSelesai(PesananLaundry pesanan) {
    }

    @Override
    public void onStatusMesinBerubah(int mesinAktif, int kapasitasMesin) {
        lblInfoHeaderKanan.setText(teksInfoHeader(mesinAktif, kapasitasMesin));
    }

    static void rapikanTabelModern(JTable tabel) {
        tabel.setFont(FONT_REGULAR_13);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(WARNA_BORDER);
        tabel.setSelectionBackground(new Color(239, 246, 255));
        tabel.setSelectionForeground(WARNA_TEKS_UTAMA);
        tabel.setIntercellSpacing(new Dimension(0, 1));

        DefaultTableCellRenderer cellPad = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
                );
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                return lbl;
            }
        };
        tabel.setDefaultRenderer(Object.class, cellPad);

        JTableHeader header = tabel.getTableHeader();
        header.setFont(FONT_BOLD_12);
        header.setBackground(WARNA_ABU_MUDA);
        header.setForeground(WARNA_TEKS_UTAMA);
        header.setPreferredSize(new Dimension(100, 38));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
                );
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setFont(FONT_BOLD_12);
                lbl.setBackground(WARNA_ABU_MUDA);
                lbl.setForeground(WARNA_TEKS_UTAMA);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, WARNA_BORDER),
                    new EmptyBorder(0, 12, 0, 12)
                ));
                return lbl;
            }
        });
    }

    static JPanel buatPanelKartu() {
        JPanel kartu = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(WARNA_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        kartu.setOpaque(false);
        kartu.setBackground(WARNA_PUTIH);
        return kartu;
    }

    static JButton buatTombolBiru(String teks) {
        return buatTombolWarna(teks, WARNA_BIRU_UTAMA, WARNA_BIRU_HOVER, Color.WHITE);
    }

    static JButton buatTombolHijau(String teks) {
        return buatTombolWarna(teks, WARNA_HIJAU_UTAMA, WARNA_HIJAU_HOVER, Color.WHITE);
    }

    static JButton buatTombolKeluar(String teks) {
        JButton btn = buatTombolWarna(teks, new Color(254, 226, 226), new Color(254, 202, 202), new Color(185, 28, 28));
        btn.setFont(FONT_BOLD_12);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    private static JButton buatTombolWarna(String teks, final Color bgNormal, final Color bgHover, Color fg) {
        final JButton tombol = new JButton(teks) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tombol.setFont(FONT_BOLD_14);
        tombol.setForeground(fg);
        tombol.setBackground(bgNormal);
        tombol.setOpaque(false);
        tombol.setContentAreaFilled(false);
        tombol.setBorderPainted(false);
        tombol.setFocusPainted(false);
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombol.setBorder(new EmptyBorder(10, 18, 10, 18));

        tombol.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                tombol.setBackground(bgHover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                tombol.setBackground(bgNormal);
            }
        });
        return tombol;
    }

    static JLabel buatBadge(String teks, Color bg, Color fg, final Color borderColor) {
        JLabel badge = new JLabel(teks) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                if (borderColor != null) {
                    g2.setColor(borderColor);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setBackground(bg);
        badge.setForeground(fg);
        badge.setFont(FONT_BOLD_12);
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));
        return badge;
    }

    static JProgressBar buatProgressBarModern() {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(0);
        bar.setStringPainted(false);
        bar.setBorderPainted(false);
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(200, 10));
        bar.setUI(new BasicProgressBarUI() {
            @Override
            protected void paintDeterminate(Graphics g, javax.swing.JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth();
                int h = c.getHeight();
                g2.setColor(WARNA_TRACK_PROGRESS);
                g2.fillRoundRect(0, 0, w, h, h, h);

                int fillW = (int) Math.round((progressBar.getValue() / 100.0) * w);
                if (fillW > 0) {
                    g2.setColor(WARNA_BIRU_UTAMA);
                    g2.fillRoundRect(0, 0, Math.max(h, fillW), h, h, h);
                }
                g2.dispose();
            }
        });
        return bar;
    }

    static Color warnaBgStatus(StatusCucian status) {
        if (status == null) {
            return WARNA_ABU_MUDA;
        }
        switch (status) {
            case MENUNGGU_PEMBAYARAN:
                return new Color(254, 243, 199);
            case DITERIMA:
                return new Color(224, 242, 254);
            case DIBATALKAN:
                return new Color(254, 226, 226);
            case ANTRE_MESIN:
                return new Color(255, 237, 213);
            case DICUCI:
                return new Color(219, 234, 254);
            case DIKERINGKAN:
                return new Color(254, 243, 199);
            case DISETRIKA:
                return new Color(237, 233, 254);
            case SELESAI:
                return new Color(220, 252, 231);
            case DIAMBIL:
                return new Color(209, 250, 229);
            default:
                return WARNA_ABU_MUDA;
        }
    }

    static Color warnaTeksStatus(StatusCucian status) {
        if (status == null) {
            return WARNA_TEKS_UTAMA;
        }
        switch (status) {
            case MENUNGGU_PEMBAYARAN:
                return new Color(180, 83, 9);
            case DITERIMA:
                return new Color(3, 105, 161);
            case DIBATALKAN:
                return new Color(185, 28, 28);
            case ANTRE_MESIN:
                return new Color(194, 65, 12);
            case DICUCI:
                return new Color(29, 78, 216);
            case DIKERINGKAN:
                return new Color(180, 83, 9);
            case DISETRIKA:
                return new Color(109, 40, 217);
            case SELESAI:
                return new Color(21, 128, 61);
            case DIAMBIL:
                return new Color(4, 120, 87);
            default:
                return WARNA_TEKS_UTAMA;
        }
    }

    static Color warnaBorderStatus(StatusCucian status) {
        if (status == null) {
            return WARNA_BORDER;
        }
        switch (status) {
            case MENUNGGU_PEMBAYARAN:
                return new Color(252, 211, 77);
            case DITERIMA:
                return new Color(125, 211, 252);
            case DIBATALKAN:
                return new Color(252, 165, 165);
            case ANTRE_MESIN:
                return new Color(253, 186, 116);
            case DICUCI:
                return new Color(147, 197, 253);
            case DIKERINGKAN:
                return new Color(252, 211, 77);
            case DISETRIKA:
                return new Color(196, 181, 253);
            case SELESAI:
                return new Color(134, 239, 172);
            case DIAMBIL:
                return new Color(110, 231, 183);
            default:
                return WARNA_BORDER;
        }
    }

    /** Memuat ikon PNG dari folder assets/icons (ikut di classpath), diperkecil halus. */
    static Icon ikon(String nama, int ukuran) {
        try {
            java.net.URL url = MainFrame.class.getResource("/assets/icons/" + nama + ".png");
            if (url != null) {
                java.awt.Image img = javax.imageio.ImageIO.read(url)
                    .getScaledInstance(ukuran, ukuran, java.awt.Image.SCALE_SMOOTH);
                return new javax.swing.ImageIcon(img);
            }
        } catch (java.io.IOException e) {
            System.err.println("[WashTrack] Ikon " + nama + " gagal dimuat: " + e.getMessage());
        }
        return new javax.swing.ImageIcon(new java.awt.image.BufferedImage(
            ukuran, ukuran, java.awt.image.BufferedImage.TYPE_INT_ARGB));
    }

    /** Versi putih dari ikon (untuk tab yang sedang aktif / latar biru tua). */
    static Icon ikonPutih(String nama, int ukuran) {
        try {
            java.net.URL url = MainFrame.class.getResource("/assets/icons/" + nama + ".png");
            if (url != null) {
                java.awt.image.BufferedImage src = javax.imageio.ImageIO.read(url);
                java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(
                    src.getWidth(), src.getHeight(), java.awt.image.BufferedImage.TYPE_INT_ARGB);
                for (int y = 0; y < src.getHeight(); y++) {
                    for (int x = 0; x < src.getWidth(); x++) {
                        int alpha = (src.getRGB(x, y) >>> 24) & 0xFF;
                        out.setRGB(x, y, (alpha << 24) | 0xFFFFFF);
                    }
                }
                return new javax.swing.ImageIcon(out.getScaledInstance(
                    ukuran, ukuran, java.awt.Image.SCALE_SMOOTH));
            }
        } catch (java.io.IOException e) {
            System.err.println("[WashTrack] Ikon " + nama + " gagal dimuat: " + e.getMessage());
        }
        return ikon(nama, ukuran);
    }

    static Icon buatIkonMesinCuci() {
        return ikon("logo", 30);
    }
}
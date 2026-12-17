package washtrack.gui;

import javax.swing.JFrame;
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
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicProgressBarUI;
import washtrack.model.ManajerPesanan;
import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;
import washtrack.service.ProgressListener;
import washtrack.worker.MesinLaundryPool;

public class MainFrame extends JFrame implements ProgressListener {
    // Jendela utama aplikasi WashTrack
    static final Color WARNA_BG_UTAMA = new Color(243, 246, 250);
    static final Color WARNA_PUTIH = Color.WHITE;
    static final Color WARNA_BORDER = new Color(220, 227, 236);
    static final Color WARNA_BIRU_UTAMA = new Color(37, 99, 235);
    static final Color WARNA_BIRU_HOVER = new Color(29, 78, 216);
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

    private static final String HALAMAN_KASIR = "KASIR";
    private static final String HALAMAN_MONITORING = "MONITORING";
    private static final String HALAMAN_LACAK = "LACAK";
    private static final String HALAMAN_RIWAYAT = "RIWAYAT";

    private final ManajerPesanan manajerPesanan;
    private final MesinLaundryPool mesinPool;

    private final CardLayout cardLayout;
    private final JPanel panelKonten;

    private final PanelKasir panelKasir;
    private final PanelMonitoring panelMonitoring;
    private final PanelLacak panelLacak;
    private final PanelRiwayat panelRiwayat;

    private final JButton btnTabKasir;
    private final JButton btnTabMonitoring;
    private final JButton btnTabLacak;
    private final JButton btnTabRiwayat;
    private final JLabel lblInfoHeaderKanan;

    private String halamanAktif = HALAMAN_KASIR;

    public MainFrame() {
        this.manajerPesanan = new ManajerPesanan();
        this.mesinPool = new MesinLaundryPool();

        setTitle("WashTrack - Sistem Informasi Laundry");
        setSize(1120, 700);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(WARNA_BG_UTAMA);
        setLayout(new BorderLayout());

        this.panelKasir = new PanelKasir(this, manajerPesanan, mesinPool);
        this.panelMonitoring = new PanelMonitoring(manajerPesanan, mesinPool);
        this.panelLacak = new PanelLacak(manajerPesanan);
        this.panelRiwayat = new PanelRiwayat(this, manajerPesanan);

        mesinPool.tambahListener(this);
        mesinPool.tambahListener(panelKasir);
        mesinPool.tambahListener(panelMonitoring);
        mesinPool.tambahListener(panelLacak);
        mesinPool.tambahListener(panelRiwayat);

        JPanel panelAtas = new JPanel();
        panelAtas.setLayout(new BoxLayout(panelAtas, BoxLayout.Y_AXIS));
        panelAtas.setBackground(WARNA_PUTIH);

        JPanel panelJudul = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        panelJudul.setBackground(WARNA_PUTIH);
        panelJudul.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, WARNA_BORDER));

        JLabel lblLogo = new JLabel(buatIkonMesinCuci());
        JLabel lblJudulApp = new JLabel("WashTrack - Sistem Informasi Laundry");
        lblJudulApp.setFont(FONT_JUDUL_APP);
        lblJudulApp.setForeground(WARNA_TEKS_UTAMA);

        JLabel lblVersi = buatBadge("v1.0", WARNA_ABU_MUDA, WARNA_TEKS_REDUP, WARNA_BORDER);

        panelJudul.add(Box.createHorizontalStrut(4));
        panelJudul.add(lblLogo);
        panelJudul.add(lblJudulApp);
        panelJudul.add(lblVersi);

        JPanel panelNav = new JPanel(new BorderLayout());
        panelNav.setBackground(WARNA_PUTIH);
        panelNav.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, WARNA_BORDER));

        JPanel panelTabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTabs.setBackground(WARNA_PUTIH);
        panelTabs.setBorder(new EmptyBorder(0, 16, 0, 0));

        btnTabKasir = buatTombolTab("Kasir", HALAMAN_KASIR);
        btnTabMonitoring = buatTombolTab("Monitoring Real-Time", HALAMAN_MONITORING);
        btnTabLacak = buatTombolTab("Lacak Resi", HALAMAN_LACAK);
        btnTabRiwayat = buatTombolTab("Riwayat Selesai", HALAMAN_RIWAYAT);

        panelTabs.add(btnTabKasir);
        panelTabs.add(btnTabMonitoring);
        panelTabs.add(btnTabLacak);
        panelTabs.add(btnTabRiwayat);

        JPanel panelInfoKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 8));
        panelInfoKanan.setBackground(WARNA_PUTIH);

        lblInfoHeaderKanan = buatBadge(
            "Kasir: Admin   |   Mesin Aktif: 0/" + mesinPool.getKapasitasMesin(),
            WARNA_ABU_MUDA,
            WARNA_TEKS_UTAMA,
            WARNA_BORDER
        );
        lblInfoHeaderKanan.setFont(FONT_REGULAR_13);
        panelInfoKanan.add(lblInfoHeaderKanan);

        panelNav.add(panelTabs, BorderLayout.WEST);
        panelNav.add(panelInfoKanan, BorderLayout.EAST);

        panelAtas.add(panelJudul);
        panelAtas.add(panelNav);

        cardLayout = new CardLayout();
        panelKonten = new JPanel(cardLayout);
        panelKonten.setBackground(WARNA_BG_UTAMA);
        panelKonten.add(panelKasir, HALAMAN_KASIR);
        panelKonten.add(panelMonitoring, HALAMAN_MONITORING);
        panelKonten.add(panelLacak, HALAMAN_LACAK);
        panelKonten.add(panelRiwayat, HALAMAN_RIWAYAT);

        add(panelAtas, BorderLayout.NORTH);
        add(panelKonten, BorderLayout.CENTER);

        tampilkanHalaman(HALAMAN_KASIR);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                mesinPool.matikanMesin();
            }
        });
    }

    public void tampilkanHalaman(String namaHalaman) {
        this.halamanAktif = namaHalaman;
        cardLayout.show(panelKonten, namaHalaman);
        perbaruiGayaTab();

        if (HALAMAN_KASIR.equals(namaHalaman)) {
            panelKasir.perbaruiTabelAntrean();
        } else if (HALAMAN_MONITORING.equals(namaHalaman)) {
            panelMonitoring.muatUlangDaftar();
        } else if (HALAMAN_LACAK.equals(namaHalaman)) {
            panelLacak.perbaruiTampilanJikaAda();
        } else if (HALAMAN_RIWAYAT.equals(namaHalaman)) {
            panelRiwayat.perbaruiData();
        }
    }

    public void perbaruiSemuaPanel() {
        panelKasir.perbaruiTabelAntrean();
        panelMonitoring.muatUlangDaftar();
        panelLacak.perbaruiTampilanJikaAda();
        panelRiwayat.perbaruiData();
    }

    private JButton buatTombolTab(String teks, final String targetHalaman) {
        final JButton tombol = new JButton(teks);
        tombol.setFont(FONT_BOLD_14);
        tombol.setFocusPainted(false);
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombol.setBorder(new EmptyBorder(12, 20, 12, 20));
        tombol.setContentAreaFilled(true);
        tombol.setOpaque(true);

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
        aturStatusTab(btnTabLacak, HALAMAN_LACAK.equals(halamanAktif));
        aturStatusTab(btnTabRiwayat, HALAMAN_RIWAYAT.equals(halamanAktif));
    }

    private void aturStatusTab(JButton tombol, boolean aktif) {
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
        lblInfoHeaderKanan.setText("Kasir: Admin   |   Mesin Aktif: " + mesinAktif + "/" + kapasitasMesin);
    }

    static JPanel buatPanelKartu() {
        JPanel kartu = new JPanel() {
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
        final JButton tombol = new JButton(teks) {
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
        tombol.setForeground(Color.WHITE);
        tombol.setBackground(WARNA_BIRU_UTAMA);
        tombol.setOpaque(false);
        tombol.setContentAreaFilled(false);
        tombol.setBorderPainted(false);
        tombol.setFocusPainted(false);
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombol.setBorder(new EmptyBorder(10, 18, 10, 18));

        tombol.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                tombol.setBackground(WARNA_BIRU_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                tombol.setBackground(WARNA_BIRU_UTAMA);
            }
        });
        return tombol;
    }

    static JLabel buatBadge(String teks, Color bg, Color fg, final Color borderColor) {
        JLabel badge = new JLabel(teks) {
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

    private static Icon buatIkonMesinCuci() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(239, 246, 255));
                g2.fillRoundRect(x + 1, y + 1, 24, 26, 6, 6);
                g2.setColor(WARNA_TAB_AKTIF);
                g2.drawRoundRect(x + 1, y + 1, 24, 26, 6, 6);
                g2.drawLine(x + 1, y + 7, x + 25, y + 7);
                g2.fillOval(x + 5, y + 3, 3, 3);
                g2.fillOval(x + 10, y + 3, 3, 3);
                g2.setColor(WARNA_BIRU_UTAMA);
                g2.drawOval(x + 6, y + 10, 14, 14);
                g2.setColor(new Color(147, 197, 253));
                g2.fillOval(x + 8, y + 12, 10, 10);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 26;
            }

            @Override
            public int getIconHeight() {
                return 28;
            }
        };
    }
}
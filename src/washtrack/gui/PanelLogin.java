package washtrack.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import washtrack.model.Admin;
import washtrack.model.ManajerPesanan;

public final class PanelLogin extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient Admin akunAdmin = Admin.bawaan();

    private final MainFrame mainFrame;

    private final JTextField txtUsernameAdmin;
    private final JPasswordField txtPasswordAdmin;

    public PanelLogin(MainFrame mainFrame, ManajerPesanan manajerPesanan) {
        this.mainFrame = mainFrame;

        setBackground(MainFrame.WARNA_BG_UTAMA);
        setLayout(new GridBagLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel wadah = new JPanel();
        wadah.setOpaque(false);
        wadah.setLayout(new BoxLayout(wadah, BoxLayout.Y_AXIS));
        wadah.setPreferredSize(new Dimension(430, 520));
        wadah.setMaximumSize(new Dimension(430, 540));

        // 1. Header Logo + Judul terpusat simetris
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblJudul = new JLabel("WashTrack");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblJudul.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        header.add(new JLabel(MainFrame.ikon("logo", 46)));
        header.add(lblJudul);

        JLabel lblSub = new JLabel("Sistem Informasi Laundry", SwingConstants.CENTER);
        lblSub.setFont(MainFrame.FONT_REGULAR_14);
        lblSub.setForeground(MainFrame.WARNA_TEKS_REDUP);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 2. Satu Kartu Modern Terpusat dengan bayangan halus
        JPanel kartu = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Bayangan lembut
                g2.setColor(new Color(15, 23, 42, 12));
                g2.fillRoundRect(3, 5, getWidth() - 6, getHeight() - 6, 18, 18);
                // Badan kartu
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 6, 16, 16);
                g2.setColor(MainFrame.WARNA_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 4, getHeight() - 6, 16, 16);
                g2.dispose();
            }
        };
        kartu.setOpaque(false);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(new EmptyBorder(28, 30, 30, 34));
        kartu.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.setMaximumSize(new Dimension(430, 420));

        // Bagian Atas Kartu: Akses Cepat Pelanggan (Tanpa Login)
        JButton btnPelanggan = MainFrame.buatTombolHijau("Masuk sebagai Pelanggan");
        btnPelanggan.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnPelanggan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel lblHintPelanggan = new JLabel("Cek nota, bayar, lacak progres & riwayat tanpa login.");
        lblHintPelanggan.setFont(MainFrame.FONT_REGULAR_12);
        lblHintPelanggan.setForeground(MainFrame.WARNA_TEKS_REDUP);
        lblHintPelanggan.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Garis pemisah modern: "atau Login Admin"
        JPanel pemisah = new JPanel(new BorderLayout(10, 0));
        pemisah.setOpaque(false);
        pemisah.setAlignmentX(Component.LEFT_ALIGNMENT);
        pemisah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JSeparator garisKiri = new JSeparator();
        garisKiri.setForeground(MainFrame.WARNA_BORDER);
        JSeparator garisKanan = new JSeparator();
        garisKanan.setForeground(MainFrame.WARNA_BORDER);

        JPanel bungkusKiri = new JPanel(new GridBagLayout());
        bungkusKiri.setOpaque(false);
        GridBagConstraints gGaris = new GridBagConstraints();
        gGaris.fill = GridBagConstraints.HORIZONTAL;
        gGaris.weightx = 1.0;
        bungkusKiri.add(garisKiri, gGaris);

        JPanel bungkusKanan = new JPanel(new GridBagLayout());
        bungkusKanan.setOpaque(false);
        bungkusKanan.add(garisKanan, gGaris);

        JLabel lblAtau = new JLabel("atau Login Admin", SwingConstants.CENTER);
        lblAtau.setFont(MainFrame.FONT_REGULAR_12);
        lblAtau.setForeground(MainFrame.WARNA_TEKS_REDUP);

        pemisah.add(bungkusKiri, BorderLayout.WEST);
        pemisah.add(lblAtau, BorderLayout.CENTER);
        pemisah.add(bungkusKanan, BorderLayout.EAST);
        bungkusKiri.setPreferredSize(new Dimension(105, 16));
        bungkusKanan.setPreferredSize(new Dimension(105, 16));

        // Bagian Bawah Kartu: Login Admin
        txtUsernameAdmin = buatField("");
        txtPasswordAdmin = new JPasswordField();
        txtPasswordAdmin.setFont(MainFrame.FONT_REGULAR_14);
        txtPasswordAdmin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtPasswordAdmin.setPreferredSize(new Dimension(340, 40));
        txtPasswordAdmin.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPasswordAdmin.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.WARNA_BORDER),
            new EmptyBorder(6, 12, 6, 12)
        ));

        JButton btnLoginAdmin = MainFrame.buatTombolBiru("Login Admin");
        btnLoginAdmin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLoginAdmin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        kartu.add(btnPelanggan);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(lblHintPelanggan);
        kartu.add(Box.createVerticalStrut(22));
        kartu.add(pemisah);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(buatLabel("Username"));
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(txtUsernameAdmin);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(buatLabel("Password"));
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(txtPasswordAdmin);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(btnLoginAdmin);

        // 3. Footer status database halus & terpusat
        JLabel lblFooterDb = new JLabel(
            manajerPesanan.isTerhubungDatabase()
                ? "Database MySQL terhubung  \u2022  Akun Admin: admin / admin123"
                : "Mode Offline (MySQL belum aktif)  \u2022  Akun Admin: admin / admin123",
            SwingConstants.CENTER
        );
        lblFooterDb.setFont(MainFrame.FONT_REGULAR_12);
        lblFooterDb.setForeground(
            manajerPesanan.isTerhubungDatabase() ? new Color(21, 128, 61) : MainFrame.WARNA_TEKS_REDUP
        );
        lblFooterDb.setAlignmentX(Component.CENTER_ALIGNMENT);

        wadah.add(header);
        wadah.add(Box.createVerticalStrut(4));
        wadah.add(lblSub);
        wadah.add(Box.createVerticalStrut(24));
        wadah.add(kartu);
        wadah.add(Box.createVerticalStrut(14));
        wadah.add(lblFooterDb);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(wadah, gbc);

        ActionListener aksiAdmin = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesLoginAdmin();
            }
        };
        btnLoginAdmin.addActionListener(aksiAdmin);
        txtPasswordAdmin.addActionListener(aksiAdmin);

        btnPelanggan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainFrame.masukSebagaiPelanggan("");
            }
        });
    }

    private void prosesLoginAdmin() {
        String user = txtUsernameAdmin.getText().trim();
        String pass = new String(txtPasswordAdmin.getPassword());

        if (akunAdmin.autentikasi(user, pass)) {
            txtPasswordAdmin.setText("");
            mainFrame.masukSebagaiAdmin(akunAdmin);
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Username atau password salah.",
                "Login Gagal",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JLabel buatLabel(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(MainFrame.FONT_REGULAR_13);
        lbl.setForeground(MainFrame.WARNA_TEKS_UTAMA);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField buatField(String nilaiAwal) {
        JTextField field = new JTextField(nilaiAwal);
        field.setFont(MainFrame.FONT_REGULAR_14);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setPreferredSize(new Dimension(340, 40));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.WARNA_BORDER),
            new EmptyBorder(6, 12, 6, 12)
        ));
        return field;
    }
}

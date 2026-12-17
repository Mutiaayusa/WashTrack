package washtrack.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import washtrack.model.ManajerPesanan;
import washtrack.model.Pelanggan;
import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;
import washtrack.service.LayananCuciKering;
import washtrack.service.LayananExpress;
import washtrack.service.LayananLaundry;
import washtrack.service.LayananReguler;
import washtrack.service.LayananSetrikaSaja;
import washtrack.service.ProgressListener;
import washtrack.worker.MesinLaundryPool;

public class PanelKasir extends JPanel implements ProgressListener {

    private final MainFrame mainFrame;
    private final ManajerPesanan manajerPesanan;
    private final MesinLaundryPool mesinPool;

    private final JTextField txtNama;
    private final JTextField txtNoHp;
    private final JSpinner spnBerat;
    private final JComboBox<LayananLaundry> cmbLayanan;
    private final JLabel lblTotalBiaya;
    private final JButton btnMulaiProses;

    private final DefaultTableModel modelTabel;
    private final JTable tabelAntrean;
    private final JLabel lblRingkasanKasir;

    public PanelKasir(MainFrame mainFrame, ManajerPesanan manajerPesanan, MesinLaundryPool mesinPool) {
        this.mainFrame = mainFrame;
        this.manajerPesanan = manajerPesanan;
        this.mesinPool = mesinPool;

        setBackground(MainFrame.WARNA_BG_UTAMA);
        setBorder(new EmptyBorder(20, 24, 24, 24));
        setLayout(new GridBagLayout());

        JPanel kartuKiri = MainFrame.buatPanelKartu();
        kartuKiri.setLayout(new BorderLayout());
        kartuKiri.setBorder(new EmptyBorder(20, 22, 22, 22));

        JLabel lblJudulKiri = new JLabel("Input Pesanan Baru");
        lblJudulKiri.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudulKiri.setForeground(MainFrame.WARNA_TEKS_UTAMA);
        lblJudulKiri.setBorder(new EmptyBorder(0, 0, 14, 0));

        JPanel panelForm = new JPanel();
        panelForm.setOpaque(false);
        panelForm.setLayout(new BoxLayout(panelForm, BoxLayout.Y_AXIS));

        txtNama = buatTextField();
        txtNoHp = buatTextField();

        spnBerat = new JSpinner(new SpinnerNumberModel(1.0, 0.5, 50.0, 0.5));
        spnBerat.setFont(MainFrame.FONT_REGULAR_14);
        spnBerat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        spnBerat.setPreferredSize(new Dimension(300, 38));
        spnBerat.setAlignmentX(Component.LEFT_ALIGNMENT);

        LayananLaundry[] daftarPaket = new LayananLaundry[] {
            new LayananReguler(),
            new LayananExpress(),
            new LayananCuciKering(),
            new LayananSetrikaSaja()
        };
        cmbLayanan = new JComboBox<LayananLaundry>(daftarPaket);
        cmbLayanan.setFont(MainFrame.FONT_REGULAR_14);
        cmbLayanan.setBackground(Color.WHITE);
        cmbLayanan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cmbLayanan.setPreferredSize(new Dimension(300, 38));
        cmbLayanan.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelForm.add(buatLabelField("Nama Pelanggan"));
        panelForm.add(Box.createVerticalStrut(6));
        panelForm.add(txtNama);
        panelForm.add(Box.createVerticalStrut(14));

        panelForm.add(buatLabelField("No. HP"));
        panelForm.add(Box.createVerticalStrut(6));
        panelForm.add(txtNoHp);
        panelForm.add(Box.createVerticalStrut(14));

        panelForm.add(buatLabelField("Berat Cucian (kg)"));
        panelForm.add(Box.createVerticalStrut(6));
        panelForm.add(spnBerat);
        panelForm.add(Box.createVerticalStrut(14));

        panelForm.add(buatLabelField("Paket Layanan"));
        panelForm.add(Box.createVerticalStrut(6));
        panelForm.add(cmbLayanan);
        panelForm.add(Box.createVerticalStrut(18));

        JPanel kotakTotal = new JPanel(new BorderLayout());
        kotakTotal.setBackground(new Color(239, 246, 255));
        kotakTotal.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(30, 64, 175), 1),
            new EmptyBorder(14, 16, 14, 16)
        ));
        kotakTotal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        kotakTotal.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblTotalBiaya = new JLabel("Total Biaya: Rp 7.000", SwingConstants.CENTER);
        lblTotalBiaya.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotalBiaya.setForeground(MainFrame.WARNA_TEKS_UTAMA);
        kotakTotal.add(lblTotalBiaya, BorderLayout.CENTER);

        panelForm.add(kotakTotal);
        panelForm.add(Box.createVerticalStrut(14));

        btnMulaiProses = MainFrame.buatTombolBiru("Mulai Proses  ->");
        btnMulaiProses.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnMulaiProses.setPreferredSize(new Dimension(300, 44));
        btnMulaiProses.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelForm.add(btnMulaiProses);

        kartuKiri.add(lblJudulKiri, BorderLayout.NORTH);
        kartuKiri.add(panelForm, BorderLayout.CENTER);

        JPanel kartuKanan = MainFrame.buatPanelKartu();
        kartuKanan.setLayout(new BorderLayout(0, 14));
        kartuKanan.setBorder(new EmptyBorder(20, 22, 20, 22));

        JLabel lblJudulKanan = new JLabel("Pesanan Masuk Hari Ini (Antrean)");
        lblJudulKanan.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudulKanan.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        String[] kolom = { "No. Resi", "Nama", "Paket", "Status" };
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelAntrean = new JTable(modelTabel);
        tabelAntrean.setFont(MainFrame.FONT_REGULAR_13);
        tabelAntrean.setRowHeight(42);
        tabelAntrean.setShowVerticalLines(false);
        tabelAntrean.setGridColor(MainFrame.WARNA_BORDER);
        tabelAntrean.setSelectionBackground(new Color(239, 246, 255));
        tabelAntrean.setSelectionForeground(MainFrame.WARNA_TEKS_UTAMA);
        tabelAntrean.getTableHeader().setFont(MainFrame.FONT_BOLD_12);
        tabelAntrean.getTableHeader().setBackground(MainFrame.WARNA_ABU_MUDA);
        tabelAntrean.getTableHeader().setForeground(MainFrame.WARNA_TEKS_UTAMA);
        tabelAntrean.getTableHeader().setPreferredSize(new Dimension(100, 36));
        tabelAntrean.getTableHeader().setReorderingAllowed(false);

        tabelAntrean.getColumnModel().getColumn(0).setPreferredWidth(90);
        tabelAntrean.getColumnModel().getColumn(1).setPreferredWidth(140);
        tabelAntrean.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabelAntrean.getColumnModel().getColumn(3).setPreferredWidth(145);

        tabelAntrean.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
                );
                lbl.setFont(MainFrame.FONT_BOLD_12);
                lbl.setForeground(MainFrame.WARNA_TEKS_UTAMA);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                return lbl;
            }
        });

        tabelAntrean.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JPanel pembungkus = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
                pembungkus.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                if (value instanceof StatusCucian) {
                    StatusCucian s = (StatusCucian) value;
                    JLabel badge = MainFrame.buatBadge(
                        s.getLabelStatus(),
                        MainFrame.warnaBgStatus(s),
                        MainFrame.warnaTeksStatus(s),
                        MainFrame.warnaBorderStatus(s)
                    );
                    pembungkus.add(badge);
                }
                return pembungkus;
            }
        });

        JScrollPane scrollTabel = new JScrollPane(tabelAntrean);
        scrollTabel.setBorder(BorderFactory.createLineBorder(MainFrame.WARNA_BORDER));
        scrollTabel.getViewport().setBackground(Color.WHITE);

        JPanel panelBawahKanan = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelBawahKanan.setOpaque(false);
        lblRingkasanKasir = MainFrame.buatBadge(
            "Total Cucian: 0   |   Selesai: 0",
            MainFrame.WARNA_ABU_MUDA,
            MainFrame.WARNA_TEKS_UTAMA,
            MainFrame.WARNA_BORDER
        );
        lblRingkasanKasir.setFont(MainFrame.FONT_REGULAR_13);
        panelBawahKanan.add(lblRingkasanKasir);

        kartuKanan.add(lblJudulKanan, BorderLayout.NORTH);
        kartuKanan.add(scrollTabel, BorderLayout.CENTER);
        kartuKanan.add(panelBawahKanan, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.44;
        gbc.insets = new Insets(0, 0, 0, 12);
        add(kartuKiri, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.56;
        gbc.insets = new Insets(0, 12, 0, 0);
        add(kartuKanan, gbc);

        spnBerat.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                hitungTotalOtomatis();
            }
        });

        cmbLayanan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hitungTotalOtomatis();
            }
        });

        btnMulaiProses.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesPesananBaru();
            }
        });

        hitungTotalOtomatis();
    }

    private JLabel buatLabelField(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(MainFrame.FONT_REGULAR_13);
        lbl.setForeground(MainFrame.WARNA_TEKS_UTAMA);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField buatTextField() {
        JTextField field = new JTextField();
        field.setFont(MainFrame.FONT_REGULAR_14);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setPreferredSize(new Dimension(300, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.WARNA_BORDER),
            new EmptyBorder(6, 10, 6, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private void hitungTotalOtomatis() {
        double berat = ((Number) spnBerat.getValue()).doubleValue();
        LayananLaundry layanan = (LayananLaundry) cmbLayanan.getSelectedItem();
        if (layanan != null) {
            double total = layanan.hitungBiaya(berat);
            lblTotalBiaya.setText("Total Biaya: " + LayananLaundry.formatRupiah(total));
        }
    }

    private void prosesPesananBaru() {
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();
        double berat = ((Number) spnBerat.getValue()).doubleValue();
        LayananLaundry layananTerpilih = (LayananLaundry) cmbLayanan.getSelectedItem();

        if (nama.isEmpty() || noHp.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nama pelanggan dan No. HP tidak boleh kosong!",
                "Validasi Input",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            Pelanggan pelanggan = new Pelanggan(nama, noHp);
            PesananLaundry pesanan = new PesananLaundry(pelanggan, layananTerpilih, berat);

            manajerPesanan.tambahPesanan(pesanan);
            mesinPool.tambahKeAntrean(pesanan);

            txtNama.setText("");
            txtNoHp.setText("");
            spnBerat.setValue(1.0);
            hitungTotalOtomatis();
            txtNama.requestFocus();

            mainFrame.perbaruiSemuaPanel();

            JOptionPane.showMessageDialog(
                this,
                "Pesanan berhasil dibuat dan masuk antrean mesin!\n"
                    + "Kode Resi : " + pesanan.getKodeResi() + "\n"
                    + "Pelanggan : " + pelanggan.getNama() + "\n"
                    + "Paket     : " + layananTerpilih.getNamaLayanan() + "\n"
                    + "Total     : " + LayananLaundry.formatRupiah(pesanan.getTotalBiaya()),
                "Pesanan Diproses",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Input Tidak Valid",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public void perbaruiTabelAntrean() {
        modelTabel.setRowCount(0);
        ArrayList<PesananLaundry> daftarAktif = manajerPesanan.getSemuaAktif();
        for (int i = 0; i < daftarAktif.size(); i++) {
            PesananLaundry p = daftarAktif.get(i);
            modelTabel.addRow(new Object[] {
                p.getKodeResi(),
                p.getPelanggan().getNama(),
                p.getLayanan().getNamaLayanan(),
                p.getStatusTerkini()
            });
        }

        lblRingkasanKasir.setText(
            "Total Cucian: " + manajerPesanan.hitungTotalPesanan()
                + "   |   Selesai: " + manajerPesanan.hitungSelesai()
        );
    }

    @Override
    public void onProgressUpdate(PesananLaundry pesanan) {
        perbaruiTabelAntrean();
    }

    @Override
    public void onPesananSelesai(PesananLaundry pesanan) {
        perbaruiTabelAntrean();
    }

    @Override
    public void onStatusMesinBerubah(int mesinAktif, int kapasitasMesin) {
        perbaruiTabelAntrean();
    }
}

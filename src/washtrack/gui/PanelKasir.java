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
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.GridLayout;
import java.util.concurrent.ExecutionException;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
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

public final class PanelKasir extends JPanel implements ProgressListener {
    private static final long serialVersionUID = 1L;

    private final MainFrame mainFrame;
    private final transient ManajerPesanan manajerPesanan;
    private final transient MesinLaundryPool mesinPool;

    private final JTextField txtNama;
    private final JTextField txtNoHp;
    private final JLabel lblInfoPelanggan;
    private final JSpinner spnBerat;
    private final JComboBox<LayananLaundry> cmbLayanan;
    private final JLabel lblTotalBiaya;
    private final JLabel lblCatatanTarif;
    private final JLabel lblEstimasiPaket;
    private final JButton btnMulaiProses;

    private final JLabel lblStatPendapatan = buatLabelStat();
    private final JLabel lblStatPesanan = buatLabelStat();
    private final JLabel lblStatBelumBayar = buatLabelStat();
    private final JLabel lblStatDiproses = buatLabelStat();

    private final DefaultTableModel modelTabel;
    private final JTable tabelAntrean;
    private final JLabel lblJudulTabel;

    public PanelKasir(MainFrame mainFrame, ManajerPesanan manajerPesanan, MesinLaundryPool mesinPool) {
        this.mainFrame = mainFrame;
        this.manajerPesanan = manajerPesanan;
        this.mesinPool = mesinPool;

        setBackground(MainFrame.WARNA_BG_UTAMA);
        setBorder(new EmptyBorder(18, 24, 20, 24));
        setLayout(new BorderLayout(0, 16));

        // ================= Ringkasan (4 kartu kecil) =================
        JPanel barisStat = new JPanel(new GridLayout(1, 4, 14, 0));
        barisStat.setOpaque(false);
        barisStat.add(buatKartuStat("uang", "Pendapatan (sudah dibayar)", lblStatPendapatan, MainFrame.WARNA_HIJAU_UTAMA));
        barisStat.add(buatKartuStat("pesanan", "Total pesanan", lblStatPesanan, MainFrame.WARNA_BIRU_UTAMA));
        barisStat.add(buatKartuStat("tunggu", "Belum bayar", lblStatBelumBayar, new Color(180, 83, 9)));
        barisStat.add(buatKartuStat("proses", "Sedang diproses / antre", lblStatDiproses, new Color(109, 40, 217)));
        add(barisStat, BorderLayout.NORTH);

        // ================= Kartu form (kiri) =================
        JPanel kartuKiri = MainFrame.buatPanelKartu();
        kartuKiri.setLayout(new BorderLayout());
        kartuKiri.setBorder(new EmptyBorder(16, 20, 16, 20));
        kartuKiri.setPreferredSize(new Dimension(380, 100));

        JLabel lblJudulKiri = new JLabel("Pesanan Baru");
        lblJudulKiri.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudulKiri.setForeground(MainFrame.WARNA_TEKS_UTAMA);
        lblJudulKiri.setBorder(new EmptyBorder(0, 0, 12, 0));

        JPanel panelForm = new JPanel();
        panelForm.setOpaque(false);
        panelForm.setLayout(new BoxLayout(panelForm, BoxLayout.Y_AXIS));

        txtNoHp = buatTextField();
        txtNama = buatTextField();

        lblInfoPelanggan = new JLabel(" ");
        lblInfoPelanggan.setPreferredSize(new Dimension(300, 14));
        lblInfoPelanggan.setFont(MainFrame.FONT_REGULAR_12);
        lblInfoPelanggan.setForeground(MainFrame.WARNA_TEKS_REDUP);
        lblInfoPelanggan.setAlignmentX(Component.LEFT_ALIGNMENT);

        spnBerat = new JSpinner(new SpinnerNumberModel(1.0, 0.5, 50.0, 0.5));
        JSpinner.NumberEditor editorBerat = new JSpinner.NumberEditor(spnBerat, "0.0 'kg'");
        spnBerat.setEditor(editorBerat);
        editorBerat.getTextField().setHorizontalAlignment(SwingConstants.LEFT);
        editorBerat.getTextField().setFont(MainFrame.FONT_REGULAR_14);
        editorBerat.getTextField().setBorder(new EmptyBorder(4, 8, 4, 8));
        spnBerat.setBorder(BorderFactory.createLineBorder(MainFrame.WARNA_BORDER));
        spnBerat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        spnBerat.setPreferredSize(new Dimension(300, 34));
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
        cmbLayanan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbLayanan.setPreferredSize(new Dimension(300, 34));
        cmbLayanan.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbLayanan.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
                if (value instanceof LayananLaundry) {
                    LayananLaundry l = (LayananLaundry) value;
                    lbl.setText(l.getNamaLayanan() + "   \u2022   " + LayananLaundry.formatRupiah(l.getTarifPerKg()) + "/kg");
                }
                lbl.setBorder(new EmptyBorder(5, 8, 5, 8));
                return lbl;
            }
        });

        panelForm.add(buatLabelField("No. HP pelanggan"));
        panelForm.add(Box.createVerticalStrut(3));
        panelForm.add(txtNoHp);
        panelForm.add(Box.createVerticalStrut(3));
        panelForm.add(lblInfoPelanggan);
        panelForm.add(Box.createVerticalStrut(4));

        panelForm.add(buatLabelField("Nama pelanggan"));
        panelForm.add(Box.createVerticalStrut(3));
        panelForm.add(txtNama);
        panelForm.add(Box.createVerticalStrut(7));

        panelForm.add(buatLabelField("Paket layanan"));
        panelForm.add(Box.createVerticalStrut(3));
        panelForm.add(cmbLayanan);
        panelForm.add(Box.createVerticalStrut(7));

        panelForm.add(buatLabelField("Berat cucian"));
        panelForm.add(Box.createVerticalStrut(3));
        panelForm.add(spnBerat);
        panelForm.add(Box.createVerticalStrut(4));

        JPanel kotakTotal = new JPanel();
        kotakTotal.setLayout(new BoxLayout(kotakTotal, BoxLayout.Y_AXIS));
        kotakTotal.setBackground(new Color(239, 246, 255));
        kotakTotal.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(191, 219, 254), 1),
            new EmptyBorder(6, 14, 6, 14)
        ));
        kotakTotal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        kotakTotal.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTotalJudul = new JLabel("Total bayar");
        lblTotalJudul.setFont(MainFrame.FONT_BOLD_12);
        lblTotalJudul.setForeground(MainFrame.WARNA_TEKS_REDUP);

        lblTotalBiaya = new JLabel("Rp 7.000");
        lblTotalBiaya.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalBiaya.setForeground(MainFrame.WARNA_TAB_AKTIF);

        lblCatatanTarif = new JLabel(" ");
        lblCatatanTarif.setFont(MainFrame.FONT_REGULAR_12);
        lblCatatanTarif.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        lblEstimasiPaket = new JLabel(" ");
        lblEstimasiPaket.setFont(MainFrame.FONT_REGULAR_12);
        lblEstimasiPaket.setForeground(MainFrame.WARNA_TEKS_REDUP);

        JPanel barisTotal = new JPanel(new BorderLayout());
        barisTotal.setOpaque(false);
        barisTotal.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisTotal.add(lblTotalJudul, BorderLayout.WEST);
        barisTotal.add(lblTotalBiaya, BorderLayout.EAST);
        kotakTotal.add(barisTotal);
        kotakTotal.add(lblCatatanTarif);
        kotakTotal.add(lblEstimasiPaket);

        btnMulaiProses = MainFrame.buatTombolBiru("Buat Pesanan");
        btnMulaiProses.setPreferredSize(new Dimension(300, 44));

        // Form bisa di-scroll di layar kecil / skala besar; tombol selalu terlihat di bawah
        JScrollPane scrollForm = new JScrollPane(panelForm,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollForm.setBorder(BorderFactory.createEmptyBorder());
        scrollForm.setOpaque(false);
        scrollForm.getViewport().setOpaque(false);
        scrollForm.getVerticalScrollBar().setUnitIncrement(16);

        JPanel panelTombol = new JPanel(new BorderLayout());
        panelTombol.setOpaque(false);
        panelTombol.setBorder(new EmptyBorder(12, 0, 0, 0));
        kotakTotal.setMaximumSize(null);
        panelTombol.add(kotakTotal, BorderLayout.NORTH);
        JPanel barisTombol = new JPanel(new BorderLayout());
        barisTombol.setOpaque(false);
        barisTombol.setBorder(new EmptyBorder(10, 0, 0, 0));
        barisTombol.add(btnMulaiProses, BorderLayout.CENTER);
        panelTombol.add(barisTombol, BorderLayout.CENTER);

        kartuKiri.add(lblJudulKiri, BorderLayout.NORTH);
        kartuKiri.add(scrollForm, BorderLayout.CENTER);
        kartuKiri.add(panelTombol, BorderLayout.SOUTH);

        // ================= Kartu tabel (kanan) =================
        JPanel kartuKanan = MainFrame.buatPanelKartu();
        kartuKanan.setLayout(new BorderLayout(0, 12));
        kartuKanan.setBorder(new EmptyBorder(18, 22, 18, 22));

        lblJudulTabel = new JLabel("Pesanan Aktif");
        lblJudulTabel.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudulTabel.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        String[] kolom = { "No. Nota", "Pelanggan", "Paket", "Total", "Status" };
        modelTabel = new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelAntrean = new JTable(modelTabel);
        MainFrame.rapikanTabelModern(tabelAntrean);
        tabelAntrean.setRowHeight(40);

        int[] lebar = { 75, 130, 160, 95, 120 };
        for (int i = 0; i < lebar.length; i++) {
            tabelAntrean.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        tabelAntrean.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
                );
                lbl.setFont(MainFrame.FONT_BOLD_12);
                lbl.setForeground(MainFrame.WARNA_TAB_AKTIF);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                return lbl;
            }
        });

        tabelAntrean.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JPanel pembungkus = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 9));
                pembungkus.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                if (value instanceof StatusCucian) {
                    StatusCucian st = (StatusCucian) value;
                    pembungkus.add(MainFrame.buatBadge(
                        st.getLabelStatus(),
                        MainFrame.warnaBgStatus(st),
                        MainFrame.warnaTeksStatus(st),
                        MainFrame.warnaBorderStatus(st)
                    ));
                }
                return pembungkus;
            }
        });

        JScrollPane scrollTabel = new JScrollPane(tabelAntrean);
        scrollTabel.setBorder(BorderFactory.createLineBorder(MainFrame.WARNA_BORDER));
        scrollTabel.getViewport().setBackground(Color.WHITE);

        JLabel lblPetunjuk = new JLabel(
            "Setelah dibuat, pelanggan membayar lewat Mode Pelanggan (batas 15 menit). Cucian baru jalan setelah lunas.");
        lblPetunjuk.setFont(MainFrame.FONT_REGULAR_12);
        lblPetunjuk.setForeground(MainFrame.WARNA_TEKS_REDUP);

        kartuKanan.add(lblJudulTabel, BorderLayout.NORTH);
        kartuKanan.add(scrollTabel, BorderLayout.CENTER);
        kartuKanan.add(lblPetunjuk, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new BorderLayout(16, 0));
        tengah.setOpaque(false);
        tengah.add(kartuKiri, BorderLayout.WEST);
        tengah.add(kartuKanan, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        // ================= Event =================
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

        txtNoHp.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                cekPelangganTerdaftar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                cekPelangganTerdaftar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                cekPelangganTerdaftar();
            }
        });

        btnMulaiProses.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesPesananBaru();
            }
        });

        hitungTotalOtomatis();
        perbaruiTabelAntrean();
    }

    private static JLabel buatLabelStat() {
        JLabel lbl = new JLabel("0");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        return lbl;
    }

    private JPanel buatKartuStat(String namaIkon, String judul, JLabel nilai, Color warna) {
        JPanel kartu = MainFrame.buatPanelKartu();
        kartu.setLayout(new BorderLayout(12, 0));
        kartu.setBorder(new EmptyBorder(8, 16, 8, 16));
        JLabel lblIkon = new JLabel(MainFrame.ikon(namaIkon, 32));
        JLabel lbl = new JLabel(judul);
        lbl.setFont(MainFrame.FONT_REGULAR_12);
        lbl.setForeground(MainFrame.WARNA_TEKS_REDUP);
        nilai.setForeground(warna);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(lbl);
        teks.add(Box.createVerticalStrut(2));
        teks.add(nilai);
        kartu.add(lblIkon, BorderLayout.WEST);
        kartu.add(teks, BorderLayout.CENTER);
        return kartu;
    }

    private JLabel buatLabelField(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(MainFrame.FONT_BOLD_12);
        lbl.setForeground(MainFrame.WARNA_TEKS_UTAMA);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField buatTextField() {
        JTextField field = new JTextField();
        field.setFont(MainFrame.FONT_REGULAR_14);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setPreferredSize(new Dimension(300, 34));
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
            lblTotalBiaya.setText(LayananLaundry.formatRupiah(layanan.hitungBiaya(berat)));
            lblCatatanTarif.setText(layanan.getCatatanTarif());
            lblEstimasiPaket.setText(layanan.getRingkasanTahapan()
                + "  (~" + layanan.getEstimasiTotalDetik() + " detik)");
        }
    }

    /** Jika No. HP sudah terdaftar, nama diisi otomatis agar tidak ada pelanggan ganda. */
    private void cekPelangganTerdaftar() {
        Pelanggan lama = manajerPesanan.cariPelangganByNoHp(txtNoHp.getText());
        if (lama != null) {
            txtNama.setText(lama.getNama());
            txtNama.setEditable(false);
            txtNama.setBackground(MainFrame.WARNA_ABU_MUDA);
            lblInfoPelanggan.setText("Pelanggan lama (" + lama.getIdPelanggan() + ") \u2013 data dipakai ulang");
            lblInfoPelanggan.setForeground(MainFrame.WARNA_HIJAU_UTAMA);
        } else {
            if (!txtNama.isEditable()) {
                txtNama.setText("");
            }
            txtNama.setEditable(true);
            txtNama.setBackground(Color.WHITE);
            lblInfoPelanggan.setText(" ");
        }
    }

    private void prosesPesananBaru() {
        final String nama = txtNama.getText().trim();
        final String noHp = txtNoHp.getText().trim();
        final double berat = ((Number) spnBerat.getValue()).doubleValue();
        final LayananLaundry layananTerpilih = (LayananLaundry) cmbLayanan.getSelectedItem();

        if (noHp.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "No. HP dan nama pelanggan wajib diisi.",
                "Data belum lengkap",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!noHp.matches("[0-9+\\-\\s]{8,18}")) {
            JOptionPane.showMessageDialog(
                this,
                "Format No. HP tidak valid. Isi minimal 8 angka, contoh: 081234567890.",
                "No. HP tidak valid",
                JOptionPane.WARNING_MESSAGE
            );
            txtNoHp.requestFocus();
            return;
        }

        // Simpan ke database di thread terpisah supaya layar tidak membeku
        btnMulaiProses.setEnabled(false);
        btnMulaiProses.setText("Menyimpan...");
        new SwingWorker<PesananLaundry, Void>() {
            @Override
            protected PesananLaundry doInBackground() {
                return manajerPesanan.buatPesananBaru(nama, noHp, layananTerpilih, berat);
            }

            @Override
            protected void done() {
                btnMulaiProses.setEnabled(true);
                btnMulaiProses.setText("Buat Pesanan");
                try {
                    tampilkanHasilPesanan(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable sebab = ex.getCause();
                    boolean inputSalah = sebab instanceof IllegalArgumentException;
                    JOptionPane.showMessageDialog(
                        PanelKasir.this,
                        sebab != null ? sebab.getMessage() : "Terjadi kesalahan tak dikenal.",
                        inputSalah ? "Input tidak valid" : "Pesanan gagal disimpan",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void tampilkanHasilPesanan(PesananLaundry pesanan) {
        txtNoHp.setText("");
        txtNama.setText("");
        spnBerat.setValue(1.0);
        hitungTotalOtomatis();
        txtNoHp.requestFocus();
        mainFrame.perbaruiSemuaPanel();

        Object[] opsi = { "Buka Mode Pelanggan", "Tutup" };
        int pilihan = JOptionPane.showOptionDialog(
            this,
            "Pesanan berhasil dibuat.\n\n"
                + "No. Nota     : " + pesanan.getKodeResi() + "\n"
                + "Kode akses   : " + pesanan.getKodeAkses() + "  (berikan ke pelanggan untuk cek riwayat)\n"
                + "Total        : " + LayananLaundry.formatRupiah(pesanan.getTotalBiaya()) + "\n"
                + "Status       : Belum bayar (batas 15 menit)",
            "Pesanan Dibuat",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            opsi,
            opsi[1]
        );
        if (pilihan == JOptionPane.YES_OPTION) {
            mainFrame.masukSebagaiPelanggan(pesanan.getKodeResi());
        }
    }

    public void perbaruiTabelAntrean() {
        ArrayList<PesananLaundry> daftarAktif = manajerPesanan.getSemuaAktif();

        boolean perluBangunUlang = (modelTabel.getRowCount() != daftarAktif.size());
        if (!perluBangunUlang) {
            for (int i = 0; i < daftarAktif.size(); i++) {
                if (!daftarAktif.get(i).getKodeResi().equals(modelTabel.getValueAt(i, 0))) {
                    perluBangunUlang = true;
                    break;
                }
            }
        }

        if (perluBangunUlang) {
            modelTabel.setRowCount(0);
            for (int i = 0; i < daftarAktif.size(); i++) {
                PesananLaundry p = daftarAktif.get(i);
                modelTabel.addRow(new Object[] {
                    p.getKodeResi(),
                    p.getPelanggan().getNama(),
                    p.getLayanan().getNamaLayanan(),
                    LayananLaundry.formatRupiah(p.getTotalBiaya()),
                    p.getStatusTerkini()
                });
            }
        } else {
            for (int i = 0; i < daftarAktif.size(); i++) {
                StatusCucian statusBaru = daftarAktif.get(i).getStatusTerkini();
                if (modelTabel.getValueAt(i, 4) != statusBaru) {
                    modelTabel.setValueAt(statusBaru, i, 4);
                }
            }
        }

        lblJudulTabel.setText("Pesanan Aktif (" + daftarAktif.size() + ")");
        lblStatPendapatan.setText(LayananLaundry.formatRupiah(manajerPesanan.hitungTotalPendapatanSelesai()));
        lblStatPesanan.setText(String.valueOf(manajerPesanan.hitungTotalPesanan()));
        lblStatBelumBayar.setText(String.valueOf(manajerPesanan.hitungMenungguPembayaran()));
        lblStatDiproses.setText(manajerPesanan.hitungSedangDiproses() + " / " + manajerPesanan.hitungAntre());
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

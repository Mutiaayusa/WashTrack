package washtrack.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import washtrack.model.ManajerPesanan;
import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;
import washtrack.service.LayananLaundry;
import washtrack.service.ProgressListener;

public final class PanelRiwayat extends JPanel implements ProgressListener {
    private static final long serialVersionUID = 1L;
    // Panel riwayat pesanan laundry
    private final MainFrame mainFrame;
    private final transient ManajerPesanan manajerPesanan;

    private final JLabel lblTotalSelesai;
    private final JLabel lblMenungguDiambil;
    private final JLabel lblSudahDiambil;
    private final JLabel lblTotalPendapatan;
    private final JLabel lblFooter;
    private final JTextField txtCariRiwayat;

    private final DefaultTableModel modelTabel;
    private final JTable tabelRiwayat;

    public PanelRiwayat(MainFrame mainFrame, ManajerPesanan manajerPesanan) {
        this.mainFrame = mainFrame;
        this.manajerPesanan = manajerPesanan;

        setBackground(MainFrame.WARNA_BG_UTAMA);
        setBorder(new EmptyBorder(20, 24, 24, 24));
        setLayout(new BorderLayout());

        JPanel kartuUtama = MainFrame.buatPanelKartu();
        kartuUtama.setLayout(new BorderLayout(0, 18));
        kartuUtama.setBorder(new EmptyBorder(22, 24, 20, 24));

        JPanel panelAtas = new JPanel();
        panelAtas.setOpaque(false);
        panelAtas.setLayout(new BoxLayout(panelAtas, BoxLayout.Y_AXIS));

        JPanel barisJudul = new JPanel(new BorderLayout(12, 0));
        barisJudul.setOpaque(false);
        barisJudul.setAlignmentX(LEFT_ALIGNMENT);
        barisJudul.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel lblJudul = new JLabel("Riwayat Cucian Selesai");
        lblJudul.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudul.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelCari.setOpaque(false);
        JLabel lblCari = new JLabel("Cari Nota / Nama:");
        lblCari.setFont(MainFrame.FONT_REGULAR_12);
        lblCari.setForeground(MainFrame.WARNA_TEKS_REDUP);

        txtCariRiwayat = new JTextField();
        txtCariRiwayat.setFont(MainFrame.FONT_REGULAR_13);
        txtCariRiwayat.setPreferredSize(new Dimension(210, 34));
        txtCariRiwayat.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.WARNA_BORDER),
            new EmptyBorder(4, 10, 4, 10)
        ));
        txtCariRiwayat.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                perbaruiData();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                perbaruiData();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                perbaruiData();
            }
        });

        panelCari.add(lblCari);
        panelCari.add(txtCariRiwayat);

        barisJudul.add(lblJudul, BorderLayout.WEST);
        barisJudul.add(panelCari, BorderLayout.EAST);

        JPanel gridStatistik = new JPanel(new GridLayout(1, 4, 16, 0));
        gridStatistik.setOpaque(false);
        gridStatistik.setAlignmentX(LEFT_ALIGNMENT);
        gridStatistik.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        lblTotalSelesai = new JLabel("0 Pesanan");
        lblMenungguDiambil = new JLabel("0 Pesanan");
        lblSudahDiambil = new JLabel("0 Pesanan");
        lblTotalPendapatan = new JLabel("Rp 0");

        gridStatistik.add(buatKartuStatistik("Total Selesai", lblTotalSelesai));
        gridStatistik.add(buatKartuStatistik("Menunggu Diambil", lblMenungguDiambil));
        gridStatistik.add(buatKartuStatistik("Sudah Diambil", lblSudahDiambil));
        gridStatistik.add(buatKartuStatistik("Total Pendapatan", lblTotalPendapatan));

        panelAtas.add(barisJudul);
        panelAtas.add(Box.createVerticalStrut(14));
        panelAtas.add(gridStatistik);

        String[] kolom = {
            "No. Resi", "Pelanggan", "Paket", "Berat", "Total Biaya", "Status", "Aksi"
        };
        modelTabel = new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                if (column == 6 && row >= 0 && row < getRowCount()) {
                    Object nilaiStatus = getValueAt(row, 5);
                    return nilaiStatus == StatusCucian.SELESAI;
                }
                return false;
            }
        };

        tabelRiwayat = new JTable(modelTabel);
        MainFrame.rapikanTabelModern(tabelRiwayat);
        tabelRiwayat.setRowHeight(52);

        tabelRiwayat.getColumnModel().getColumn(0).setPreferredWidth(95);
        tabelRiwayat.getColumnModel().getColumn(1).setPreferredWidth(140);
        tabelRiwayat.getColumnModel().getColumn(2).setPreferredWidth(115);
        tabelRiwayat.getColumnModel().getColumn(3).setPreferredWidth(85);
        tabelRiwayat.getColumnModel().getColumn(4).setPreferredWidth(115);
        tabelRiwayat.getColumnModel().getColumn(5).setPreferredWidth(135);
        tabelRiwayat.getColumnModel().getColumn(6).setPreferredWidth(175);

        tabelRiwayat.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
                );
                lbl.setFont(MainFrame.FONT_BOLD_14);
                lbl.setForeground(MainFrame.WARNA_TAB_AKTIF);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 10));
                return lbl;
            }
        });

        tabelRiwayat.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JPanel pembungkus = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 12));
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

        tabelRiwayat.getColumnModel().getColumn(6).setCellRenderer(new AksiCellRenderer());
        tabelRiwayat.getColumnModel().getColumn(6).setCellEditor(new AksiCellEditor());

        JScrollPane scrollTabel = new JScrollPane(tabelRiwayat);
        scrollTabel.setBorder(BorderFactory.createLineBorder(MainFrame.WARNA_BORDER));
        scrollTabel.getViewport().setBackground(Color.WHITE);

        lblFooter = new JLabel("Menampilkan 0 pesanan selesai  |  Semua data diperbarui secara real-time");
        lblFooter.setFont(MainFrame.FONT_REGULAR_12);
        lblFooter.setForeground(MainFrame.WARNA_TEKS_REDUP);

        kartuUtama.add(panelAtas, BorderLayout.NORTH);
        kartuUtama.add(scrollTabel, BorderLayout.CENTER);
        kartuUtama.add(lblFooter, BorderLayout.SOUTH);

        add(kartuUtama, BorderLayout.CENTER);
    }

    private JPanel buatKartuStatistik(String judul, JLabel labelAngka) {
        JPanel kotak = new JPanel();
        kotak.setLayout(new BoxLayout(kotak, BoxLayout.Y_AXIS));
        kotak.setBackground(new Color(248, 250, 252));
        kotak.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.WARNA_BORDER),
            new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(MainFrame.FONT_REGULAR_13);
        lblJudul.setForeground(MainFrame.WARNA_TEKS_REDUP);

        labelAngka.setFont(new Font("Segoe UI", Font.BOLD, 20));
        labelAngka.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        kotak.add(lblJudul);
        kotak.add(Box.createVerticalStrut(6));
        kotak.add(labelAngka);
        return kotak;
    }

    public void perbaruiData() {
        if (tabelRiwayat.isEditing()) {
            tabelRiwayat.getCellEditor().stopCellEditing();
        }

        int totalSelesai = manajerPesanan.hitungSelesai();
        int menunggu = manajerPesanan.hitungMenungguDiambil();
        int diambil = manajerPesanan.hitungSudahDiambil();
        double totalPendapatan = manajerPesanan.hitungTotalPendapatanSelesai();

        lblTotalSelesai.setText(totalSelesai + " Pesanan");
        lblMenungguDiambil.setText(menunggu + " Pesanan");
        lblSudahDiambil.setText(diambil + " Pesanan");
        lblTotalPendapatan.setText(LayananLaundry.formatRupiah(totalPendapatan));
        lblFooter.setText(
            "Menampilkan " + totalSelesai + " pesanan selesai  |  Semua data diperbarui secara real-time"
        );

        modelTabel.setRowCount(0);
        String kataKunci = (txtCariRiwayat != null) ? txtCariRiwayat.getText().trim().toLowerCase() : "";
        ArrayList<PesananLaundry> daftarSelesai = manajerPesanan.getSemuaSelesai();
        int ditampilkan = 0;
        for (int i = 0; i < daftarSelesai.size(); i++) {
            PesananLaundry p = daftarSelesai.get(i);
            if (!kataKunci.isEmpty()) {
                boolean cocokResi = p.getKodeResi().toLowerCase().contains(kataKunci);
                boolean cocokNama = p.getPelanggan().getNama().toLowerCase().contains(kataKunci);
                if (!cocokResi && !cocokNama) {
                    continue;
                }
            }
            ditampilkan++;
            modelTabel.addRow(new Object[] {
                p.getKodeResi(),
                p.getPelanggan().getNama(),
                p.getLayanan().getNamaLayanan(),
                String.format("%.1f kg", p.getBeratKg()),
                LayananLaundry.formatRupiah(p.getTotalBiaya()),
                p.getStatusTerkini(),
                p.getKodeResi()
            });
        }
        lblFooter.setText(
            "Menampilkan " + ditampilkan + " dari " + totalSelesai
                + " pesanan selesai  |  Semua data diperbarui secara real-time"
        );
    }

    private void konfirmasiPengambilan(final String kodeResi) {
        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Konfirmasi bahwa pesanan dengan resi " + kodeResi + " sudah diambil pelanggan?",
            "Konfirmasi Pengambilan",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (pilihan == JOptionPane.YES_OPTION) {
            final String resi = kodeResi;
            new javax.swing.SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return manajerPesanan.ubahStatusDiambil(resi);
                }

                @Override
                protected void done() {
                    mainFrame.perbaruiSemuaPanel();
                }
            }.execute();
        }
    }

    @Override
    public void onProgressUpdate(PesananLaundry pesanan) {

    }

    @Override
    public void onPesananSelesai(PesananLaundry pesanan) {
        perbaruiData();
    }

    @Override
    public void onStatusMesinBerubah(int mesinAktif, int kapasitasMesin) {

    }

    private static class AksiCellRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
            panel.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);

            Object status = (row >= 0 && row < table.getRowCount()) ? table.getValueAt(row, 5) : null;
            if (status == StatusCucian.SELESAI) {
                JButton tombol = MainFrame.buatTombolBiru("Konfirmasi Diambil");
                tombol.setFont(MainFrame.FONT_BOLD_12);
                tombol.setBorder(new EmptyBorder(7, 14, 7, 14));
                panel.add(tombol);
            } else {
                JLabel strip = new JLabel("\u2014", SwingConstants.LEFT);
                strip.setFont(MainFrame.FONT_REGULAR_14);
                strip.setForeground(MainFrame.WARNA_TEKS_REDUP);
                strip.setBorder(new EmptyBorder(6, 8, 0, 0));
                panel.add(strip);
            }
            return panel;
        }
    }

    private final class AksiCellEditor extends AbstractCellEditor implements TableCellEditor {
        private static final long serialVersionUID = 1L;
        private final JPanel panel;
        private final JButton tombol;
        private String kodeResiAktif;

        public AksiCellEditor() {
            panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
            panel.setBackground(Color.WHITE);

            tombol = MainFrame.buatTombolBiru("Konfirmasi Diambil");
            tombol.setFont(MainFrame.FONT_BOLD_12);
            tombol.setBorder(new EmptyBorder(7, 14, 7, 14));
            tombol.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                    if (kodeResiAktif != null) {
                        konfirmasiPengambilan(kodeResiAktif);
                    }
                }
            });
            panel.add(tombol);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            kodeResiAktif = (value != null) ? value.toString() : null;
            panel.setBackground(table.getSelectionBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return kodeResiAktif;
        }
    }
}

package washtrack.gui;

import javax.swing.JPanel;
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
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import washtrack.model.ManajerPesanan;
import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;
import washtrack.service.LayananLaundry;
import washtrack.service.ProgressListener;

public class PanelRiwayat extends JPanel implements ProgressListener{
    // Panel riwayat pesanan laundry
    private final MainFrame mainFrame;
    private final ManajerPesanan manajerPesanan;

    private final JLabel lblTotalSelesai;
    private final JLabel lblMenungguDiambil;
    private final JLabel lblSudahDiambil;
    private final JLabel lblFooter;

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

        JLabel lblJudul = new JLabel("Daftar Cucian Selesai & Pengambilan");
        lblJudul.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudul.setForeground(MainFrame.WARNA_TEKS_UTAMA);
        lblJudul.setAlignmentX(LEFT_ALIGNMENT);

        JPanel gridStatistik = new JPanel(new GridLayout(1, 3, 16, 0));
        gridStatistik.setOpaque(false);
        gridStatistik.setAlignmentX(LEFT_ALIGNMENT);
        gridStatistik.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        lblTotalSelesai = new JLabel("0 Pesanan");
        lblMenungguDiambil = new JLabel("0 Pesanan");
        lblSudahDiambil = new JLabel("0 Pesanan");

        gridStatistik.add(buatKartuStatistik("Total Selesai", lblTotalSelesai));
        gridStatistik.add(buatKartuStatistik("Menunggu Diambil", lblMenungguDiambil));
        gridStatistik.add(buatKartuStatistik("Sudah Diambil", lblSudahDiambil));

        panelAtas.add(lblJudul);
        panelAtas.add(Box.createVerticalStrut(14));
        panelAtas.add(gridStatistik);

        String[] kolom = {
            "No. Resi", "Pelanggan", "Paket", "Berat", "Total Biaya", "Status", "Aksi"
        };
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {

                if (column == 6) {
                    Object nilaiStatus = getValueAt(row, 5);
                    return nilaiStatus == StatusCucian.SELESAI;
                }
                return false;
            }
        };

        tabelRiwayat = new JTable(modelTabel);
        tabelRiwayat.setFont(MainFrame.FONT_REGULAR_13);
        tabelRiwayat.setRowHeight(52);
        tabelRiwayat.setShowVerticalLines(false);
        tabelRiwayat.setGridColor(MainFrame.WARNA_BORDER);
        tabelRiwayat.setSelectionBackground(new Color(239, 246, 255));
        tabelRiwayat.setSelectionForeground(MainFrame.WARNA_TEKS_UTAMA);
        tabelRiwayat.getTableHeader().setFont(MainFrame.FONT_BOLD_12);
        tabelRiwayat.getTableHeader().setBackground(MainFrame.WARNA_ABU_MUDA);
        tabelRiwayat.getTableHeader().setForeground(MainFrame.WARNA_TEKS_UTAMA);
        tabelRiwayat.getTableHeader().setPreferredSize(new Dimension(100, 38));
        tabelRiwayat.getTableHeader().setReorderingAllowed(false);

        tabelRiwayat.getColumnModel().getColumn(0).setPreferredWidth(95);
        tabelRiwayat.getColumnModel().getColumn(1).setPreferredWidth(140);
        tabelRiwayat.getColumnModel().getColumn(2).setPreferredWidth(115);
        tabelRiwayat.getColumnModel().getColumn(3).setPreferredWidth(85);
        tabelRiwayat.getColumnModel().getColumn(4).setPreferredWidth(115);
        tabelRiwayat.getColumnModel().getColumn(5).setPreferredWidth(135);
        tabelRiwayat.getColumnModel().getColumn(6).setPreferredWidth(175);

        tabelRiwayat.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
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

        lblTotalSelesai.setText(totalSelesai + " Pesanan");
        lblMenungguDiambil.setText(menunggu + " Pesanan");
        lblSudahDiambil.setText(diambil + " Pesanan");
        lblFooter.setText(
            "Menampilkan " + totalSelesai + " pesanan selesai  |  Semua data diperbarui secara real-time"
        );

        modelTabel.setRowCount(0);
        ArrayList<PesananLaundry> daftarSelesai = manajerPesanan.getSemuaSelesai();
        for (int i = 0; i < daftarSelesai.size(); i++) {
            PesananLaundry p = daftarSelesai.get(i);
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
            boolean berhasil = manajerPesanan.ubahStatusDiambil(kodeResi);
            if (berhasil) {
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        mainFrame.perbaruiSemuaPanel();
                    }
                });
            }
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

            Object status = table.getValueAt(row, 5);
            if (status == StatusCucian.SELESAI) {
                JButton tombol = MainFrame.buatTombolBiru("Konfirmasi Diambil");
                tombol.setFont(MainFrame.FONT_BOLD_12);
                tombol.setBorder(new EmptyBorder(7, 14, 7, 14));
                panel.add(tombol);
            } else {
                JLabel strip = new JLabel("—", SwingConstants.LEFT);
                strip.setFont(MainFrame.FONT_REGULAR_14);
                strip.setForeground(MainFrame.WARNA_TEKS_REDUP);
                strip.setBorder(new EmptyBorder(6, 8, 0, 0));
                panel.add(strip);
            }
            return panel;
        }
    }

    private class AksiCellEditor extends AbstractCellEditor implements TableCellEditor {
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

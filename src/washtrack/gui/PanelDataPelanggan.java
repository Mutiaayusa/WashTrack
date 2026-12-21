package washtrack.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import washtrack.model.ManajerPesanan;
import washtrack.model.Pelanggan;
import washtrack.model.PesananLaundry;
import washtrack.service.LayananLaundry;

/** Halaman Pelanggan (admin): daftar pelanggan, jumlah pesanan dan total belanja. */
public final class PanelDataPelanggan extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient ManajerPesanan manajerPesanan;
    private final DefaultTableModel model;
    private final JTextField txtCari;
    private final JLabel lblJumlah;

    public PanelDataPelanggan(ManajerPesanan manajerPesanan) {
        this.manajerPesanan = manajerPesanan;

        setBackground(MainFrame.WARNA_BG_UTAMA);
        setBorder(new EmptyBorder(18, 24, 20, 24));
        setLayout(new BorderLayout());

        JPanel kartu = MainFrame.buatPanelKartu();
        kartu.setLayout(new BorderLayout(0, 14));
        kartu.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel lblJudul = new JLabel("Data Pelanggan");
        lblJudul.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudul.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        lblJumlah = new JLabel(" ");
        lblJumlah.setFont(MainFrame.FONT_REGULAR_12);
        lblJumlah.setForeground(MainFrame.WARNA_TEKS_REDUP);

        JPanel kiriJudul = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        kiriJudul.setOpaque(false);
        kiriJudul.add(lblJudul);
        kiriJudul.add(lblJumlah);

        txtCari = new JTextField();
        txtCari.setFont(MainFrame.FONT_REGULAR_13);
        txtCari.setPreferredSize(new Dimension(240, 34));
        txtCari.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.WARNA_BORDER), new EmptyBorder(4, 10, 4, 10)));
        txtCari.setToolTipText("Cari nama atau No. HP");
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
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

        JLabel lblCari = new JLabel("Cari nama / No. HP:");
        lblCari.setFont(MainFrame.FONT_REGULAR_12);
        lblCari.setForeground(MainFrame.WARNA_TEKS_REDUP);
        JPanel kananJudul = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kananJudul.setOpaque(false);
        kananJudul.add(lblCari);
        kananJudul.add(txtCari);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(kiriJudul, BorderLayout.WEST);
        header.add(kananJudul, BorderLayout.EAST);

        model = new DefaultTableModel(
            new String[] { "ID", "Nama", "No. HP", "Jumlah Pesanan", "Total Transaksi (lunas)" }, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        MainFrame.rapikanTabelModern(tabel);
        tabel.setRowHeight(40);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(80);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(220);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(160);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(180);
        tabel.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setFont(MainFrame.FONT_BOLD_12);
                lbl.setForeground(MainFrame.WARNA_TAB_AKTIF);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(MainFrame.WARNA_BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        kartu.add(header, BorderLayout.NORTH);
        kartu.add(scroll, BorderLayout.CENTER);
        add(kartu, BorderLayout.CENTER);

        perbaruiData();
    }

    public void perbaruiData() {
        String kata = txtCari.getText().trim().toLowerCase();
        String kataAngka = kata.replaceAll("[^0-9]", "");
        ArrayList<Pelanggan> semua = manajerPesanan.getDaftarPelanggan();
        model.setRowCount(0);
        int tampil = 0;
        for (int i = 0; i < semua.size(); i++) {
            Pelanggan p = semua.get(i);
            boolean cocok = kata.isEmpty()
                || p.getNama().toLowerCase().contains(kata)
                || (!kataAngka.isEmpty() && p.getNoHp().replaceAll("[^0-9]", "").contains(kataAngka));
            if (!cocok) {
                continue;
            }
            ArrayList<PesananLaundry> pesanan = manajerPesanan.getPesananPelanggan(p);
            double total = 0;
            for (int j = 0; j < pesanan.size(); j++) {
                if (pesanan.get(j).isSudahDibayar()) {
                    total += pesanan.get(j).getTotalBiaya();
                }
            }
            model.addRow(new Object[] {
                p.getIdPelanggan(), p.getNama(), p.getNoHp(),
                pesanan.size() + " pesanan", LayananLaundry.formatRupiah(total)
            });
            tampil++;
        }
        lblJumlah.setText(tampil + " pelanggan");
    }
}

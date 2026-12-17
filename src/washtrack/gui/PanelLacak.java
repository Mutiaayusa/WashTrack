package washtrack.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import washtrack.model.ManajerPesanan;
import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;
import washtrack.service.LayananLaundry;

public class PanelLacak extends JPanel {

    private final ManajerPesanan manajerPesanan;

    // Komponen input pencarian resi
    private final JTextField txtCariResi;
    private final JButton btnCari;

    // Komponen untuk menampilkan detail pesanan
    private final JPanel kartuDetail;
    private final JLabel lblJudulDetail;
    private final JLabel lblPesanKosong;
    private final JPanel panelKontenDetail;
    private final JLabel lblNama;
    private final JLabel badgePaket;
    private final JLabel lblBerat;
    private final JLabel lblTotal;

    // Komponen status tahap dan progress pesanan
    private final JLabel lblPersen;
    private final JProgressBar progressBar;
    private final JLabel lblInfoTahap;

    private PesananLaundry pesananDilacak;

    public PanelLacak(ManajerPesanan manajerPesanan) {
        this.manajerPesanan = manajerPesanan;

        setBackground(MainFrame.WARNA_BG_UTAMA);
        setBorder(new EmptyBorder(20, 24, 24, 24));
        setLayout(new BorderLayout(0, 18));

        // Panel pencarian kode resi
        JPanel kartuCari = MainFrame.buatPanelKartu();
        kartuCari.setLayout(new BorderLayout(0, 10));
        kartuCari.setBorder(new EmptyBorder(20, 24, 22, 24));

        JLabel lblJudulCari = new JLabel("Pencarian Kode Resi");
        lblJudulCari.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudulCari.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        JPanel panelInput = new JPanel();
        panelInput.setOpaque(false);
        panelInput.setLayout(new BoxLayout(panelInput, BoxLayout.Y_AXIS));

        JLabel lblHint = new JLabel("Masukkan Kode Resi");
        lblHint.setFont(MainFrame.FONT_REGULAR_13);
        lblHint.setForeground(MainFrame.WARNA_TEKS_UTAMA);
        lblHint.setAlignmentX(LEFT_ALIGNMENT);

        JPanel barisCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisCari.setOpaque(false);
        barisCari.setAlignmentX(LEFT_ALIGNMENT);

        txtCariResi = new JTextField();
        txtCariResi.setFont(MainFrame.FONT_REGULAR_14);
        txtCariResi.setPreferredSize(new Dimension(280, 42));
        txtCariResi.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.WARNA_BIRU_UTAMA, 1),
            new EmptyBorder(6, 12, 6, 12)
        ));

        btnCari = MainFrame.buatTombolBiru("Cari Resi");
        btnCari.setPreferredSize(new Dimension(120, 42));

        barisCari.add(txtCariResi);
        barisCari.add(Box.createHorizontalStrut(12));
        barisCari.add(btnCari);

        panelInput.add(lblHint);
        panelInput.add(Box.createVerticalStrut(8));
        panelInput.add(barisCari);

        kartuCari.add(lblJudulCari, BorderLayout.NORTH);
        kartuCari.add(panelInput, BorderLayout.CENTER);

        // Panel detail pelanggan dan pesanan
        kartuDetail = MainFrame.buatPanelKartu();
        kartuDetail.setLayout(new BorderLayout(0, 16));
        kartuDetail.setBorder(new EmptyBorder(22, 24, 24, 24));

        lblJudulDetail = new JLabel("Detail Pelacakan Resi");
        lblJudulDetail.setFont(MainFrame.FONT_JUDUL_KARTU);
        lblJudulDetail.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        lblPesanKosong = new JLabel(
            "Masukkan kode resi (contoh: WT-001) lalu klik Cari Resi untuk melacak status cucian.",
            SwingConstants.CENTER
        );
        lblPesanKosong.setFont(MainFrame.FONT_REGULAR_14);
        lblPesanKosong.setForeground(MainFrame.WARNA_TEKS_REDUP);
        lblPesanKosong.setBorder(new EmptyBorder(40, 16, 40, 16));

        panelKontenDetail = new JPanel();
        panelKontenDetail.setOpaque(false);
        panelKontenDetail.setLayout(new BoxLayout(panelKontenDetail, BoxLayout.Y_AXIS));

        JPanel panelInfoGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        panelInfoGrid.setOpaque(false);
        panelInfoGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        lblNama = new JLabel();
        lblNama.setFont(MainFrame.FONT_REGULAR_14);

        badgePaket = MainFrame.buatBadge(
            "-",
            new Color(254, 243, 199),
            new Color(180, 83, 9),
            new Color(252, 211, 77)
        );

        JPanel isiPaket = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        isiPaket.setOpaque(false);
        JLabel lblTeksPaket = new JLabel("Paket:");
        lblTeksPaket.setFont(MainFrame.FONT_REGULAR_14);
        lblTeksPaket.setForeground(MainFrame.WARNA_TEKS_UTAMA);
        isiPaket.add(lblTeksPaket);
        isiPaket.add(badgePaket);

        lblBerat = new JLabel();
        lblBerat.setFont(MainFrame.FONT_REGULAR_14);

        lblTotal = new JLabel();
        lblTotal.setFont(MainFrame.FONT_REGULAR_14);

        panelInfoGrid.add(buatKotakInfo(lblNama));
        panelInfoGrid.add(buatKotakInfo(isiPaket));
        panelInfoGrid.add(buatKotakInfo(lblBerat));
        panelInfoGrid.add(buatKotakInfo(lblTotal));

        // Progress bar dan informasi status tahap saat ini
        JPanel panelProgress = new JPanel(new BorderLayout(0, 6));
        panelProgress.setOpaque(false);
        panelProgress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        lblPersen = new JLabel("0%", SwingConstants.RIGHT);
        lblPersen.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 15));
        lblPersen.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        progressBar = MainFrame.buatProgressBarModern();

        lblInfoTahap = new JLabel();
        lblInfoTahap.setFont(MainFrame.FONT_REGULAR_13);
        lblInfoTahap.setForeground(MainFrame.WARNA_TEKS_REDUP);

        panelProgress.add(lblPersen, BorderLayout.NORTH);
        panelProgress.add(progressBar, BorderLayout.CENTER);
        panelProgress.add(lblInfoTahap, BorderLayout.SOUTH);

        panelKontenDetail.add(panelInfoGrid);
        panelKontenDetail.add(Box.createVerticalStrut(20));
        panelKontenDetail.add(panelProgress);

        kartuDetail.add(lblJudulDetail, BorderLayout.NORTH);
        kartuDetail.add(lblPesanKosong, BorderLayout.CENTER);

        add(kartuCari, BorderLayout.NORTH);
        add(kartuDetail, BorderLayout.CENTER);

        // Tombol Cari Resi dan tombol Enter menjalankan pencarian yang sama
        ActionListener aksiCari = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cariResi();
            }
        };
        btnCari.addActionListener(aksiCari);
        txtCariResi.addActionListener(aksiCari);
    }

    private JPanel buatKotakInfo(java.awt.Component isi) {
        JPanel kotak = new JPanel(new BorderLayout());
        kotak.setBackground(new Color(248, 250, 252));
        kotak.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.WARNA_BORDER),
            new EmptyBorder(12, 14, 12, 14)
        ));
        kotak.add(isi, BorderLayout.CENTER);
        return kotak;
    }

    // Mencari data pesanan berdasarkan kode resi yang dimasukkan pengguna
    private void cariResi() {
        String kode = txtCariResi.getText().trim();
        if (kode.isEmpty()) {
            pesananDilacak = null;
            tampilkanPesan("Silakan masukkan kode resi terlebih dahulu (contoh: WT-001).");
            return;
        }

        PesananLaundry hasil = manajerPesanan.cariByResi(kode);
        if (hasil == null) {
            pesananDilacak = null;
            tampilkanPesan("Kode resi \"" + kode + "\" tidak ditemukan. Periksa kembali nomor resi Anda.");
        } else {
            pesananDilacak = hasil;
            tampilkanDetailPesanan(hasil);
        }
    }

    private void tampilkanPesan(String pesan) {
        lblJudulDetail.setText("Detail Pelacakan Resi");
        lblPesanKosong.setText(pesan);
        kartuDetail.remove(panelKontenDetail);
        kartuDetail.add(lblPesanKosong, BorderLayout.CENTER);
        kartuDetail.revalidate();
        kartuDetail.repaint();
    }

    // Menampilkan detail pelanggan, status tahap, dan persentase progress pesanan
    private void tampilkanDetailPesanan(PesananLaundry pesanan) {
        lblJudulDetail.setText("Detail Pelacakan Resi: " + pesanan.getKodeResi());

        lblNama.setText("<html>Nama: <b>" + pesanan.getPelanggan().getNama() + "</b></html>");
        badgePaket.setText(pesanan.getLayanan().getNamaLayanan());
        lblBerat.setText(String.format("<html>Berat: <b>%.1f kg</b></html>", pesanan.getBeratKg()));
        lblTotal.setText(
            "<html>Total: <b>" + LayananLaundry.formatRupiah(pesanan.getTotalBiaya()) + "</b></html>"
        );

        int progres = pesanan.getProgres();
        StatusCucian status = pesanan.getStatusTerkini();

        lblPersen.setText(progres + "%");
        progressBar.setValue(progres);

        if (status == StatusCucian.ANTRE_MESIN) {
            lblInfoTahap.setText("Tahap: Antre Mesin (0%)  •  Menunggu giliran mesin tersedia");
        } else if (status == StatusCucian.SELESAI) {
            lblInfoTahap.setText("Tahap: Selesai (100%)  •  Cucian sudah selesai dan siap diambil");
        } else if (status == StatusCucian.DIAMBIL) {
            lblInfoTahap.setText("Status: Sudah Diambil (100%)  •  Pesanan telah diambil pelanggan");
        } else {
            lblInfoTahap.setText(
                "Tahap: " + status.getNamaTahap() + " (" + progres + "%)  •  Estimasi Sisa Waktu: ~"
                    + pesanan.getEstimasiDetik() + " detik"
            );
        }

        kartuDetail.remove(lblPesanKosong);
        kartuDetail.add(panelKontenDetail, BorderLayout.CENTER);
        kartuDetail.revalidate();
        kartuDetail.repaint();
    }
}
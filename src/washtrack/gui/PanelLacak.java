package washtrack.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Stroke;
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
import washtrack.service.ProgressListener;

public class PanelLacak extends JPanel implements ProgressListener {

    private final ManajerPesanan manajerPesanan;

    private final JTextField txtCariResi;
    private final JButton btnCari;

    private final JPanel kartuDetail;
    private final JLabel lblJudulDetail;
    private final JLabel lblPesanKosong;
    private final JPanel panelKontenDetail;

    private final JLabel lblNama;
    private final JLabel badgePaket;
    private final JLabel lblBerat;
    private final JLabel lblTotal;

    private final PanelStepper panelStepper;
    private final JLabel lblPersen;
    private final JProgressBar progressBar;
    private final JLabel lblInfoTahap;

    private PesananLaundry pesananDilacak;

    public PanelLacak(ManajerPesanan manajerPesanan) {
        this.manajerPesanan = manajerPesanan;

        setBackground(MainFrame.WARNA_BG_UTAMA);
        setBorder(new EmptyBorder(20, 24, 24, 24));
        setLayout(new BorderLayout(0, 18));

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

        panelStepper = new PanelStepper();
        panelStepper.setPreferredSize(new Dimension(700, 110));
        panelStepper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel panelProgress = new JPanel(new BorderLayout(0, 6));
        panelProgress.setOpaque(false);
        panelProgress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        lblPersen = new JLabel("0%", SwingConstants.RIGHT);
        lblPersen.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblPersen.setForeground(MainFrame.WARNA_TEKS_UTAMA);

        progressBar = MainFrame.buatProgressBarModern();

        lblInfoTahap = new JLabel();
        lblInfoTahap.setFont(MainFrame.FONT_REGULAR_13);
        lblInfoTahap.setForeground(MainFrame.WARNA_TEKS_REDUP);

        panelProgress.add(lblPersen, BorderLayout.NORTH);
        panelProgress.add(progressBar, BorderLayout.CENTER);
        panelProgress.add(lblInfoTahap, BorderLayout.SOUTH);

        panelKontenDetail.add(panelInfoGrid);
        panelKontenDetail.add(Box.createVerticalStrut(24));
        panelKontenDetail.add(panelStepper);
        panelKontenDetail.add(Box.createVerticalStrut(20));
        panelKontenDetail.add(panelProgress);

        kartuDetail.add(lblJudulDetail, BorderLayout.NORTH);
        kartuDetail.add(lblPesanKosong, BorderLayout.CENTER);

        add(kartuCari, BorderLayout.NORTH);
        add(kartuDetail, BorderLayout.CENTER);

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

        panelStepper.setPesanan(pesanan);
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

    public void perbaruiTampilanJikaAda() {
        if (pesananDilacak != null) {
            tampilkanDetailPesanan(pesananDilacak);
        }
    }

    @Override
    public void onProgressUpdate(PesananLaundry pesanan) {
        if (pesananDilacak != null && pesananDilacak.getKodeResi().equals(pesanan.getKodeResi())) {
            tampilkanDetailPesanan(pesananDilacak);
        }
    }

    @Override
    public void onPesananSelesai(PesananLaundry pesanan) {
        if (pesananDilacak != null && pesananDilacak.getKodeResi().equals(pesanan.getKodeResi())) {
            tampilkanDetailPesanan(pesananDilacak);
        }
    }

    @Override
    public void onStatusMesinBerubah(int mesinAktif, int kapasitasMesin) {

    }

    private static class PanelStepper extends JPanel {
        private PesananLaundry pesanan;

        public PanelStepper() {
            setOpaque(false);
        }

        public void setPesanan(PesananLaundry pesanan) {
            this.pesanan = pesanan;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (pesanan == null) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            StatusCucian[] tahapanPaket = pesanan.getLayanan().getTahapan();
            StatusCucian[] langkah = new StatusCucian[tahapanPaket.length + 1];
            for (int i = 0; i < tahapanPaket.length; i++) {
                langkah[i] = tahapanPaket[i];
            }
            langkah[tahapanPaket.length] = StatusCucian.SELESAI;

            StatusCucian statusKini = pesanan.getStatusTerkini();
            int indeksAktif = -1;
            if (statusKini == StatusCucian.SELESAI || statusKini == StatusCucian.DIAMBIL) {
                indeksAktif = langkah.length;
            } else {
                for (int i = 0; i < langkah.length; i++) {
                    if (langkah[i] == statusKini) {
                        indeksAktif = i;
                        break;
                    }
                }
            }

            int jumlah = langkah.length;
            int marginX = 36;
            int lebarTersedia = getWidth() - (marginX * 2) - 120;
            int jarak = (jumlah > 1) ? (lebarTersedia / (jumlah - 1)) : 0;
            int pusatY = getHeight() / 2;
            int radius = 16;

            Color warnaHijau = new Color(34, 160, 85);
            Color warnaOranye = new Color(245, 158, 11);
            Color warnaOranyeMuda = new Color(254, 243, 199);
            Color warnaGarisAbu = new Color(203, 213, 225);

            for (int i = 0; i < jumlah - 1; i++) {
                int x1 = marginX + (i * jarak) + 125;
                int x2 = marginX + ((i + 1) * jarak) - radius - 8;
                if (x2 <= x1) {
                    continue;
                }

                if (i < indeksAktif) {
                    g2.setColor(warnaHijau);
                    g2.setStroke(new BasicStroke(2.2f));
                    g2.drawLine(x1, pusatY, x2, pusatY);
                } else if (i == indeksAktif) {
                    g2.setColor(warnaGarisAbu);
                    Stroke dashed = new BasicStroke(
                        2.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[] { 5, 5 }, 0
                    );
                    g2.setStroke(dashed);
                    g2.drawLine(x1, pusatY, x2, pusatY);
                } else {
                    g2.setColor(warnaGarisAbu);
                    g2.setStroke(new BasicStroke(1.8f));
                    g2.drawLine(x1, pusatY, x2, pusatY);
                }
            }

            g2.setStroke(new BasicStroke(1.8f));
            for (int i = 0; i < jumlah; i++) {
                int cx = marginX + (i * jarak);
                int cy = pusatY;
                boolean sudahSelesai = (i < indeksAktif);
                boolean sedangJalan = (i == indeksAktif);

                String teksStatus;
                if (sudahSelesai) {

                    g2.setColor(warnaHijau);
                    g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(cx - 6, cy, cx - 2, cy + 5);
                    g2.drawLine(cx - 2, cy + 5, cx + 7, cy - 5);
                    teksStatus = "Selesai";
                } else if (sedangJalan) {

                    g2.setColor(warnaOranyeMuda);
                    g2.fillOval(cx - radius - 3, cy - radius - 3, (radius + 3) * 2, (radius + 3) * 2);
                    g2.setColor(warnaOranye);
                    g2.setStroke(new BasicStroke(2.0f));
                    g2.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
                    g2.fillOval(cx - 10, cy - 10, 20, 20);
                    teksStatus = "Sedang Diproses";
                } else {

                    g2.setColor(Color.WHITE);
                    g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
                    g2.setColor(warnaGarisAbu);
                    g2.setStroke(new BasicStroke(1.8f));
                    g2.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);

                    g2.setColor(MainFrame.WARNA_TEKS_REDUP);
                    g2.setFont(MainFrame.FONT_BOLD_14);
                    String angka = String.valueOf(i + 1);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(angka, cx - (fm.stringWidth(angka) / 2), cy + 5);
                    teksStatus = "Belum Mulai";
                }

                int teksX = cx + radius + 10;
                g2.setFont(MainFrame.FONT_BOLD_14);
                g2.setColor(MainFrame.WARNA_TEKS_UTAMA);
                g2.drawString(langkah[i].getLabelLangkah(), teksX, cy - 2);

                g2.setFont(MainFrame.FONT_REGULAR_12);
                g2.setColor(MainFrame.WARNA_TEKS_REDUP);
                g2.drawString(teksStatus, teksX, cy + 14);
            }

            g2.dispose();
        }
    }
}

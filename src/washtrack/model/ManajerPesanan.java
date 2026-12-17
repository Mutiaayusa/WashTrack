package washtrack.model;

import java.util.ArrayList;

public class ManajerPesanan {
    private final ArrayList<PesananLaundry> daftarPesanan;

    public ManajerPesanan() {
        this.daftarPesanan = new ArrayList<PesananLaundry>();
    }

    public synchronized PesananLaundry cariByResi(String kodeResi) {
        if (kodeResi == null || kodeResi.trim().isEmpty()) {
            return null;
        }
        String target = kodeResi.trim();
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            if (p.getKodeResi().equalsIgnoreCase(target)) {
                return p;
            }
        }
        return null;
    }

    public synchronized ArrayList<PesananLaundry> getSemuaAktif() {
        ArrayList<PesananLaundry> hasil = new ArrayList<PesananLaundry>();
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            StatusCucian status = p.getStatusTerkini();
            if (status != StatusCucian.SELESAI && status != StatusCucian.DIAMBIL) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public synchronized void tambahPesanan(PesananLaundry pesanan) {
        if (pesanan != null) {
            daftarPesanan.add(pesanan);
        }
    }

    public synchronized ArrayList<PesananLaundry> getSemuaPesanan() {
        return new ArrayList<PesananLaundry>(daftarPesanan);
    }

    public synchronized ArrayList<PesananLaundry> getSemuaSelesai() {
        ArrayList<PesananLaundry> hasil = new ArrayList<PesananLaundry>();
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananLaundry p = daftarPesanan.get(i);
            StatusCucian status = p.getStatusTerkini();
            if (status == StatusCucian.SELESAI || status == StatusCucian.DIAMBIL) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public synchronized boolean ubahStatusDiambil(String kodeResi) {
        PesananLaundry pesanan = cariByResi(kodeResi);
        if (pesanan != null && pesanan.getStatusTerkini() == StatusCucian.SELESAI) {
            pesanan.setStatus(StatusCucian.DIAMBIL);
            return true;
        }
        return false;
    }

    public synchronized int hitungTotalPesanan() {
        return daftarPesanan.size();
    }

    public synchronized int hitungSedangDiproses() {
        int jumlah = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            StatusCucian s = daftarPesanan.get(i).getStatusTerkini();
            if (s == StatusCucian.DICUCI || s == StatusCucian.DIKERINGKAN || s == StatusCucian.DISETRIKA) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public synchronized int hitungAntre() {
        int jumlah = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            if (daftarPesanan.get(i).getStatusTerkini() == StatusCucian.ANTRE_MESIN) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public synchronized int hitungSelesai() {
        int jumlah = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            StatusCucian s = daftarPesanan.get(i).getStatusTerkini();
            if (s == StatusCucian.SELESAI || s == StatusCucian.DIAMBIL) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public synchronized int hitungMenungguDiambil() {
        int jumlah = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            if (daftarPesanan.get(i).getStatusTerkini() == StatusCucian.SELESAI) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public synchronized int hitungSudahDiambil() {
        int jumlah = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            if (daftarPesanan.get(i).getStatusTerkini() == StatusCucian.DIAMBIL) {
                jumlah++;
            }
        }
        return jumlah;
    }
}
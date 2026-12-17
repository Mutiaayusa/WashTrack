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
}
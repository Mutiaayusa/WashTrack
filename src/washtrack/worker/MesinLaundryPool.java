package washtrack.worker;

import java.util.HashSet;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import washtrack.db.DatabaseConnection;
import washtrack.db.PesananDAO;
import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;
import washtrack.service.ProgressListener;

public class MesinLaundryPool {
    public static final int KAPASITAS_MESIN = 3;

    private final ThreadPoolExecutor executor;
    private final PenyiarGui penyiar;
    private final HashSet<String> resiTerdaftar;
    private final java.util.HashMap<String, Integer> nomorMesinTerpakai = new java.util.HashMap<String, Integer>();
    private final AtomicLong penghitungUrutan;
    private final PesananDAO pesananDAO;
    private final boolean sinkronDatabase;
    private int mesinAktif;

    public MesinLaundryPool() {
        this(DatabaseConnection.tesKoneksi());
    }

    public MesinLaundryPool(boolean sinkronDatabase) {
        this.executor = new ThreadPoolExecutor(
            KAPASITAS_MESIN,
            KAPASITAS_MESIN,
            0L,
            TimeUnit.MILLISECONDS,
            new PriorityBlockingQueue<Runnable>()
        );
        this.penyiar = new PenyiarGui(KAPASITAS_MESIN);
        this.resiTerdaftar = new HashSet<String>();
        this.penghitungUrutan = new AtomicLong(0);
        this.pesananDAO = new PesananDAO();
        this.sinkronDatabase = sinkronDatabase;
        this.mesinAktif = 0;
    }

    public void tambahListener(ProgressListener listener) {
        penyiar.tambahListener(listener);
    }

    public synchronized boolean tambahKeAntrean(PesananLaundry pesanan) {
        if (pesanan == null || executor.isShutdown()) {
            return false;
        }
        // Pastikan pesanan dibatalkan / gagal bayar / belum bayar TIDAK BISA diproses thread
        if (!pesanan.bolehDiprosesMesin()) {
            return false;
        }
        if (resiTerdaftar.contains(pesanan.getKodeResi())) {
            return false;
        }

        if (pesanan.getStatusTerkini() == StatusCucian.DITERIMA) {
            pesanan.setStatusDenganCatatan(StatusCucian.ANTRE_MESIN, "Masuk antrean mesin laundry");
        }

        resiTerdaftar.add(pesanan.getKodeResi());
        long urutan = penghitungUrutan.incrementAndGet();
        ProsesCucianWorker worker = new ProsesCucianWorker(pesanan, this, urutan);
        executor.execute(worker);
        notifikasiProgress(pesanan, true);
        return true;
    }

    synchronized void mulaiMesin(String kodeResi) {
        mesinAktif++;
        // Beri nomor mesin terkecil yang masih kosong (1..KAPASITAS_MESIN)
        for (int nomor = 1; nomor <= KAPASITAS_MESIN; nomor++) {
            if (!nomorMesinTerpakai.containsValue(nomor)) {
                nomorMesinTerpakai.put(kodeResi, nomor);
                break;
            }
        }
        notifikasiStatusMesin(mesinAktif);
    }

    /** Membersihkan pendaftaran pesanan yang tidak pernah sempat jalan di mesin. */
    synchronized void lepasResi(String kodeResi) {
        if (kodeResi != null) {
            resiTerdaftar.remove(kodeResi);
        }
    }

    /** Nomor mesin (1..3) yang sedang mengerjakan pesanan ini, 0 jika tidak sedang di mesin. */
    public synchronized int getNomorMesin(String kodeResi) {
        Integer nomor = nomorMesinTerpakai.get(kodeResi);
        return nomor == null ? 0 : nomor;
    }

    synchronized void selesaiMesin(String kodeResi) {
        if (kodeResi != null) {
            resiTerdaftar.remove(kodeResi);
        }
        nomorMesinTerpakai.remove(kodeResi);
        if (mesinAktif > 0) {
            mesinAktif--;
        }
        notifikasiStatusMesin(mesinAktif);
    }

    public synchronized int getMesinAktif() {
        return mesinAktif;
    }

    public int getKapasitasMesin() {
        return KAPASITAS_MESIN;
    }

    public int getJumlahWaitingList() {
        return executor.getQueue().size();
    }

    void notifikasiProgress(final PesananLaundry pesanan) {
        notifikasiProgress(pesanan, false);
    }

    void notifikasiProgress(final PesananLaundry pesanan, boolean tahapBaru) {
        if (sinkronDatabase && (tahapBaru || pesanan.getProgres() % 10 == 0)) {
            pesananDAO.updateProgresDanStatus(pesanan, tahapBaru);
        }
        penyiar.kirimProgress(pesanan);
    }

    void notifikasiSelesai(final PesananLaundry pesanan) {
        if (sinkronDatabase) {
            pesananDAO.updateProgresDanStatus(pesanan, true);
        }
        penyiar.kirimSelesai(pesanan);
    }

    private void notifikasiStatusMesin(final int jumlahAktif) {
        penyiar.kirimStatusMesin(jumlahAktif);
    }

    public void matikanMesin() {
        if (!executor.isShutdown()) {
            executor.shutdownNow();
        }
    }
}

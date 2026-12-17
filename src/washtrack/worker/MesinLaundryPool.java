package washtrack.worker;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.SwingUtilities;
import washtrack.model.PesananLaundry;
import washtrack.service.ProgressListener;

public class MesinLaundryPool {
    public static final int KAPASITAS_MESIN = 3;

    private final ExecutorService executor;
    private final ArrayList<ProgressListener> listeners;
    private int mesinAktif;

    public MesinLaundryPool() {
        this.executor = Executors.newFixedThreadPool(KAPASITAS_MESIN);
        this.listeners = new ArrayList<ProgressListener>();
        this.mesinAktif = 0;
    }

    public synchronized void tambahListener(ProgressListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void tambahKeAntrean(PesananLaundry pesanan) {
        if (pesanan == null || executor.isShutdown()) {
            return;
        }
        ProsesCucianWorker worker = new ProsesCucianWorker(pesanan, this);
        executor.submit(worker);
    }

    synchronized void mulaiMesin() {
        mesinAktif++;
        notifikasiStatusMesin(mesinAktif);
    }

    synchronized void selesaiMesin() {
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

    void notifikasiProgress(final PesananLaundry pesanan) {
        final ArrayList<ProgressListener> salinanListener = ambilSalinanListener();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < salinanListener.size(); i++) {
                    salinanListener.get(i).onProgressUpdate(pesanan);
                }
            }
        });
    }

    void notifikasiSelesai(final PesananLaundry pesanan) {
        final ArrayList<ProgressListener> salinanListener = ambilSalinanListener();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < salinanListener.size(); i++) {
                    salinanListener.get(i).onPesananSelesai(pesanan);
                }
            }
        });
    }

    private void notifikasiStatusMesin(final int jumlahAktif) {
        final ArrayList<ProgressListener> salinanListener = ambilSalinanListener();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < salinanListener.size(); i++) {
                    salinanListener.get(i).onStatusMesinBerubah(jumlahAktif, KAPASITAS_MESIN);
                }
            }
        });
    }

    private synchronized ArrayList<ProgressListener> ambilSalinanListener() {
        return new ArrayList<ProgressListener>(listeners);
    }

    public void matikanMesin() {
        if (!executor.isShutdown()) {
            executor.shutdownNow();
        }
    }
}

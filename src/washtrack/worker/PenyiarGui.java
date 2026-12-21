package washtrack.worker;

import java.util.ArrayList;
import javax.swing.SwingUtilities;
import washtrack.model.PesananLaundry;
import washtrack.service.ProgressListener;

public class PenyiarGui {
    private final ArrayList<ProgressListener> listeners = new ArrayList<ProgressListener>();
    private final int kapasitasMesin;

    PenyiarGui(int kapasitasMesin) {
        this.kapasitasMesin = kapasitasMesin;
    }

    public synchronized void tambahListener(ProgressListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    private synchronized ArrayList<ProgressListener> ambilSalinanListener() {
        return new ArrayList<ProgressListener>(listeners);
    }

    void kirimProgress(final PesananLaundry pesanan) {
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

    void kirimSelesai(final PesananLaundry pesanan) {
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

    void kirimStatusMesin(final int jumlahAktif) {
        final ArrayList<ProgressListener> salinanListener = ambilSalinanListener();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < salinanListener.size(); i++) {
                    salinanListener.get(i).onStatusMesinBerubah(jumlahAktif, kapasitasMesin);
                }
            }
        });
    }
}
package washtrack.service;

import washtrack.model.PesananLaundry;
// callback pembaruan progress cucian
public interface ProgressListener {

    void onProgressUpdate(PesananLaundry pesanan);

    void onPesananSelesai(PesananLaundry pesanan);

    void onStatusMesinBerubah(int mesinAktif, int kapasitasMesin);
}

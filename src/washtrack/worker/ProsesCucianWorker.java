package washtrack.worker;

import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;

public class ProsesCucianWorker implements Runnable {
    private static final int LANGKAH_PER_TAHAP = 10;

    private final PesananLaundry pesanan;
    private final MesinLaundryPool pool;

    public ProsesCucianWorker(PesananLaundry pesanan, MesinLaundryPool pool) {
        this.pesanan = pesanan;
        this.pool = pool;
    }

    @Override
    public void run() {
        pool.mulaiMesin();
        try {
            StatusCucian[] tahapan = pesanan.getLayanan().getTahapan();
            int durasiPerTahap = pesanan.getLayanan().getDurasiPerTahap();
            int jedaMs = Math.max(100, durasiPerTahap / LANGKAH_PER_TAHAP);
            int totalLangkah = tahapan.length * LANGKAH_PER_TAHAP;
            int langkahSelesai = 0;

            for (int i = 0; i < tahapan.length; i++) {
                StatusCucian tahapSaatIni = tahapan[i];
                pesanan.setStatus(tahapSaatIni);

                int sisaAwal = totalLangkah - langkahSelesai;
                int estimasiAwal = (int) Math.ceil((sisaAwal * jedaMs) / 1000.0);
                pesanan.setEstimasiDetik(estimasiAwal);
                pool.notifikasiProgress(pesanan);

                for (int j = 0; j < LANGKAH_PER_TAHAP; j++) {
                    Thread.sleep(jedaMs);
                    langkahSelesai++;

                    int persen = (int) Math.round(((double) langkahSelesai / totalLangkah) * 100);
                    int sisaLangkah = totalLangkah - langkahSelesai;
                    int estimasiDetik = (int) Math.ceil((sisaLangkah * jedaMs) / 1000.0);

                    pesanan.setProgres(persen);
                    pesanan.setEstimasiDetik(estimasiDetik);
                    pool.notifikasiProgress(pesanan);
                }
            }

            pesanan.setStatus(StatusCucian.SELESAI);
            pesanan.setProgres(100);
            pesanan.setEstimasiDetik(0);
            pool.notifikasiSelesai(pesanan);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        } finally {
            pool.selesaiMesin();
        }
    }
}

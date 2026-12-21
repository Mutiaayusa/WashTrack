package washtrack.worker;

import washtrack.model.PesananLaundry;
import washtrack.model.StatusCucian;
import washtrack.service.LayananLaundry;

public class ProsesCucianWorker implements Runnable, Comparable<ProsesCucianWorker> {
    private static final int LANGKAH_PER_TAHAP = 20;

    private final PesananLaundry pesanan;
    private final MesinLaundryPool pool;
    private final int prioritas;
    private final long urutanMasuk;

    public ProsesCucianWorker(PesananLaundry pesanan, MesinLaundryPool pool, long urutanMasuk) {
        this.pesanan = pesanan;
        this.pool = pool;
        this.prioritas = pesanan.getLayanan().getPrioritas();
        this.urutanMasuk = urutanMasuk;
    }

    public PesananLaundry getPesanan() {
        return pesanan;
    }

    @Override
    public int compareTo(ProsesCucianWorker other) {
        int bandingPrioritas = Integer.compare(this.prioritas, other.prioritas);
        if (bandingPrioritas != 0) {
            return bandingPrioritas;
        }
        return Long.compare(this.urutanMasuk, other.urutanMasuk);
    }

    @Override
    public void run() {
        // Guard tambahan: pesanan yang dibatalkan atau belum dibayar tidak pernah diproses
        if (!pesanan.bolehDiprosesMesin()) {
            pool.lepasResi(pesanan.getKodeResi());
            return;
        }

        pool.mulaiMesin(pesanan.getKodeResi());
        try {
            LayananLaundry layanan = pesanan.getLayanan();
            StatusCucian[] tahapan = layanan.getTahapan();
            int durasiPerTahap = layanan.getDurasiPerTahap();
            int jedaMs = Math.max(100, durasiPerTahap / LANGKAH_PER_TAHAP);
            int totalLangkah = tahapan.length * LANGKAH_PER_TAHAP;
            int langkahSelesai = 0;

            PelacakEstimasi pelacak = new PelacakEstimasi(pesanan, totalLangkah, jedaMs);

            int totalMsProses = (tahapan.length * (LANGKAH_PER_TAHAP * jedaMs))
                + (Math.max(0, tahapan.length - 1) * LayananLaundry.JEDA_ANTAR_TAHAP_MS);

            // 1. Jeda persiapan masuk mesin (ANTRE_MESIN -> DICUCI)
            pesanan.setStatus(StatusCucian.ANTRE_MESIN);
            pesanan.setProgres(0);
            pesanan.setDurasiBerjalanDetik(0);
            int sisaPersiapan = LayananLaundry.JEDA_PERSIAPAN_MS;
            while (sisaPersiapan > 0) {
                if (pesanan.isDibatalkan()) {
                    return;
                }
                pelacak.perbarui(totalMsProses + sisaPersiapan);
                pool.notifikasiProgress(pesanan, false);

                int tidur = Math.min(500, sisaPersiapan);
                Thread.sleep(tidur);
                sisaPersiapan -= tidur;
            }

            // 2. Jalankan setiap tahapan layanan secara berurutan (DICUCI -> DIKERINGKAN -> DISETRIKA)
            for (int i = 0; i < tahapan.length; i++) {
                if (pesanan.isDibatalkan()) {
                    return;
                }
                StatusCucian tahapSaatIni = tahapan[i];
                pesanan.setStatus(tahapSaatIni);

                int sisaTahapSetelahIni = (tahapan.length - 1) - i;
                pelacak.perbarui(pelacak.hitungSisaMs(langkahSelesai, sisaTahapSetelahIni));
                pool.notifikasiProgress(pesanan, true);

                for (int j = 0; j < LANGKAH_PER_TAHAP; j++) {
                    Thread.sleep(jedaMs);
                    langkahSelesai++;

                    int persen = (int) Math.round(((double) langkahSelesai / totalLangkah) * 100);
                    if (persen >= 100 && i < tahapan.length - 1) {
                        persen = 99;
                    }
                    pesanan.setProgres(persen);
                    pelacak.perbarui(pelacak.hitungSisaMs(langkahSelesai, sisaTahapSetelahIni));
                    pool.notifikasiProgress(pesanan, false);
                }

                if (i < tahapan.length - 1) {
                    int sisaJedaAntar = LayananLaundry.JEDA_ANTAR_TAHAP_MS;
                    while (sisaJedaAntar > 0) {
                        int tidur = Math.min(500, sisaJedaAntar);
                        Thread.sleep(tidur);
                        sisaJedaAntar -= tidur;

                        pelacak.perbarui(pelacak.hitungSisaMs(langkahSelesai, sisaTahapSetelahIni - 1) + sisaJedaAntar);
                        pool.notifikasiProgress(pesanan, false);
                    }
                }
            }

            // 3. Selesai -> cucian siap diambil pelanggan
            pelacak.tandaiSelesai();
            pesanan.setStatus(StatusCucian.SELESAI);
            pesanan.setProgres(100);
            pool.notifikasiSelesai(pesanan);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            pool.selesaiMesin(pesanan.getKodeResi());
        }
    }
}

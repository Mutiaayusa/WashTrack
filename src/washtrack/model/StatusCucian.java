package washtrack.model;

public enum StatusCucian {
    MENUNGGU_PEMBAYARAN("Belum Bayar", "Belum Bayar"),
    DITERIMA("Diterima", "Diterima"),
    DIBATALKAN("Dibatalkan", "Dibatalkan"),
    ANTRE_MESIN("Antre Mesin", "Antre Mesin"),
    DICUCI("Dicuci", "Pencucian"),
    DIKERINGKAN("Dikeringkan", "Pengeringan"),
    DISETRIKA("Disetrika", "Penyetrikaan"),
    SELESAI("Selesai", "Selesai"),
    DIAMBIL("Diambil", "Sudah Diambil");

    private final String labelStatus;
    private final String namaTahap;

    StatusCucian(String labelStatus, String namaTahap) {
        this.labelStatus = labelStatus;
        this.namaTahap = namaTahap;
    }

    public String getLabelStatus() {
        return labelStatus;
    }

    public String getNamaTahap() {
        return namaTahap;
    }

    public String getLabelLangkah() {
        return labelStatus;
    }

    @Override
    public String toString() {
        return labelStatus;
    }
}
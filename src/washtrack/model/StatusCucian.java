package washtrack.model;

public enum StatusCucian {
    ANTRE_MESIN("Antre Mesin", "Antre Mesin"),
    DICUCI("Sedang Dicuci", "Pencucian"),
    DIKERINGKAN("Sedang Dikeringkan", "Pengeringan"),
    DISETRIKA("Sedang Disetrika", "Penyetrikaan"),
    SELESAI("Selesai", "Selesai"),
    DIAMBIL("Sudah Diambil", "Sudah Diambil");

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
        switch (this) {
            case DICUCI:
                return "Dicuci";
            case DIKERINGKAN:
                return "Dikeringkan";
            case DISETRIKA:
                return "Disetrika";
            case SELESAI:
            case DIAMBIL:
                return "Selesai";
            default:
                return labelStatus;
        }
    }

    @Override
    public String toString() {
        return labelStatus;
    }
}
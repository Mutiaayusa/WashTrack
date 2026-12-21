package washtrack.model;

public class Pelanggan extends User {
    private static int counterId = 0;

    private String noHp;

    public Pelanggan(String nama, String noHp) {
        this(generateIdPelanggan(), nama, noHp);
    }

    public Pelanggan(String idPelanggan, String nama, String noHp) {
        super(idPelanggan, nama);
        if (noHp == null || noHp.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor HP pelanggan tidak boleh kosong.");
        }
        this.noHp = noHp.trim();
    }

    private static synchronized String generateIdPelanggan() {
        counterId++;
        return String.format("PLG-%03d", counterId);
    }

    public static synchronized void sinkronkanCounter(String idPelanggan) {
        if (idPelanggan != null && idPelanggan.startsWith("PLG-")) {
            try {
                int angka = Integer.parseInt(idPelanggan.substring(4));
                if (angka > counterId) {
                    counterId = angka;
                }
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public String getIdPelanggan() {
        return getId();
    }

    public void setIdPelanggan(String idPelanggan) {
        setId(idPelanggan);
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || noHp.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor HP pelanggan tidak boleh kosong.");
        }
        this.noHp = noHp.trim();
    }

    @Override
    public String getPeran() {
        return "Pelanggan";
    }

    @Override
    public boolean bolehKelolaTransaksi() {
        return false;
    }

    @Override
    public String toString() {
        return getNama() + " (" + noHp + ")";
    }
}

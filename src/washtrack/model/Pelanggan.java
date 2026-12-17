package washtrack.model;

public class Pelanggan {
    private static int counterId = 0;

    private String idPelanggan;
    private String nama;
    private String noHp;

    public Pelanggan(String nama, String noHp) {
        this(generateIdPelanggan(), nama, noHp);
    }

    public Pelanggan(String idPelanggan, String nama, String noHp) {
        setIdPelanggan(idPelanggan);
        setNama(nama);
        setNoHp(noHp);
    }

    private static synchronized String generateIdPelanggan() {
        counterId++;
        return String.format("PLG-%03d", counterId);
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(String idPelanggan) {
        if (idPelanggan == null || idPelanggan.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pelanggan tidak boleh kosong.");
        }
        this.idPelanggan = idPelanggan.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong.");
        }
        this.nama = nama.trim();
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
    public String toString() {
        return nama + " (" + noHp + ")";
    }
}

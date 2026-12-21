package washtrack.model;

/**
 * Kelas induk (abstract) untuk semua pengguna sistem.
 * Pelanggan dan Admin mewarisi kelas ini (INHERITANCE).
 */
public abstract class User {
    private String id;
    private String nama;

    protected User(String id, String nama) {
        setId(id);
        setNama(nama);
    }

    public String getId() {
        return id;
    }

    public final void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID tidak boleh kosong.");
        }
        this.id = id.trim();
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    /** Nama peran yang ditampilkan di layar, tiap subclass berbeda (POLYMORPHISM). */
    public abstract String getPeran();

    /** Hanya Admin yang boleh mengelola transaksi kasir. */
    public abstract boolean bolehKelolaTransaksi();

    @Override
    public String toString() {
        return nama + " (" + getPeran() + ")";
    }
}

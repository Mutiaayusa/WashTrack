package washtrack.model;

public class Admin extends User {
    private final String username;
    private final String password;

    public Admin(String id, String nama, String username, String password) {
        super(id, nama);
        this.username = username;
        this.password = password;
    }

    /** Akun admin bawaan aplikasi. */
    public static Admin bawaan() {
        return new Admin("ADM-001", "Admin", "admin", "admin123");
    }

    public boolean autentikasi(String user, String pass) {
        return username.equals(user == null ? "" : user.trim())
            && password.equals(pass == null ? "" : pass);
    }

    public String getUsername() {
        return username;
    }

    @Override
    public String getPeran() {
        return "Kasir / Admin";
    }

    @Override
    public boolean bolehKelolaTransaksi() {
        return true;
    }
}

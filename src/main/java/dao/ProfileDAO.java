package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import model.UserProfile;
import util.PasswordUtil;

/**
 * Akses data profil user (fitur UAS I). Semua SQL ada di sini, bukan di JFrame.
 * UserDAO yang lama tidak diubah.
 */
public class ProfileDAO {

    private static boolean schemaSiap = false;

    /** Kolom baru pada tabel users: {nama kolom, definisi}. */
    private static final String[][] KOLOM_BARU = {
        {"nama_lengkap", "VARCHAR(100) NULL"},
        {"email", "VARCHAR(100) NULL"},
        {"no_hp", "VARCHAR(20) NULL"},
        {"foto_profil", "MEDIUMBLOB NULL"}
    };

    /**
     * Menambah kolom profil pada tabel users jika belum ada.
     * Aman dipanggil berulang kali; data lama tidak disentuh.
     */
    public static synchronized void ensureSchema() throws SQLException {
        if (schemaSiap) {
            return;
        }
        String cek = "SELECT COUNT(*) FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' "
                + "AND COLUMN_NAME = ?";
        try (Connection conn = Database.getConnection()) {
            for (String[] k : KOLOM_BARU) {
                boolean ada;
                try (PreparedStatement ps = conn.prepareStatement(cek)) {
                    ps.setString(1, k[0]);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        ada = rs.getInt(1) > 0;
                    }
                }
                if (!ada) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("ALTER TABLE users ADD COLUMN "
                                + k[0] + " " + k[1]);
                    }
                }
            }
        }
        schemaSiap = true;
    }

    /** Ambil profil berdasarkan id user (id berasal dari session login). */
    public UserProfile findById(int idUser) throws SQLException {
        ensureSchema();
        String sql = "SELECT id_user, username, role, aktif, "
                + "nama_lengkap, email, no_hp, foto_profil "
                + "FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                UserProfile p = new UserProfile();
                p.setIdUser(rs.getInt("id_user"));
                p.setUsername(rs.getString("username"));
                p.setRole(rs.getString("role"));
                p.setAktif(rs.getBoolean("aktif"));
                p.setNamaLengkap(rs.getString("nama_lengkap"));
                p.setEmail(rs.getString("email"));
                p.setNoHp(rs.getString("no_hp"));
                p.setFoto(rs.getBytes("foto_profil"));
                return p;
            }
        }
    }

    /** Simpan nama lengkap, email, no HP, dan foto. */
    public boolean updateProfile(UserProfile p) throws SQLException {
        ensureSchema();
        String sql = "UPDATE users SET nama_lengkap=?, email=?, no_hp=?, "
                + "foto_profil=? WHERE id_user=?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaLengkap());
            ps.setString(2, kosongJadiNull(p.getEmail()));
            ps.setString(3, kosongJadiNull(p.getNoHp()));
            if (p.getFoto() == null) {
                ps.setNull(4, Types.BLOB);
            } else {
                ps.setBytes(4, p.getFoto());
            }
            ps.setInt(5, p.getIdUser());
            return ps.executeUpdate() == 1;
        }
    }

    /** Periksa password lama terhadap hash di database. */
    public boolean verifyPassword(int idUser, char[] password)
            throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        && PasswordUtil.verify(password,
                                rs.getString("password_hash"));
            }
        }
    }

    /** Hash password baru (PasswordUtil yang sama dengan login) lalu simpan. */
    public boolean updatePassword(int idUser, char[] passwordBaru)
            throws SQLException {
        String sql = "UPDATE users SET password_hash=? WHERE id_user=?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(passwordBaru));
            ps.setInt(2, idUser);
            return ps.executeUpdate() == 1;
        }
    }

    private static String kosongJadiNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}

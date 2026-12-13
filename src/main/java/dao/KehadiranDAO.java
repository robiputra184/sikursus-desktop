package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;
import model.PilihanPendaftaran;

/** Semua SQL modul Kehadiran (UAS III). */
public class KehadiranDAO {

    /**
     * Membuat tabel kehadiran jika belum ada. Tabel lama tidak disentuh.
     * Tipe id_pendaftaran disamakan dengan tabel pendaftaran agar
     * foreign key dapat dibuat.
     */
    public void ensureSchema() throws SQLException {
        String cekTipe = "SELECT COLUMN_TYPE FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() "
                + "AND TABLE_NAME = 'pendaftaran' "
                + "AND COLUMN_NAME = 'id_pendaftaran'";
        try (Connection conn = Database.getConnection();
                Statement st = conn.createStatement()) {
            String tipe;
            try (ResultSet rs = st.executeQuery(cekTipe)) {
                if (!rs.next()) {
                    throw new SQLException("Tabel pendaftaran tidak ditemukan.");
                }
                tipe = rs.getString(1);
            }
            st.executeUpdate("CREATE TABLE IF NOT EXISTS kehadiran ("
                    + "id_kehadiran INT AUTO_INCREMENT PRIMARY KEY, "
                    + "id_pendaftaran " + tipe + " NOT NULL, "
                    + "pertemuan INT NOT NULL, "
                    + "tanggal DATE NOT NULL, "
                    + "status VARCHAR(10) NOT NULL, "
                    + "keterangan VARCHAR(255) NULL, "
                    + "UNIQUE KEY uk_kehadiran (id_pendaftaran, pertemuan), "
                    + "CONSTRAINT fk_kehadiran_pendaftaran "
                    + "FOREIGN KEY (id_pendaftaran) "
                    + "REFERENCES pendaftaran (id_pendaftaran)"
                    + ") ENGINE=InnoDB");
        }
    }

    /** Daftar pendaftaran untuk ComboBox. */
    public List<PilihanPendaftaran> findPendaftaran() throws SQLException {
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama, k.nama_kelas "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas k ON p.id_kelas = k.id_kelas "
                + "ORDER BY ps.nama, k.nama_kelas";
        List<PilihanPendaftaran> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new PilihanPendaftaran(
                        rs.getInt("id_pendaftaran"),
                        rs.getString("nim") + " - " + rs.getString("nama")
                        + " (" + rs.getString("nama_kelas") + ")"));
            }
        }
        return list;
    }

    public List<Kehadiran> findAll() throws SQLException {
        String sql = "SELECT h.id_kehadiran, h.id_pendaftaran, h.pertemuan, "
                + "h.tanggal, h.status, h.keterangan, "
                + "ps.nim, ps.nama, k.nama_kelas "
                + "FROM kehadiran h "
                + "INNER JOIN pendaftaran p ON h.id_pendaftaran = p.id_pendaftaran "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas k ON p.id_kelas = k.id_kelas "
                + "ORDER BY h.id_kehadiran DESC";
        List<Kehadiran> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Kehadiran h = new Kehadiran();
                h.setIdKehadiran(rs.getInt("id_kehadiran"));
                h.setIdPendaftaran(rs.getInt("id_pendaftaran"));
                h.setPertemuan(rs.getInt("pertemuan"));
                h.setTanggal(rs.getDate("tanggal"));
                h.setStatus(rs.getString("status"));
                h.setKeterangan(rs.getString("keterangan"));
                h.setNim(rs.getString("nim"));
                h.setNamaPeserta(rs.getString("nama"));
                h.setNamaKelas(rs.getString("nama_kelas"));
                list.add(h);
            }
        }
        return list;
    }

    public boolean insert(Kehadiran h) throws SQLException {
        String sql = "INSERT INTO kehadiran "
                + "(id_pendaftaran, pertemuan, tanggal, status, keterangan) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, h);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean update(Kehadiran h) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran=?, pertemuan=?, "
                + "tanggal=?, status=?, keterangan=? WHERE id_kehadiran=?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, h);
            ps.setInt(6, h.getIdKehadiran());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int idKehadiran) throws SQLException {
        String sql = "DELETE FROM kehadiran WHERE id_kehadiran=?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKehadiran);
            return ps.executeUpdate() == 1;
        }
    }

    private void isiParameter(PreparedStatement ps, Kehadiran h)
            throws SQLException {
        ps.setInt(1, h.getIdPendaftaran());
        ps.setInt(2, h.getPertemuan());
        ps.setDate(3, new java.sql.Date(h.getTanggal().getTime()));
        ps.setString(4, h.getStatus());
        ps.setString(5, h.getKeterangan());
    }
}

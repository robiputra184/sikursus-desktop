package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Pembayaran;

/**
 * Akses data transaksi pembayaran (UAS II - Fitur Kuitansi).
 * Semua SQL pembayaran ada di sini, bukan di JFrame.
 */
public class PembayaranDAO {

    private static final String SELECT_DASAR =
            "SELECT pb.id_pembayaran, pb.id_pendaftaran, pb.tanggal_bayar, "
            + "pb.nominal, pb.metode, pb.status, "
            + "ps.nim, ps.nama AS nama_peserta, "
            + "kls.nama_kelas, krs.nama_kursus "
            + "FROM pembayaran pb "
            + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
            + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus ";

    /** Semua transaksi pembayaran, untuk ditampilkan di JTable. */
    public List<Pembayaran> findAll() throws SQLException {
        List<Pembayaran> list = new ArrayList<>();
        String sql = SELECT_DASAR + "ORDER BY pb.id_pembayaran DESC";
        try (Connection conn = Database.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(petakan(rs));
            }
        }
        return list;
    }

    /** Satu transaksi pembayaran berdasarkan id, untuk cek sebelum cetak. */
    public Pembayaran findById(int idPembayaran) throws SQLException {
        String sql = SELECT_DASAR + "WHERE pb.id_pembayaran = ?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    private Pembayaran petakan(ResultSet rs) throws SQLException {
        Pembayaran pb = new Pembayaran();
        pb.setIdPembayaran(rs.getInt("id_pembayaran"));
        pb.setIdPendaftaran(rs.getInt("id_pendaftaran"));
        pb.setTanggalBayar(rs.getDate("tanggal_bayar"));
        pb.setNominal(rs.getBigDecimal("nominal"));
        pb.setMetode(rs.getString("metode"));
        pb.setStatus(rs.getString("status"));
        pb.setNim(rs.getString("nim"));
        pb.setNamaPeserta(rs.getString("nama_peserta"));
        pb.setNamaKelas(rs.getString("nama_kelas"));
        pb.setNamaKursus(rs.getString("nama_kursus"));
        return pb;
    }
}

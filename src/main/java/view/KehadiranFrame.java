package view;

import dao.KehadiranDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Kehadiran;
import model.PilihanPendaftaran;
import util.WindowManager;

/** Form Kehadiran peserta per pertemuan (UAS III). */
public class KehadiranFrame extends JFrame {

    private final KehadiranDAO dao = new KehadiranDAO();
    private final SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");

    private final JComboBox<PilihanPendaftaran> cbPendaftaran = new JComboBox<>();
    private final JSpinner spPertemuan =
            new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JSpinner spTanggal = new JSpinner(new SpinnerDateModel());
    private final JComboBox<String> cbStatus =
            new JComboBox<>(new String[]{"HADIR", "IZIN", "SAKIT", "ALPA"});
    private final JTextField txtKeterangan = new JTextField(30);

    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnReset = new JButton("Reset");

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "NIM", "Nama Peserta", "Kelas", "Pertemuan",
                "Tanggal", "Status", "Keterangan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    /** Data yang sedang tampil; urutannya sama dengan baris tabel. */
    private List<Kehadiran> data = new ArrayList<>();

    public KehadiranFrame() {
        setTitle("Kehadiran - SIKURSUS Desktop");
        setSize(850, 540);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        susunTampilan();
        pasangEvent();
        muatAwal();
        reset();
    }

    private void susunTampilan() {
        spTanggal.setEditor(new JSpinner.DateEditor(spTanggal, "dd/MM/yyyy"));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);

        JPanel form = new JPanel(new GridBagLayout());
        tambahBaris(form, 0, "Peserta/Pendaftaran", cbPendaftaran);
        tambahBaris(form, 1, "Pertemuan ke-", spPertemuan);
        tambahBaris(form, 2, "Tanggal", spTanggal);
        tambahBaris(form, 3, "Status", cbStatus);
        tambahBaris(form, 4, "Keterangan", txtKeterangan);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnReset);
        tambahBaris(form, 5, "", tombol);

        JLabel judul = new JLabel("KEHADIRAN PESERTA KURSUS", SwingConstants.CENTER);
        judul.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.add(judul, BorderLayout.NORTH);
        atas.add(form, BorderLayout.CENTER);

        JPanel utama = new JPanel(new BorderLayout(0, 10));
        utama.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        utama.add(atas, BorderLayout.NORTH);
        utama.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(utama);
    }

    private void tambahBaris(JPanel panel, int baris, String label,
            JComponent input) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = baris;
        c.insets = new Insets(3, 3, 3, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(input, c);
    }

    private void pasangEvent() {
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> reset());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }

    private void muatAwal() {
        try {
            dao.ensureSchema();
            for (PilihanPendaftaran p : dao.findPendaftaran()) {
                cbPendaftaran.addItem(p);
            }
            muatTabel();
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat data", ex);
        }
    }

    private void muatTabel() throws SQLException {
        data = dao.findAll();
        model.setRowCount(0);
        for (Kehadiran h : data) {
            model.addRow(new Object[]{
                h.getIdKehadiran(), h.getNim(), h.getNamaPeserta(),
                h.getNamaKelas(), h.getPertemuan(),
                format.format(h.getTanggal()), h.getStatus(),
                h.getKeterangan()});
        }
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        btnSimpan.setEnabled(baris < 0);
        btnUbah.setEnabled(baris >= 0);
        btnHapus.setEnabled(baris >= 0);
        if (baris < 0) {
            return;
        }
        Kehadiran h = data.get(baris);
        for (int i = 0; i < cbPendaftaran.getItemCount(); i++) {
            if (cbPendaftaran.getItemAt(i).getIdPendaftaran()
                    == h.getIdPendaftaran()) {
                cbPendaftaran.setSelectedIndex(i);
                break;
            }
        }
        spPertemuan.setValue(h.getPertemuan());
        spTanggal.setValue(h.getTanggal());
        cbStatus.setSelectedItem(h.getStatus());
        txtKeterangan.setText(h.getKeterangan() == null ? "" : h.getKeterangan());
    }

    /** Validasi isian; mengembalikan null jika belum benar. */
    private Kehadiran bacaForm() {
        PilihanPendaftaran p = (PilihanPendaftaran) cbPendaftaran.getSelectedItem();
        if (p == null) {
            peringatan("Pilih Peserta/Pendaftaran terlebih dahulu.");
            return null;
        }
        try {
            spPertemuan.commitEdit();
            spTanggal.commitEdit();
        } catch (ParseException ex) {
            peringatan("Isian Pertemuan atau Tanggal tidak valid.");
            return null;
        }
        String keterangan = txtKeterangan.getText().trim();
        if (keterangan.length() > 255) {
            peringatan("Keterangan maksimal 255 karakter.");
            return null;
        }
        Kehadiran h = new Kehadiran();
        h.setIdPendaftaran(p.getIdPendaftaran());
        h.setPertemuan((Integer) spPertemuan.getValue());
        h.setTanggal((Date) spTanggal.getValue());
        h.setStatus((String) cbStatus.getSelectedItem());
        h.setKeterangan(keterangan);
        return h;
    }

    private void simpan() {
        Kehadiran h = bacaForm();
        if (h == null) {
            return;
        }
        try {
            dao.insert(h);
            muatTabel();
            reset();
            info("Data kehadiran berhasil disimpan.");
        } catch (SQLException ex) {
            tampilkanError("Gagal menyimpan", ex);
        }
    }

    private void ubah() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih data yang akan diubah.");
            return;
        }
        int id = data.get(baris).getIdKehadiran();
        Kehadiran h = bacaForm();
        if (h == null) {
            return;
        }
        h.setIdKehadiran(id);
        try {
            boolean berhasil = dao.update(h);
            muatTabel();
            reset();
            info(berhasil ? "Data kehadiran berhasil diubah."
                    : "Data sudah tidak ada di database.");
        } catch (SQLException ex) {
            tampilkanError("Gagal mengubah", ex);
        }
    }

    private void hapus() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih data yang akan dihapus.");
            return;
        }
        int id = data.get(baris).getIdKehadiran();
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus data kehadiran ini?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            boolean berhasil = dao.delete(id);
            muatTabel();
            reset();
            info(berhasil ? "Data kehadiran berhasil dihapus."
                    : "Data sudah tidak ada di database.");
        } catch (SQLException ex) {
            tampilkanError("Gagal menghapus", ex);
        }
    }

    private void reset() {
        tabel.clearSelection();
        if (cbPendaftaran.getItemCount() > 0) {
            cbPendaftaran.setSelectedIndex(0);
        }
        spPertemuan.setValue(1);
        spTanggal.setValue(new Date());
        cbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan",
                JOptionPane.WARNING_MESSAGE);
    }

    private void tampilkanError(String judul, SQLException ex) {
        // 1062 = data ganda pada UNIQUE KEY MySQL
        String pesan = ex.getErrorCode() == 1062
                ? "Peserta ini sudah diabsen pada pertemuan tersebut."
                : ex.getMessage();
        JOptionPane.showMessageDialog(this, judul + ": " + pesan, "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void tampilkan() {
        WindowManager.open(KehadiranFrame.class, KehadiranFrame::new);
    }
}

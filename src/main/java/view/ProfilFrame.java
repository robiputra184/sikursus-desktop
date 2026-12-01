package view;

import dao.ProfileDAO;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import model.UserProfile;
import util.ImageUtil;
import util.ProfilValidator;
import util.UserSession;
import util.WindowManager;

/**
 * Halaman "Profil Saya" (UAS I).
 * Data diambil dari session user yang sedang login, bukan dari tabel.
 */
public class ProfilFrame extends JFrame {

    private static final int FOTO_BOX = 150;     // ukuran kotak preview
    private static final int FOTO_MAX_SIDE = 300; // sisi terpanjang yang disimpan

    // ================= WARNA (sama dengan PesertaFrame) =================
    private final Color warnaBackground = new Color(0, 255, 0);
    private final Color warnaBorder = new Color(0, 180, 0);
    private final Color warnaReadOnly = new Color(235, 235, 235);

    private final ProfileDAO dao = new ProfileDAO();
    private UserProfile profil;
    private byte[] fotoSaatIni;

    // Info akun (read-only)
    private JTextField txtUsername;
    private JTextField txtRole;
    private JTextField txtStatus;
    // Edit profil
    private JTextField txtNama;
    private JTextField txtEmail;
    private JTextField txtNoHp;
    private JLabel lblFoto;
    private JButton btnPilihFoto;
    private JButton btnHapusFoto;
    private JButton btnSimpan;
    // Ganti password
    private JPasswordField pwdLama;
    private JPasswordField pwdBaru;
    private JPasswordField pwdKonfirmasi;
    private JButton btnGantiPassword;
    private JCheckBox chkTampilPassword;
    private char echoAwal;

    public ProfilFrame() {
        setTitle("Profil Saya - SIKURSUS Desktop");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        initComponents();
        pack();
        setMinimumSize(new Dimension(720, getHeight()));
        setLocationRelativeTo(null);
        muatProfil();
    }

    // ================= UI =================
    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(warnaBackground);

        JLabel judul = new JLabel("Profil Saya", SwingConstants.CENTER);
        judul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        judul.setBorder(new EmptyBorder(10, 0, 5, 0));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(warnaBackground);
        content.setBorder(new EmptyBorder(5, 15, 15, 15));
        content.add(buildPanelProfil());
        content.add(Box.createRigidArea(new Dimension(0, 10)));
        content.add(buildPanelPassword());

        root.add(judul, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildPanelProfil() {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setBackground(warnaBackground);
        panel.setBorder(titled("Data Profil"));

        // ---- kiri: foto ----
        lblFoto = new JLabel("Belum ada foto", SwingConstants.CENTER);
        lblFoto.setPreferredSize(new Dimension(FOTO_BOX, FOTO_BOX));
        lblFoto.setMinimumSize(new Dimension(FOTO_BOX, FOTO_BOX));
        lblFoto.setMaximumSize(new Dimension(FOTO_BOX, FOTO_BOX));
        lblFoto.setOpaque(true);
        lblFoto.setBackground(Color.WHITE);
        lblFoto.setBorder(new LineBorder(warnaBorder, 2));

        btnPilihFoto = tombol("Pilih Foto");
        btnPilihFoto.addActionListener(e -> pilihFoto());
        btnHapusFoto = tombol("Hapus Foto");
        btnHapusFoto.addActionListener(e -> hapusFoto());

        JPanel panelFoto = new JPanel();
        panelFoto.setLayout(new BoxLayout(panelFoto, BoxLayout.Y_AXIS));
        panelFoto.setBackground(warnaBackground);
        panelFoto.setBorder(new EmptyBorder(5, 5, 5, 5));
        lblFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnPilihFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnHapusFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelFoto.add(lblFoto);
        panelFoto.add(Box.createRigidArea(new Dimension(0, 8)));
        panelFoto.add(btnPilihFoto);
        panelFoto.add(Box.createRigidArea(new Dimension(0, 4)));
        panelFoto.add(btnHapusFoto);

        // ---- kanan: form ----
        txtUsername = fieldReadOnly();
        txtRole = fieldReadOnly();
        txtStatus = fieldReadOnly();
        txtNama = new JTextField(25);
        txtEmail = new JTextField(25);
        txtNoHp = new JTextField(25);

        btnSimpan = tombol("Simpan Perubahan");
        btnSimpan.addActionListener(e -> simpanProfil());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(warnaBackground);
        int r = 0;
        tambahBaris(form, r++, "Username", txtUsername);
        tambahBaris(form, r++, "Role", txtRole);
        tambahBaris(form, r++, "Status Akun", txtStatus);
        tambahBaris(form, r++, "Nama Lengkap", txtNama);
        tambahBaris(form, r++, "Email", txtEmail);
        tambahBaris(form, r++, "No. HP", txtNoHp);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = r;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(8, 6, 4, 6);
        form.add(btnSimpan, gbc);

        panel.add(panelFoto, BorderLayout.WEST);
        panel.add(form, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildPanelPassword() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(warnaBackground);
        panel.setBorder(titled("Ganti Password"));

        pwdLama = new JPasswordField(25);
        pwdBaru = new JPasswordField(25);
        pwdKonfirmasi = new JPasswordField(25);
        echoAwal = pwdKonfirmasi.getEchoChar();
        btnGantiPassword = tombol("Ganti Password");
        btnGantiPassword.addActionListener(e -> gantiPassword());

        int r = 0;
        tambahBaris(panel, r++, "Password Lama", pwdLama);
        tambahBaris(panel, r++, "Password Baru", pwdBaru);
        tambahBaris(panel, r++, "Konfirmasi Password Baru", pwdKonfirmasi);

        chkTampilPassword = new JCheckBox("Tampilkan password");
        chkTampilPassword.setOpaque(false);
        chkTampilPassword.setFocusPainted(false);
        chkTampilPassword.addActionListener(e -> tampilkanPassword(
                chkTampilPassword.isSelected()));
        GridBagConstraints gbcChk = new GridBagConstraints();
        gbcChk.gridx = 1;
        gbcChk.gridy = r++;
        gbcChk.anchor = GridBagConstraints.WEST;
        gbcChk.insets = new Insets(0, 6, 0, 6);
        panel.add(chkTampilPassword, gbcChk);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = r;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(8, 6, 4, 6);
        panel.add(btnGantiPassword, gbc);
        return panel;
    }

    private void tambahBaris(JPanel p, int row, String label, JComponent input) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 6, 4, 6);
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        p.add(l, gbc);

        gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 6, 4, 6);
        p.add(input, gbc);
    }

    private JTextField fieldReadOnly() {
        JTextField f = new JTextField(25);
        f.setEditable(false);
        f.setBackground(warnaReadOnly);
        return f;
    }

    private JButton tombol(String teks) {
        JButton b = new JButton(teks);
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private TitledBorder titled(String judul) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                new LineBorder(warnaBorder, 2), judul);
        tb.setTitleFont(new Font("Segoe UI", Font.BOLD, 13));
        return tb;
    }

    // ================= LOGIKA =================

    /** Muat profil dari SESSION user yang sedang login. */
    private void muatProfil() {
        User user = UserSession.getCurrentUser();
        if (user == null) {
            JOptionPane.showMessageDialog(this,
                    "Session tidak ditemukan. Silakan login ulang.");
            aktifkanForm(false);
            return;
        }
        try {
            profil = dao.findById(user.getIdUser());
        } catch (SQLException ex) {
            tampilErrorDb(ex);
            aktifkanForm(false);
            return;
        }
        if (profil == null) {
            JOptionPane.showMessageDialog(this,
                    "Data user tidak ditemukan di database.",
                    "Profil", JOptionPane.WARNING_MESSAGE);
            aktifkanForm(false);
            return;
        }
        txtUsername.setText(profil.getUsername());
        txtRole.setText(profil.getRole());
        txtStatus.setText(profil.getStatusText());
        txtNama.setText(nvl(profil.getNamaLengkap()));
        txtEmail.setText(nvl(profil.getEmail()));
        txtNoHp.setText(nvl(profil.getNoHp()));
        fotoSaatIni = profil.getFoto();
        tampilkanFoto();
    }

    private void simpanProfil() {
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        String error = ProfilValidator.validasiProfil(nama, email, noHp);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error,
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        profil.setNamaLengkap(nama);
        profil.setEmail(email);
        profil.setNoHp(noHp);
        profil.setFoto(fotoSaatIni);
        try {
            if (dao.updateProfile(profil)) {
                JOptionPane.showMessageDialog(this,
                        "Profil berhasil disimpan.",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Profil gagal disimpan.",
                        "Gagal", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            tampilErrorDb(ex);
        }
    }

    /** Alur: password lama dicek -> password baru divalidasi -> di-hash -> simpan. */
    private void gantiPassword() {
        User user = UserSession.getCurrentUser();
        if (user == null) {
            return;
        }
        char[] lama = pwdLama.getPassword();
        char[] baru = pwdBaru.getPassword();
        char[] konfirmasi = pwdKonfirmasi.getPassword();
        try {
            if (lama.length == 0) {
                peringatan("Password lama wajib diisi.");
                pwdLama.requestFocus();
                return;
            }
            // 1) periksa password lama
            if (!dao.verifyPassword(user.getIdUser(), lama)) {
                peringatan("Password lama salah.");
                pwdLama.setText("");
                pwdLama.requestFocus();
                return;
            }
            // 2) validasi password baru
            String error = ProfilValidator.validasiPasswordBaru(
                    lama, baru, konfirmasi);
            if (error != null) {
                peringatan(error);
                return;
            }
            // 3) hash + update database
            if (dao.updatePassword(user.getIdUser(), baru)) {
                pwdLama.setText("");
                pwdBaru.setText("");
                pwdKonfirmasi.setText("");
                JOptionPane.showMessageDialog(this,
                        "Password berhasil diubah.\n"
                        + "Gunakan password baru saat login berikutnya.",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } else {
                peringatan("Password gagal diubah.");
            }
        } catch (SQLException ex) {
            tampilErrorDb(ex);
        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konfirmasi, '\0');
        }
    }

    /** true = password terlihat sebagai teks, false = disamarkan lagi. */
    private void tampilkanPassword(boolean tampil) {
        char echo = tampil ? (char) 0 : echoAwal;
        pwdLama.setEchoChar(echo);
        pwdBaru.setEchoChar(echo);
        pwdKonfirmasi.setEchoChar(echo);
    }

    private void pilihFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Pilih Foto Profil");
        fc.setFileFilter(new FileNameExtensionFilter(
                "Gambar (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = fc.getSelectedFile();
        try {
            fotoSaatIni = ImageUtil.resizeToPng(f, FOTO_MAX_SIDE);
            tampilkanFoto();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Foto Profil", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusFoto() {
        fotoSaatIni = null;
        tampilkanFoto();
    }

    private void tampilkanFoto() {
        ImageIcon icon = ImageUtil.toIcon(fotoSaatIni, FOTO_BOX - 6);
        lblFoto.setIcon(icon);
        lblFoto.setText(icon == null ? "Belum ada foto" : null);
    }

    private void aktifkanForm(boolean on) {
        txtNama.setEnabled(on);
        txtEmail.setEnabled(on);
        txtNoHp.setEnabled(on);
        pwdLama.setEnabled(on);
        pwdBaru.setEnabled(on);
        pwdKonfirmasi.setEnabled(on);
        btnPilihFoto.setEnabled(on);
        btnHapusFoto.setEnabled(on);
        btnSimpan.setEnabled(on);
        btnGantiPassword.setEnabled(on);
        chkTampilPassword.setEnabled(on);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan,
                "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    private void tampilErrorDb(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Tidak dapat mengakses database: " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    /** Dipanggil dari menu Dashboard. */
    public static void tampilkan() {
        WindowManager.open(ProfilFrame.class, ProfilFrame::new);
    }
}


package view;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.User;
import util.UserSession;
import java.net.URL;
import javax.swing.ImageIcon;
import report.ReportService;
import util.WindowManager;

public class DashboardFrame extends javax.swing.JFrame {
    private ImageIcon loadIcon(String path) {
    URL url = getClass().getResource(path);
    return url == null ? null : new ImageIcon(url);
}
    
    private void applySession() {
    User user = UserSession.getCurrentUser();

    if (user == null) {
        JOptionPane.showMessageDialog(this, 
            "Session tidak ditemukan. Silakan login ulang.");
        dispose();
        SwingUtilities.invokeLater(
            () -> new LoginFrame().setVisible(true));
        return;
    }

    lblUser.setText("User: " + user.getUsername());
    lblRole.setText("Role: " + user.getRole());

    boolean admin = user.isAdmin();

    // Hanya ADMIN yang bisa akses master ini
    miInstruktur.setEnabled(admin);
    miKursus.setEnabled(admin);
    miKelas.setEnabled(admin);

    // Semua role bisa akses ini
    miPeserta.setEnabled(true);
    menuTransaksi.setEnabled(true);
    menuLaporan.setEnabled(true);
}
    // UAS I: menu "Akun > Profil Saya" (ditambahkan di luar kode generated NetBeans)
    private void tambahMenuProfil() {
        javax.swing.JMenu menuAkun = new javax.swing.JMenu("Akun");
        javax.swing.JMenuItem miProfil = new javax.swing.JMenuItem("Profil Saya");
        miProfil.addActionListener(e -> ProfilFrame.tampilkan());
        menuAkun.add(miProfil);
        // disisipkan sebelum menu "Keluar"
        jMenuBar1.add(menuAkun, jMenuBar1.getMenuCount() - 1);
    }

       // UAS III: menu "Kehadiran" tersendiri di menu bar
    private void tambahMenuKehadiran() {
        javax.swing.JMenu menuKehadiran = new javax.swing.JMenu("Kehadiran");
        javax.swing.JMenuItem miKehadiran = new javax.swing.JMenuItem("Kelola Kehadiran");
        miKehadiran.addActionListener(e -> KehadiranFrame.tampilkan());
        menuKehadiran.add(miKehadiran);
        // diletakkan tepat setelah menu "Transaksi"
        jMenuBar1.add(menuKehadiran, jMenuBar1.getComponentIndex(menuTransaksi) + 1);
    }
    
    // Menyambungkan menu dashboard ke fitur (kode generated tidak diubah)
    private void lengkapiFitur() {
        pasangAksi(miInstruktur, () -> WindowManager.open(
                TabelCrudFrame.InstrukturData.class, TabelCrudFrame.InstrukturData::new));
        pasangAksi(miKursus, () -> WindowManager.open(
                TabelCrudFrame.KursusData.class, TabelCrudFrame.KursusData::new));
        pasangAksi(miKelas, () -> WindowManager.open(
                TabelCrudFrame.KelasData.class, TabelCrudFrame.KelasData::new));
        pasangAksi(miPendaftaran, () -> WindowManager.open(
                TabelCrudFrame.PendaftaranData.class, TabelCrudFrame.PendaftaranData::new));
        pasangAksi(miPembayaran, () -> WindowManager.open(
                TabelCrudFrame.PembayaranData.class, TabelCrudFrame.PembayaranData::new));
        pasangAksi(miLaporanPeserta, ReportService::tampilkanLaporanPeserta);
        pasangAksi(miLaporanPendaftaran, () -> WindowManager.open(
                PendaftaranFrame.class, PendaftaranFrame::new));
        pasangAksi(miLaporanPembayaran, () -> WindowManager.open(
                LaporanPembayaranFrame.class, LaporanPembayaranFrame::new));
        pasangAksi(miRefresh, () -> {
            applySession();
            tampilkanRingkasan();
        });
        tampilkanRingkasan();
    }

    // Mengganti aksi lama (pesan sementara / kosong) dengan aksi yang berfungsi
    private void pasangAksi(javax.swing.JMenuItem menu, Runnable aksi) {
        for (java.awt.event.ActionListener lama : menu.getActionListeners()) {
            menu.removeActionListener(lama);
        }
        menu.addActionListener(e -> aksi.run());
    }

    private void tampilkanRingkasan() {
        String sql = "SELECT (SELECT COUNT(*) FROM peserta), (SELECT COUNT(*) FROM instruktur), "
                + "(SELECT COUNT(*) FROM kursus), (SELECT COUNT(*) FROM kelas), "
                + "(SELECT COUNT(*) FROM pendaftaran)";
        try (java.sql.Connection c = config.Database.getConnection();
             java.sql.Statement s = c.createStatement();
             java.sql.ResultSet r = s.executeQuery(sql)) {
            r.next();
            jLabel2.setText("<html>Peserta: " + r.getInt(1) + " | Instruktur: " + r.getInt(2)
                    + " | Kursus: " + r.getInt(3) + "<br>Kelas: " + r.getInt(4)
                    + " | Pendaftaran: " + r.getInt(5) + "</html>");
        } catch (java.sql.SQLException ex) {
            jLabel2.setText("Ringkasan tidak tersedia (cek koneksi database)");
        }
    }

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DashboardFrame.class.getName());

    /**
     * Creates new form DashboardFrame
     */
    public DashboardFrame() {
        initComponents();
        setLocationRelativeTo(null);
         miPeserta.setIcon(loadIcon("/icons/peserta.png"));
         miInstruktur.setIcon(loadIcon("/icons/instruktur.png"));
         miKursus.setIcon(loadIcon("/icons/kursus.png"));
         miKelas.setIcon(loadIcon("/icons/kelas.png"));
        applySession();
        tambahMenuProfil();
        tambahMenuKehadiran();
        lengkapiFitur();
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        popupDashboard = new javax.swing.JPopupMenu();
        miTentang = new javax.swing.JMenuItem();
        miRefresh = new javax.swing.JMenuItem();
        jLabel1 = new javax.swing.JLabel();
        lblUser = new javax.swing.JLabel();
        lblRole = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        menuMaster = new javax.swing.JMenu();
        miPeserta = new javax.swing.JMenuItem();
        miInstruktur = new javax.swing.JMenuItem();
        miKursus = new javax.swing.JMenuItem();
        miKelas = new javax.swing.JMenuItem();
        menuTransaksi = new javax.swing.JMenu();
        miPendaftaran = new javax.swing.JMenuItem();
        miPembayaran = new javax.swing.JMenuItem();
        menuLaporan = new javax.swing.JMenu();
        miLaporanPeserta = new javax.swing.JMenuItem();
        miLaporanPendaftaran = new javax.swing.JMenuItem();
        miLaporanPembayaran = new javax.swing.JMenuItem();
        menuKeluar = new javax.swing.JMenu();
        miLogout = new javax.swing.JMenuItem();
        jSeparator2 = new javax.swing.JPopupMenu.Separator();
        miTutup = new javax.swing.JMenuItem();

        miTentang.setText("Tentang Aplikasi");
        miTentang.addActionListener(this::miTentangActionPerformed);
        popupDashboard.add(miTentang);

        miRefresh.setText("Refresh");
        popupDashboard.add(miRefresh);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Dashboard - SIKURSUS Desktop");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 3, 18)); // NOI18N
        jLabel1.setText("SIKURSUS Desktop");

        lblUser.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblUser.setText("User: Admin");

        lblRole.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblRole.setText("Role: Admin");

        jPanel1.setComponentPopupMenu(popupDashboard);

        jLabel2.setText("Area dashboard / Ringkasan Aplikasi");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(291, 291, 291)
                .addComponent(jLabel2)
                .addContainerGap(303, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(128, 128, 128)
                .addComponent(jLabel2)
                .addContainerGap(166, Short.MAX_VALUE))
        );

        jMenuBar1.setBackground(new java.awt.Color(51, 255, 51));
        jMenuBar1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        menuMaster.setText("Master");

        miPeserta.setText("Peserta");
        miPeserta.addActionListener(this::miPesertaActionPerformed);
        menuMaster.add(miPeserta);

        miInstruktur.setText("Instruktur");
        miInstruktur.addActionListener(this::miInstrukturActionPerformed);
        menuMaster.add(miInstruktur);

        miKursus.setText("Kursus");
        miKursus.addActionListener(this::miKursusActionPerformed);
        menuMaster.add(miKursus);

        miKelas.setText("Kelas");
        miKelas.addActionListener(this::miKelasActionPerformed);
        menuMaster.add(miKelas);

        jMenuBar1.add(menuMaster);

        menuTransaksi.setText("Transaksi");

        miPendaftaran.setText("Pendaftaran");
        miPendaftaran.addActionListener(this::miPendaftaranActionPerformed);
        menuTransaksi.add(miPendaftaran);

        miPembayaran.setText("Pembayaran");
        miPembayaran.addActionListener(this::miPembayaranActionPerformed);
        menuTransaksi.add(miPembayaran);

        jMenuBar1.add(menuTransaksi);

        menuLaporan.setText("Laporan");

        miLaporanPeserta.setText("Laporan Peserta");
        miLaporanPeserta.addActionListener(this::miLaporanPesertaActionPerformed);
        menuLaporan.add(miLaporanPeserta);

        miLaporanPendaftaran.setText("Laporan Pendaftaran");
        miLaporanPendaftaran.addActionListener(this::miLaporanPendaftaranActionPerformed);
        menuLaporan.add(miLaporanPendaftaran);

        miLaporanPembayaran.setText("Laporan Pembayaran");
        miLaporanPembayaran.addActionListener(this::miLaporanPembayaranActionPerformed);
        menuLaporan.add(miLaporanPembayaran);

        jMenuBar1.add(menuLaporan);

        menuKeluar.setText("Keluar");

        miLogout.setText("Logout");
        miLogout.addActionListener(this::miLogoutActionPerformed);
        menuKeluar.add(miLogout);
        menuKeluar.add(jSeparator2);

        miTutup.setText("Tutup");
        miTutup.addActionListener(this::miTutupActionPerformed);
        menuKeluar.add(miTutup);

        jMenuBar1.add(menuKeluar);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(51, 51, 51)
                        .addComponent(jLabel1)
                        .addGap(326, 326, 326)
                        .addComponent(lblUser)
                        .addGap(41, 41, 41)
                        .addComponent(lblRole))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(78, 78, 78)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(91, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(lblUser)
                    .addComponent(lblRole))
                .addGap(44, 44, 44)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(171, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void miInstrukturActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miInstrukturActionPerformed
    WindowManager.open(InstrukturFrame.class, InstrukturFrame::new);    
    }//GEN-LAST:event_miInstrukturActionPerformed

    private void miKursusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miKursusActionPerformed
    WindowManager.open(KursusFrame.class, KursusFrame::new);        
    }//GEN-LAST:event_miKursusActionPerformed

    private void miLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miLogoutActionPerformed
    int pilihan = JOptionPane.showConfirmDialog(this,
    "Logout dari aplikasi?",
    "Konfirmasi Logout",
    JOptionPane.YES_NO_OPTION);
    if (pilihan == JOptionPane.YES_OPTION) {
    WindowManager.closeAll();
    UserSession.clear();
    dispose();
    SwingUtilities.invokeLater(
    () -> new LoginFrame().setVisible(true));
}
            
    }//GEN-LAST:event_miLogoutActionPerformed

    private void miPesertaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miPesertaActionPerformed
    WindowManager.open(PesertaFrame.class, PesertaFrame::new);        
    }//GEN-LAST:event_miPesertaActionPerformed

    private void miKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miKelasActionPerformed
    WindowManager.open(KelasFrame.class, KelasFrame::new);        
    }//GEN-LAST:event_miKelasActionPerformed

    private void miPendaftaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miPendaftaranActionPerformed
    JOptionPane.showMessageDialog(this,
    "Modul Pendaftaran sedang dikembangkan pada tahap project berikutnya.");        
    }//GEN-LAST:event_miPendaftaranActionPerformed

    private void miPembayaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miPembayaranActionPerformed
    PembayaranFrame.tampilkan(); // UAS II: Fitur Kuitansi Jasper Per Pembayaran
    }//GEN-LAST:event_miPembayaranActionPerformed

    private void miLaporanPesertaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miLaporanPesertaActionPerformed
    JOptionPane.showMessageDialog(this,
    "Modul laporan diaktifkan pada Pertemuan 12 dengan Jaspersoft Studio.");
    }//GEN-LAST:event_miLaporanPesertaActionPerformed

    private void miLaporanPendaftaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miLaporanPendaftaranActionPerformed
        
    }//GEN-LAST:event_miLaporanPendaftaranActionPerformed

    private void miTutupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miTutupActionPerformed
    int pilihan = JOptionPane.showConfirmDialog(this,
    "Tutup aplikasi SIKURSUS?",
    "Konfirmasi",
    JOptionPane.YES_NO_OPTION);
    if (pilihan == JOptionPane.YES_OPTION) {
    System.exit(0);
     }        
    }//GEN-LAST:event_miTutupActionPerformed

    private void miTentangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miTentangActionPerformed
    JOptionPane.showMessageDialog(this,
    "SIKURSUS Desktop\nProject PBO - Program Studi Informatika");        
    }//GEN-LAST:event_miTentangActionPerformed

    private void miLaporanPembayaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miLaporanPembayaranActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_miLaporanPembayaranActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new DashboardFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPopupMenu.Separator jSeparator2;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblUser;
    private javax.swing.JMenu menuKeluar;
    private javax.swing.JMenu menuLaporan;
    private javax.swing.JMenu menuMaster;
    private javax.swing.JMenu menuTransaksi;
    private javax.swing.JMenuItem miInstruktur;
    private javax.swing.JMenuItem miKelas;
    private javax.swing.JMenuItem miKursus;
    private javax.swing.JMenuItem miLaporanPembayaran;
    private javax.swing.JMenuItem miLaporanPendaftaran;
    private javax.swing.JMenuItem miLaporanPeserta;
    private javax.swing.JMenuItem miLogout;
    private javax.swing.JMenuItem miPembayaran;
    private javax.swing.JMenuItem miPendaftaran;
    private javax.swing.JMenuItem miPeserta;
    private javax.swing.JMenuItem miRefresh;
    private javax.swing.JMenuItem miTentang;
    private javax.swing.JMenuItem miTutup;
    private javax.swing.JPopupMenu popupDashboard;
    // End of variables declaration//GEN-END:variables
}

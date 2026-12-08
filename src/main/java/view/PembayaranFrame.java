package view;

import dao.PembayaranDAO;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.Pembayaran;
import report.ReportService;
import util.WindowManager;

/**
 * Halaman Pembayaran (UAS II).
 * Menampilkan semua transaksi pembayaran dan mencetak kuitansi
 * untuk SATU transaksi yang dipilih di JTable.
 *
 * Catatan: semua SQL diambil lewat PembayaranDAO, tidak ada SQL
 * langsung di JFrame ini (sesuai Petunjuk Umum UAS no. 8).
 */
public class PembayaranFrame extends JFrame {

    private static final DecimalFormat RUPIAH = new DecimalFormat(
            "'Rp'#,##0", new DecimalFormatSymbols(new Locale("id", "ID")));
    private static final SimpleDateFormat TANGGAL = new SimpleDateFormat(
            "dd/MM/yyyy");

    private final PembayaranDAO dao = new PembayaranDAO();

    private JTable tblPembayaran;
    private DefaultTableModel tableModel;
    private JButton btnCetakKuitansi;
    private JButton btnRefresh;
    private JButton btnTutup;

    public PembayaranFrame() {
        setTitle("Pembayaran - SIKURSUS Desktop");
        setSize(820, 450);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        layoutComponents();
        setupEventListeners();

        muatDataPembayaran();
    }

    private void initComponents() {
        // Kolom Tanggal & Nominal menyimpan objek Date/BigDecimal yang asli
        // (bukan teks yang sudah diformat), supaya urutan saat sorting
        // benar berdasarkan nilai, bukan berdasarkan urutan huruf.
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Tanggal", "NIM", "Nama Peserta",
                    "Kursus", "Kelas", "Nominal", "Metode", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0:
                        return Integer.class;
                    case 1:
                        return java.util.Date.class;
                    case 6:
                        return BigDecimal.class;
                    default:
                        return String.class;
                }
            }
        };

        tblPembayaran = new JTable(tableModel);
        tblPembayaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPembayaran.getTableHeader().setReorderingAllowed(false);

        // Fitur sorting: klik header kolom untuk mengurutkan,
        // klik lagi untuk membalik urutan (ascending/descending).
        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(tableModel);
        tblPembayaran.setRowSorter(sorter);

        tblPembayaran.getColumnModel().getColumn(1)
                .setCellRenderer(rendererTanggal());
        tblPembayaran.getColumnModel().getColumn(6)
                .setCellRenderer(rendererNominal());

        btnCetakKuitansi = new JButton("Cetak Kuitansi");
        btnRefresh = new JButton("Refresh");
        btnTutup = new JButton("Tutup");
    }

    private void layoutComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblTitle = new JLabel("DATA PEMBAYARAN KURSUS", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(tblPembayaran);
        scrollPane.setPreferredSize(new Dimension(780, 300));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.add(btnCetakKuitansi);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnTutup);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void setupEventListeners() {
        btnCetakKuitansi.addActionListener(e -> btnCetakKuitansiActionPerformed());
        btnRefresh.addActionListener(e -> muatDataPembayaran());
        btnTutup.addActionListener(e -> this.dispose());
    }

    /** Ambil semua transaksi pembayaran lewat DAO lalu tampilkan di JTable. */
    private void muatDataPembayaran() {
        tableModel.setRowCount(0);
        try {
            List<Pembayaran> list = dao.findAll();
            for (Pembayaran pb : list) {
                tableModel.addRow(new Object[]{
                    pb.getIdPembayaran(),
                    pb.getTanggalBayar(),
                    pb.getNim(),
                    pb.getNamaPeserta(),
                    pb.getNamaKursus(),
                    pb.getNamaKelas(),
                    pb.getNominal(),
                    pb.getMetode(),
                    pb.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data pembayaran: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Alur sesuai soal:
     * Pilih satu baris -> klik Cetak Kuitansi -> ambil id_pembayaran
     * -> kirim ke JasperReports -> tampilkan kuitansi pembayaran tersebut.
     */
    private void btnCetakKuitansiActionPerformed() {
        int row = tblPembayaran.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu data pembayaran terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idPembayaran = Integer.parseInt(
                tblPembayaran.getValueAt(row, 0).toString());

        ReportService.cetakKuitansiPembayaran(idPembayaran);
    }

    /** Tetap tampil "07/12/2026" di layar, walau nilai aslinya java.sql.Date. */
    private static DefaultTableCellRenderer rendererTanggal() {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? ""
                        : TANGGAL.format((java.util.Date) value));
            }
        };
        r.setHorizontalAlignment(SwingConstants.CENTER);
        return r;
    }

    /** Tetap tampil "Rp500.000" di layar, walau nilai aslinya BigDecimal. */
    private static DefaultTableCellRenderer rendererNominal() {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? ""
                        : RUPIAH.format((BigDecimal) value));
            }
        };
        r.setHorizontalAlignment(SwingConstants.RIGHT);
        return r;
    }

    /** Dipanggil dari menu Dashboard (Transaksi > Pembayaran). */
    public static void tampilkan() {
        WindowManager.open(PembayaranFrame.class, PembayaranFrame::new);
    }
}

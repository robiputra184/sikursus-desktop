package view;

import config.Database;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import report.ReportService;

/** Form kelola data (tambah, ubah, hapus, cari) untuk data master dan transaksi. */
public class TabelCrudFrame extends JFrame {
    public static class InstrukturData extends TabelCrudFrame { public InstrukturData() { super("instruktur", "Master Instruktur"); } }
    public static class KursusData extends TabelCrudFrame { public KursusData() { super("kursus", "Master Kursus"); } }
    public static class KelasData extends TabelCrudFrame { public KelasData() { super("kelas", "Master Kelas"); } }
    public static class PendaftaranData extends TabelCrudFrame { public PendaftaranData() { super("pendaftaran", "Transaksi Pendaftaran"); } }
    public static class PembayaranData extends TabelCrudFrame { public PembayaranData() { super("pembayaran", "Transaksi Pembayaran"); } }

    private enum Jenis { PILIHAN, RELASI, TANGGAL, WAKTU, UANG, ANGKA, TEKS }

    private static class Kolom {
        String nama, label, bawaan;
        Jenis jenis;
        boolean wajib, punyaDefault;
        JComponent input;
    }

    /** Pilihan pada ComboBox: menyimpan nilai database, menampilkan keterangan. */
    private static class Item {
        final String id, label;
        Item(String id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    private static final Map<String, String> LABEL = new HashMap<>();
    static {
        String[][] daftar = {
            {"nim", "NIM"}, {"nidn", "NIDN"}, {"nip", "NIP"}, {"nik", "NIK"},
            {"email", "Email"}, {"no_hp", "No. HP"}, {"prodi", "Program Studi"},
            {"id_peserta", "Peserta"}, {"id_instruktur", "Instruktur"},
            {"id_kursus", "Kursus"}, {"id_kelas", "Kelas"},
            {"id_pendaftaran", "Peserta Terdaftar"},
            {"biaya", "Biaya Kursus"}, {"metode", "Metode Pembayaran"},
        };
        for (String[] d : daftar) LABEL.put(d[0], d[1]);
    }

    private final String tabel, judul;
    private final List<Kolom> kolom = new ArrayList<>();
    /** Kunci dan nilai asli tiap baris, urutannya sama dengan model tabel. */
    private final List<String> daftarId = new ArrayList<>();
    private final List<String[]> daftarNilai = new ArrayList<>();
    private String namaKunci;
    private String idTerpilih;
    private boolean sedangMengisi;

    private DefaultTableModel model;
    private JTable grid;
    private TableRowSorter<DefaultTableModel> sorter;
    private final JTextField txtCari = new JTextField(22);
    private final JLabel lblJumlah = new JLabel();
    private final JLabel lblMode = new JLabel();
    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnHapus = new JButton("Hapus");
    private JButton btnCetak;

    protected TabelCrudFrame(String tabel, String judul) {
        this.tabel = tabel;
        this.judul = judul;
        setTitle(judul + " - SIKURSUS Desktop");
        setSize(940, 620);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        boolean siap = bacaStruktur();
        susunTampilan();
        if (siap) {
            muatPilihan();
            muat();
        } else {
            btnSimpan.setEnabled(false);
        }
        kosongkan();
    }

    // ------------------------------------------------------------ struktur

    private boolean bacaStruktur() {
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SHOW COLUMNS FROM `" + tabel + "`")) {
            while (rs.next()) {
                String nama = rs.getString("Field");
                String tipeAsli = rs.getString("Type");
                String tipe = tipeAsli.toLowerCase();
                String extra = rs.getString("Extra").toLowerCase();
                boolean pk = "PRI".equals(rs.getString("Key"));
                if (pk) namaKunci = nama;
                // nomor otomatis dan catatan waktu sistem tidak perlu ditampilkan
                if (pk && extra.contains("auto_increment")) continue;
                if (nama.matches("(?i)(created|updated|deleted)_(at|on)|dibuat_pada|diubah_pada")) continue;

                Kolom k = new Kolom();
                k.nama = nama;
                k.bawaan = rs.getString("Default");
                k.punyaDefault = k.bawaan != null || extra.contains("default");
                k.wajib = !"YES".equals(rs.getString("Null"));
                k.jenis = tentukanJenis(nama, tipe, pk);
                k.label = buatLabel(nama, k.jenis);
                k.input = buatInput(k, tipeAsli);
                kolom.add(k);
            }
            return true;
        } catch (SQLException ex) {
            galat("Gagal membuka " + judul + ".", ex);
            return false;
        }
    }

    private Jenis tentukanJenis(String nama, String tipe, boolean pk) {
        if (!pk && nama.startsWith("id_")) return Jenis.RELASI;
        if (tipe.startsWith("enum(")) return Jenis.PILIHAN;
        if (tipe.equals("date")) return Jenis.TANGGAL;
        if (tipe.startsWith("datetime") || tipe.startsWith("timestamp")) return Jenis.WAKTU;
        if (tipe.matches("(tinyint|smallint|mediumint|int|bigint|decimal|float|double|year).*")) {
            return nama.matches("(?i).*(biaya|nominal|harga|honor|tarif|gaji|bayar).*") ? Jenis.UANG : Jenis.ANGKA;
        }
        return Jenis.TEKS;
    }

    /** Mengubah nama teknis menjadi judul yang enak dibaca. */
    private String buatLabel(String nama, Jenis jenis) {
        String label = LABEL.get(nama.toLowerCase());
        if (label == null && nama.equalsIgnoreCase("nama")) {
            label = "Nama " + Character.toUpperCase(tabel.charAt(0)) + tabel.substring(1);
        }
        if (label == null) {
            StringBuilder sb = new StringBuilder();
            for (String kata : nama.replaceFirst("^id_", "").split("_")) {
                if (kata.isEmpty()) continue;
                if (sb.length() > 0) sb.append(' ');
                if (kata.equalsIgnoreCase("no")) sb.append("No.");
                else if (kata.equalsIgnoreCase("hp")) sb.append("HP");
                else if (kata.equalsIgnoreCase("tgl")) sb.append("Tanggal");
                else if (kata.equalsIgnoreCase("jml")) sb.append("Jumlah");
                else sb.append(Character.toUpperCase(kata.charAt(0))).append(kata.substring(1).toLowerCase());
            }
            label = sb.toString();
        }
        return jenis == Jenis.UANG ? label + " (Rp)" : label;
    }

    private JComponent buatInput(Kolom k, String tipeAsli) {
        if (k.jenis == Jenis.RELASI) return new JComboBox<Item>();
        if (k.jenis == Jenis.PILIHAN) {
            JComboBox<Item> box = new JComboBox<>();
            for (String v : tipeAsli.substring(6, tipeAsli.length() - 2).split("','")) {
                String teks = v;
                if (k.nama.equalsIgnoreCase("jenis_kelamin")) {
                    if (v.equals("L")) teks = "Laki-laki";
                    if (v.equals("P")) teks = "Perempuan";
                }
                box.addItem(new Item(v, teks));
            }
            return box;
        }
        if (k.jenis == Jenis.TANGGAL && k.wajib) {
            JSpinner spinner = new JSpinner(new SpinnerDateModel());
            spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
            return spinner;
        }
        JTextField field = new JTextField();
        if (k.jenis == Jenis.TANGGAL) field.setToolTipText("Format: tanggal/bulan/tahun, contoh 25/11/2026");
        if (k.jenis == Jenis.WAKTU) field.setToolTipText("Contoh: 25/11/2026 14:30");
        if (k.jenis == Jenis.UANG) field.setToolTipText("Contoh: 500000 atau 500.000");
        return field;
    }

    // ------------------------------------------------------------ tampilan

    private void susunTampilan() {
        JLabel lblJudul = new JLabel(judul.toUpperCase(), SwingConstants.CENTER);
        lblJudul.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Formulir"));
        int perBaris = kolom.size() > 3 ? 2 : 1;
        for (int i = 0; i < kolom.size(); i++) {
            Kolom k = kolom.get(i);
            GridBagConstraints g = new GridBagConstraints();
            g.gridx = (i % perBaris) * 2;
            g.gridy = i / perBaris;
            g.insets = new Insets(4, 10, 4, 6);
            g.anchor = GridBagConstraints.WEST;
            form.add(new JLabel(k.label + (k.wajib && !k.punyaDefault ? " *" : "")), g);
            g.gridx++;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            k.input.setPreferredSize(new Dimension(230, 26));
            form.add(k.input, g);
        }

        btnSimpan.addActionListener(e -> simpan());
        btnHapus.addActionListener(e -> hapus());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        tambahTombol(tombol, "Baru", this::kosongkan);
        tombol.add(btnSimpan);
        tombol.add(btnHapus);
        tambahTombol(tombol, "Muat Ulang", () -> { muatPilihan(); muat(); kosongkan(); });
        if (tabel.equals("pembayaran")) {
            btnCetak = tambahTombol(tombol, "Cetak Kuitansi",
                    () -> ReportService.cetakKuitansiPembayaran(Integer.parseInt(idTerpilih)));
            tambahTombol(tombol, "Daftar Pembayaran", () -> PembayaranFrame.tampilkan());
        } else if (tabel.equals("pendaftaran")) {
            btnCetak = tambahTombol(tombol, "Cetak Bukti",
                    () -> ReportService.cetakPendaftaran(Integer.parseInt(idTerpilih)));
        }
        tambahTombol(tombol, "Tutup", this::dispose);

        lblMode.setFont(lblMode.getFont().deriveFont(Font.ITALIC));
        lblMode.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        JPanel barisTombol = new JPanel(new BorderLayout());
        barisTombol.add(tombol, BorderLayout.CENTER);
        barisTombol.add(lblMode, BorderLayout.SOUTH);

        JPanel cari = new JPanel(new BorderLayout(8, 0));
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        kiri.add(new JLabel("Cari:"));
        kiri.add(txtCari);
        cari.add(kiri, BorderLayout.WEST);
        cari.add(lblJumlah, BorderLayout.EAST);

        JPanel atas = new JPanel(new BorderLayout(0, 8));
        atas.add(lblJudul, BorderLayout.NORTH);
        atas.add(form, BorderLayout.CENTER);
        JPanel bawahForm = new JPanel(new BorderLayout(0, 6));
        bawahForm.add(barisTombol, BorderLayout.NORTH);
        bawahForm.add(cari, BorderLayout.SOUTH);
        atas.add(bawahForm, BorderLayout.SOUTH);

        susunTabel();

        JPanel utama = new JPanel(new BorderLayout(0, 8));
        utama.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        utama.add(atas, BorderLayout.NORTH);
        utama.add(new JScrollPane(grid), BorderLayout.CENTER);
        add(utama);

        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { saring(); }
            @Override public void removeUpdate(DocumentEvent e) { saring(); }
            @Override public void changedUpdate(DocumentEvent e) { saring(); }
        });
        pasangBiayaOtomatis();
    }

    private void susunTabel() {
        List<String> judulKolom = new ArrayList<>();
        judulKolom.add("No.");
        for (Kolom k : kolom) judulKolom.add(k.label);

        model = new DefaultTableModel(judulKolom.toArray(), 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                if (c == 0) return Object.class;
                Jenis j = kolom.get(c - 1).jenis;
                if (j == Jenis.TANGGAL || j == Jenis.WAKTU) return java.util.Date.class;
                if (j == Jenis.UANG || j == Jenis.ANGKA) return BigDecimal.class;
                return String.class;
            }
        };
        grid = new JTable(model);
        grid.setRowHeight(22);
        grid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        grid.getTableHeader().setReorderingAllowed(false);
        sorter = new TableRowSorter<>(model);
        sorter.setSortable(0, false);
        grid.setRowSorter(sorter);

        DefaultTableCellRenderer nomor = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean fokus, int baris, int kol) {
                return super.getTableCellRendererComponent(t, baris + 1, sel, fokus, baris, kol);
            }
        };
        nomor.setHorizontalAlignment(SwingConstants.CENTER);
        grid.getColumnModel().getColumn(0).setCellRenderer(nomor);
        grid.getColumnModel().getColumn(0).setMaxWidth(50);

        for (int i = 0; i < kolom.size(); i++) {
            final Kolom k = kolom.get(i);
            DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
                @Override protected void setValue(Object v) { setText(tampil(k, v)); }
            };
            if (k.jenis == Jenis.UANG || k.jenis == Jenis.ANGKA) r.setHorizontalAlignment(SwingConstants.RIGHT);
            if (k.jenis == Jenis.TANGGAL || k.jenis == Jenis.WAKTU) r.setHorizontalAlignment(SwingConstants.CENTER);
            grid.getColumnModel().getColumn(i + 1).setCellRenderer(r);
            if (k.jenis == Jenis.RELASI) grid.getColumnModel().getColumn(i + 1).setPreferredWidth(220);
        }
        grid.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pilihBaris();
        });
    }

    private JButton tambahTombol(JPanel p, String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        p.add(b);
        return b;
    }

    /** Pembayaran baru: nominal terisi sesuai biaya kursus peserta, tetap bisa diubah. */
    private void pasangBiayaOtomatis() {
        if (!tabel.equals("pembayaran")) return;
        Kolom daftar = cariKolom("id_pendaftaran");
        Kolom nominal = cariKolom("nominal");
        if (daftar == null || nominal == null) return;
        JComboBox<?> box = (JComboBox<?>) daftar.input;
        box.addActionListener(e -> {
            Item item = (Item) box.getSelectedItem();
            if (sedangMengisi || idTerpilih != null || item == null) return;
            String sql = "SELECT krs.biaya FROM pendaftaran p "
                    + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                    + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                    + "WHERE p.id_pendaftaran = ?";
            try (Connection c = Database.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, item.id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) isi(nominal, rs.getString(1));
                }
            } catch (SQLException ex) {
                ex.printStackTrace(); // nominal tetap bisa diketik manual
            }
        });
    }

    private Kolom cariKolom(String nama) {
        for (Kolom k : kolom) if (k.nama.equalsIgnoreCase(nama)) return k;
        return null;
    }

    // ------------------------------------------------------------ data

    /** Mengisi ComboBox relasi dengan nama, bukan nomor id. */
    private void muatPilihan() {
        sedangMengisi = true;
        for (Kolom k : kolom) {
            if (k.jenis != Jenis.RELASI) continue;
            @SuppressWarnings("unchecked")
            JComboBox<Item> box = (JComboBox<Item>) k.input;
            box.removeAllItems();
            try (Connection c = Database.getConnection();
                 Statement s = c.createStatement();
                 ResultSet rs = s.executeQuery(queryRelasi(k.nama.substring(3)))) {
                ResultSetMetaData m = rs.getMetaData();
                while (rs.next()) {
                    StringBuilder teks = new StringBuilder();
                    int jumlah = 0;
                    for (int i = 2; i <= m.getColumnCount() && jumlah < 2; i++) {
                        if (rs.getString(i) == null || !m.getColumnTypeName(i).matches("(?i).*(CHAR|TEXT).*")) continue;
                        if (jumlah++ > 0) teks.append(" - ");
                        teks.append(rs.getString(i));
                    }
                    box.addItem(new Item(rs.getString(1), jumlah == 0 ? rs.getString(1) : teks.toString()));
                }
            } catch (SQLException ex) {
                galat("Gagal memuat pilihan " + k.label + ".", ex);
            }
            box.setSelectedIndex(-1);
        }
        sedangMengisi = false;
    }

    /** Kolom pertama = id, kolom berikutnya = keterangan yang ditampilkan. */
    private String queryRelasi(String relasi) {
        switch (relasi) {
            case "peserta":
                return "SELECT id_peserta, nim, nama FROM peserta ORDER BY nama";
            case "instruktur":
                return "SELECT id_instruktur, nama FROM instruktur ORDER BY nama";
            case "kursus":
                return "SELECT id_kursus, nama_kursus FROM kursus ORDER BY nama_kursus";
            case "kelas":
                return "SELECT k.id_kelas, k.nama_kelas, r.nama_kursus FROM kelas k "
                        + "LEFT JOIN kursus r ON k.id_kursus = r.id_kursus ORDER BY k.nama_kelas";
            case "pendaftaran":
                return "SELECT p.id_pendaftaran, CONCAT(ps.nim, ' - ', ps.nama), k.nama_kelas "
                        + "FROM pendaftaran p "
                        + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                        + "INNER JOIN kelas k ON p.id_kelas = k.id_kelas ORDER BY ps.nama";
            default:
                return "SELECT * FROM `" + relasi + "`";
        }
    }

    private void muat() {
        sedangMengisi = true;
        model.setRowCount(0);
        daftarId.clear();
        daftarNilai.clear();
        String sql = "SELECT * FROM `" + tabel + "`"
                + (namaKunci == null ? "" : " ORDER BY `" + namaKunci + "` DESC");
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                String[] asli = new String[kolom.size()];
                Object[] baris = new Object[kolom.size() + 1];
                for (int i = 0; i < kolom.size(); i++) {
                    asli[i] = rs.getString(kolom.get(i).nama);
                    baris[i + 1] = keSel(kolom.get(i), asli[i]);
                }
                daftarId.add(namaKunci == null ? null : rs.getString(namaKunci));
                daftarNilai.add(asli);
                model.addRow(baris);
            }
        } catch (SQLException ex) {
            galat("Gagal memuat data.", ex);
        }
        sedangMengisi = false;
        hitung();
    }

    /** Nilai database menjadi isi sel tabel (tetap bisa diurutkan dengan benar). */
    private Object keSel(Kolom k, String v) {
        if (v == null) return null;
        switch (k.jenis) {
            case TANGGAL:
                return urai("yyyy-MM-dd", v);
            case WAKTU:
                return urai("yyyy-MM-dd HH:mm", v.substring(0, Math.min(16, v.length())));
            case UANG:
            case ANGKA:
                return new BigDecimal(v);
            case RELASI:
            case PILIHAN:
                Item item = cariItem((JComboBox<?>) k.input, v);
                return item == null ? "-" : item.label;
            default:
                // jam ditampilkan tanpa detik
                return v.matches("\\d{2}:\\d{2}:00") ? v.substring(0, 5) : v;
        }
    }

    private String tampil(Kolom k, Object v) {
        if (v == null) return "";
        if (k.jenis == Jenis.TANGGAL) return new SimpleDateFormat("dd/MM/yyyy").format((java.util.Date) v);
        if (k.jenis == Jenis.WAKTU) return new SimpleDateFormat("dd/MM/yyyy HH:mm").format((java.util.Date) v);
        if (k.jenis == Jenis.UANG) return "Rp" + formatUang((BigDecimal) v);
        return v.toString();
    }

    private static String formatUang(BigDecimal v) {
        return new DecimalFormat("#,##0.##", new DecimalFormatSymbols(new Locale("id", "ID"))).format(v);
    }

    /** Mengurai tanggal secara ketat; null jika tidak valid. */
    private static java.util.Date urai(String pola, String teks) {
        SimpleDateFormat f = new SimpleDateFormat(pola);
        f.setLenient(false);
        ParsePosition posisi = new ParsePosition(0);
        java.util.Date hasil = f.parse(teks, posisi);
        return posisi.getIndex() == teks.length() ? hasil : null;
    }

    private void saring() {
        String kata = txtCari.getText().trim().toLowerCase();
        sorter.setRowFilter(kata.isEmpty() ? null : new RowFilter<DefaultTableModel, Integer>() {
            @Override public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> baris) {
                for (int i = 0; i < kolom.size(); i++) {
                    if (tampil(kolom.get(i), baris.getValue(i + 1)).toLowerCase().contains(kata)) return true;
                }
                return false;
            }
        });
        hitung();
    }

    private void hitung() {
        int semua = model.getRowCount(), tampak = grid.getRowCount();
        if (semua == 0) lblJumlah.setText("Belum ada data");
        else if (tampak == semua) lblJumlah.setText(semua + " data");
        else lblJumlah.setText(tampak + " dari " + semua + " data");
    }

    // ------------------------------------------------------------ formulir

    private static Item cariItem(JComboBox<?> box, String id) {
        for (int i = 0; i < box.getItemCount(); i++) {
            Item item = (Item) box.getItemAt(i);
            if (item.id.equalsIgnoreCase(id)) return item;
        }
        return null;
    }

    private void isi(Kolom k, String v) {
        if (k.input instanceof JComboBox) {
            JComboBox<?> box = (JComboBox<?>) k.input;
            Item item = v == null ? null : cariItem(box, v);
            if (item == null) box.setSelectedIndex(-1);
            else box.setSelectedItem(item);
            return;
        }
        if (k.input instanceof JSpinner) {
            java.util.Date d = v == null ? null : urai("yyyy-MM-dd", v);
            ((JSpinner) k.input).setValue(d == null ? new java.util.Date() : d);
            return;
        }
        Object sel = v == null ? null : keSel(k, v);
        String teks = sel == null ? "" : tampil(k, sel);
        if (k.jenis == Jenis.UANG && sel != null) teks = formatUang((BigDecimal) sel);
        ((JTextField) k.input).setText(teks);
    }

    /** Isi formulir dalam bentuk yang siap disimpan; "" jika kosong. */
    private String baca(Kolom k) {
        if (k.input instanceof JComboBox) {
            Item item = (Item) ((JComboBox<?>) k.input).getSelectedItem();
            return item == null ? "" : item.id;
        }
        if (k.input instanceof JSpinner) {
            return new SimpleDateFormat("yyyy-MM-dd").format((java.util.Date) ((JSpinner) k.input).getValue());
        }
        String v = ((JTextField) k.input).getText().trim();
        if (v.isEmpty()) return v;
        if (k.jenis == Jenis.TANGGAL || k.jenis == Jenis.WAKTU) {
            boolean waktu = k.jenis == Jenis.WAKTU;
            java.util.Date d = urai(waktu ? "dd/MM/yyyy HH:mm" : "dd/MM/yyyy", v);
            if (d == null) {
                throw new IllegalArgumentException(k.label + " tidak valid. Contoh: 25/11/2026" + (waktu ? " 14:30" : ""));
            }
            return new SimpleDateFormat(waktu ? "yyyy-MM-dd HH:mm:ss" : "yyyy-MM-dd").format(d);
        }
        if (k.jenis == Jenis.UANG) {
            String angka = v.replaceFirst("(?i)^rp\\.?\\s*", "");
            if (!Pattern.matches("(\\d{1,3}(\\.\\d{3})+|\\d+)(,\\d{1,2})?", angka)) {
                throw new IllegalArgumentException(k.label + " harus berupa angka. Contoh: 500000 atau 500.000");
            }
            return angka.replace(".", "").replace(',', '.');
        }
        if (k.jenis == Jenis.ANGKA) {
            try {
                return new BigDecimal(v.replace(',', '.')).toPlainString();
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException(k.label + " harus berupa angka.");
            }
        }
        return v;
    }

    private void pilihBaris() {
        int r = grid.getSelectedRow();
        if (sedangMengisi || r < 0) return;
        int m = grid.convertRowIndexToModel(r);
        if (daftarId.get(m) == null) return;
        idTerpilih = daftarId.get(m);
        sedangMengisi = true;
        for (int i = 0; i < kolom.size(); i++) isi(kolom.get(i), daftarNilai.get(m)[i]);
        sedangMengisi = false;
        aturMode();
    }

    private void kosongkan() {
        sedangMengisi = true;
        grid.clearSelection();
        idTerpilih = null;
        for (Kolom k : kolom) {
            if (k.input instanceof JComboBox) {
                isi(k, k.bawaan);
            } else if (k.jenis == Jenis.TANGGAL) {
                isi(k, k.wajib ? java.time.LocalDate.now().toString() : null);
            } else if (k.jenis == Jenis.WAKTU && k.wajib) {
                isi(k, new Timestamp(System.currentTimeMillis()).toString());
            } else {
                isi(k, null);
            }
        }
        sedangMengisi = false;
        aturMode();
    }

    private void aturMode() {
        boolean ubah = idTerpilih != null;
        btnSimpan.setText(ubah ? "Simpan Perubahan" : "Simpan");
        btnHapus.setEnabled(ubah);
        if (btnCetak != null) btnCetak.setEnabled(ubah);
        lblMode.setText(ubah ? "Mengubah data yang dipilih. Klik Baru untuk menambah data."
                : "Menambah data baru. Isian bertanda * wajib diisi.");
    }

    // ------------------------------------------------------------ simpan & hapus

    private void simpan() {
        List<String> nama = new ArrayList<>();
        List<String> data = new ArrayList<>();
        for (Kolom k : kolom) {
            String v;
            try {
                v = baca(k);
            } catch (IllegalArgumentException ex) {
                pesan(ex.getMessage(), JOptionPane.WARNING_MESSAGE);
                k.input.requestFocusInWindow();
                return;
            }
            if (v.isEmpty()) {
                // biarkan database memakai nilai bawaan
                if (idTerpilih == null && k.punyaDefault) continue;
                if (k.wajib) {
                    pesan(k.label + " wajib diisi.", JOptionPane.WARNING_MESSAGE);
                    k.input.requestFocusInWindow();
                    return;
                }
                v = null;
            }
            nama.add("`" + k.nama + "`");
            data.add(v);
        }
        String sql;
        if (idTerpilih == null) {
            sql = "INSERT INTO `" + tabel + "` (" + String.join(",", nama) + ") VALUES ("
                    + String.join(",", Collections.nCopies(nama.size(), "?")) + ")";
        } else {
            sql = "UPDATE `" + tabel + "` SET " + String.join("=?,", nama) + "=? WHERE `" + namaKunci + "`=?";
            data.add(idTerpilih);
        }
        jalankan(sql, data, idTerpilih == null ? "Data baru berhasil ditambahkan." : "Perubahan berhasil disimpan.");
    }

    private void hapus() {
        if (idTerpilih == null) return;
        if (JOptionPane.showConfirmDialog(this, "Data yang dipilih akan dihapus permanen. Lanjutkan?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                != JOptionPane.YES_OPTION) return;
        jalankan("DELETE FROM `" + tabel + "` WHERE `" + namaKunci + "`=?",
                Collections.singletonList(idTerpilih), "Data berhasil dihapus.");
    }

    private void jalankan(String sql, List<String> data, String sukses) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < data.size(); i++) ps.setString(i + 1, data.get(i));
            ps.executeUpdate();
            pesan(sukses, JOptionPane.INFORMATION_MESSAGE);
            muat();
            kosongkan();
        } catch (SQLException ex) {
            galat("Data tidak dapat diproses.", ex);
        }
    }

    // ------------------------------------------------------------ pesan

    /** Menerjemahkan kesalahan database ke bahasa pengguna; detail teknis ke konsol. */
    private void galat(String pembuka, SQLException ex) {
        ex.printStackTrace();
        String sebab;
        switch (ex.getErrorCode()) {
            case 1062: sebab = "Data yang sama sudah terdaftar."; break;
            case 1451: sebab = "Data ini masih dipakai oleh data lain, sehingga tidak bisa dihapus atau diubah."; break;
            case 1452: sebab = "Salah satu pilihan sudah tidak tersedia. Klik Muat Ulang."; break;
            case 1406: sebab = "Ada isian yang terlalu panjang."; break;
            case 1264: sebab = "Ada angka yang melebihi batas."; break;
            case 1048:
            case 1364: sebab = "Masih ada isian wajib yang kosong."; break;
            case 1265:
            case 1292:
            case 1366: sebab = "Format salah satu isian tidak sesuai."; break;
            default:
                sebab = ex.getSQLState() != null && ex.getSQLState().startsWith("08")
                        ? "Tidak dapat terhubung ke database. Pastikan MySQL di Laragon sudah aktif."
                        : "Terjadi kesalahan pada database (kode " + ex.getErrorCode() + ").";
        }
        pesan(pembuka + "\n" + sebab, JOptionPane.ERROR_MESSAGE);
    }

    private void pesan(String teks, int jenis) {
        JOptionPane.showMessageDialog(this, teks, judul, jenis);
    }
}

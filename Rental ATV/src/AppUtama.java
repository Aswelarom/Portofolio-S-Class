import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;

public class AppUtama extends JFrame {
    private String role;
    private String nama;
    private JTable tableTransaksi;
    private DefaultTableModel transaksiModel;

    public AppUtama(String role, String nama) {
        this.role = role;
        this.nama = nama;
        setTitle("Dashboard " + role);
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel lblWelcome = new JLabel("Selamat datang, " + nama + " (" + role + ")", JLabel.CENTER);
        add(lblWelcome, BorderLayout.NORTH);

        JPanel panelButton = new JPanel(new FlowLayout());

        if (role.equals("admin")) {
            JButton btnKelolaATV = new JButton("Kelola ATV");
            btnKelolaATV.addActionListener(e -> kelolaATV());
            panelButton.add(btnKelolaATV);

            JButton btnKelolaCustomer = new JButton("Kelola Penyewa");
            btnKelolaCustomer.addActionListener(e -> kelolaCustomer());
            panelButton.add(btnKelolaCustomer);

            JButton btnLaporan = new JButton("Generate Laporan Harian/Bulanan");
            btnLaporan.addActionListener(e -> {
    try {
        String bulanStr = JOptionPane.showInputDialog(this, "Masukkan bulan (1-12):");
        String tahunStr = JOptionPane.showInputDialog(this, "Masukkan tahun (contoh: 2025):");

        if (bulanStr == null || tahunStr == null) return; // User klik Cancel

        int bulan = Integer.parseInt(bulanStr);
        int tahun = Integer.parseInt(tahunStr);

        String filename = "laporan_penjualan_" + bulan + "_" + tahun + ".pdf";
        PDFReport.generatePDF(filename, bulan, tahun);

        JOptionPane.showMessageDialog(this, "Laporan berhasil disimpan sebagai PDF!\nFile: " + filename);
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Gagal membuat laporan: " + ex.getMessage());
    }
});

            panelButton.add(btnLaporan);

            JButton btnPendapatan = new JButton("Lihat Pendapatan");
            btnPendapatan.addActionListener(e -> showPendapatan());
            panelButton.add(btnPendapatan);
        } else if (role.equals("staff")) {
            JButton btnSewa = new JButton("Proses Penyewaan");
            btnSewa.addActionListener(e -> prosesSewa());
            panelButton.add(btnSewa);

            JButton btnKembali = new JButton("Pengembalian ATV");
            btnKembali.addActionListener(e -> prosesPengembalian());
            panelButton.add(btnKembali);

            JButton btnCekATV = new JButton("Cek Ketersediaan ATV");
            btnCekATV.addActionListener(e -> cekKetersediaanATV());
            panelButton.add(btnCekATV);


        }

        add(panelButton, BorderLayout.SOUTH);

        transaksiModel = new DefaultTableModel();
        transaksiModel.setColumnIdentifiers(new String[]{"ID", "Nama ATV", "Tanggal Sewa", "Durasi", "Total", "Status"});
        tableTransaksi = new JTable(transaksiModel);
        add(new JScrollPane(tableTransaksi), BorderLayout.CENTER);

        loadTransaksi();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private Object cekKetersediaanATV() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'cekKetersediaanATV'");
    }

    private void loadTransaksi() {
        transaksiModel.setRowCount(0);
        String sql = "SELECT trx.id_trx, atv.nama, trx.tanggal_sewa, trx.durasi, trx.total, trx.status_pengembalian FROM trx JOIN atv ON trx.id_atv = atv.id_atv WHERE trx.status_pengembalian = 'Belum'";
        try (Connection conn = DBConnection.getConnect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                transaksiModel.addRow(new Object[]{
                        rs.getInt("id_trx"),
                        rs.getString("nama"),
                        rs.getString("tanggal_sewa"),
                        rs.getInt("durasi"),
                        rs.getDouble("total"),
                        rs.getString("status_pengembalian")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat transaksi: " + e.getMessage());
        }
    }

    private void prosesSewa() {
    try {
        int durasi = Integer.parseInt(JOptionPane.showInputDialog(this, "Masukkan durasi sewa (jam):"));
        boolean berhasil = Transaksi.prosesSewa(nama, durasi);
        if (berhasil) {
            JOptionPane.showMessageDialog(this, "Penyewaan berhasil!");
            loadTransaksi();
        } else {
            JOptionPane.showMessageDialog(this, "Tidak ada ATV yang tersedia.");
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal memproses sewa: " + e.getMessage());
    }
}

    private void kelolaCustomer() {
        String[] opsi = {"Lihat Penyewa", "Edit Penyewaan", "Hapus Penyewaan"};
        String pilihan = (String) JOptionPane.showInputDialog(this, "Pilih aksi:", "Kelola Penyewa", JOptionPane.PLAIN_MESSAGE, null, opsi, opsi[0]);

        if (pilihan == null) return;

        switch (pilihan) {
            case "Lihat Penyewa" -> {
                StringBuilder data = new StringBuilder();
                String sql = "SELECT * FROM penyewaan";
                try (Connection conn = DBConnection.getConnect();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    while (rs.next()) {
                        data.append("ID: ").append(rs.getInt("id"))
                            .append(", Nama Penyewa: ").append(rs.getString("nama_penyewa"))
                            .append(", ATV: ").append(rs.getString("nama_atv"))
                            .append(", Tanggal: ").append(rs.getDate("tanggal_sewa"))
                            .append(", Durasi: ").append(rs.getInt("durasi"))
                            .append(", Total: ").append(rs.getInt("total_harga"))
                            .append(", Status: ").append(rs.getString("status"))
                            .append("\n");
                    }
                    JTextArea textArea = new JTextArea(data.toString());
                    textArea.setEditable(false);
                    JScrollPane scrollPane = new JScrollPane(textArea);
                    scrollPane.setPreferredSize(new Dimension(550, 300));
                    JOptionPane.showMessageDialog(this, scrollPane, "Data Penyewaan", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Gagal memuat data penyewaan: " + e.getMessage());
                }
            }

            case "Edit Penyewaan" -> {
                try {
                    String idStr = JOptionPane.showInputDialog(this, "Masukkan ID penyewaan yang akan diedit:");
                    if (idStr == null) return;
                    int id = Integer.parseInt(idStr);

                    String namaBaru = JOptionPane.showInputDialog(this, "Nama penyewa baru:");
                    String durasiStr = JOptionPane.showInputDialog(this, "Durasi baru (dalam hari):");
                    int durasiBaru = Integer.parseInt(durasiStr);

                    try (Connection conn = DBConnection.getConnect();
                         PreparedStatement ps = conn.prepareStatement("UPDATE penyewaan SET nama_penyewa=?, durasi=? WHERE id=?")) {
                        ps.setString(1, namaBaru);
                        ps.setInt(2, durasiBaru);
                        ps.setInt(3, id);
                        ps.executeUpdate();
                        JOptionPane.showMessageDialog(this, "Data penyewaan berhasil diupdate.");
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Gagal mengupdate data penyewaan: " + e.getMessage());
                }
            }

            case "Hapus Penyewaan" -> {
                try {
                    String idStr = JOptionPane.showInputDialog(this, "Masukkan ID penyewaan yang akan dihapus:");
                    if (idStr == null) return;
                    int id = Integer.parseInt(idStr);

                    try (Connection conn = DBConnection.getConnect();
                         PreparedStatement ps = conn.prepareStatement("DELETE FROM penyewaan WHERE id=?")) {
                        ps.setInt(1, id);
                        int affected = ps.executeUpdate();
                        if (affected > 0) {
                            JOptionPane.showMessageDialog(this, "Data penyewaan berhasil dihapus.");
                        } else {
                            JOptionPane.showMessageDialog(this, "ID penyewaan tidak ditemukan.");
                        }
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus data penyewaan: " + e.getMessage());
                }
            }
        }
    }

    private void kelolaATV() {
        String[] opsi = {"Lihat ATV", "Tambah ATV", "Edit ATV", "Hapus ATV"};
        String pilihan = (String) JOptionPane.showInputDialog(this, "Pilih aksi:", "Kelola ATV", JOptionPane.PLAIN_MESSAGE, null, opsi, opsi[0]);
        if (pilihan == null) return;

        try (Connection conn = DBConnection.getConnect()) {
            switch (pilihan) {
                case "Lihat ATV" -> {
                    StringBuilder data = new StringBuilder();
                    ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM atv");
                    while (rs.next()) {
                        data.append("ID: ").append(rs.getInt("id_atv"))
                            .append(", Nama: ").append(rs.getString("nama"))
                            .append(", Harga/Jam: ").append(rs.getDouble("harga_jam"))
                            .append(", Status: ").append(rs.getString("status"))
                            .append("\n");
                    }
                    JTextArea textArea = new JTextArea(data.toString());
                    textArea.setEditable(false);
                    JScrollPane scrollPane = new JScrollPane(textArea);
                    scrollPane.setPreferredSize(new Dimension(500, 300));
                    JOptionPane.showMessageDialog(this, scrollPane, "Data ATV", JOptionPane.INFORMATION_MESSAGE);
                }
                case "Tambah ATV" -> {
                    String nama = JOptionPane.showInputDialog(this, "Nama ATV:");
                    double harga = Double.parseDouble(JOptionPane.showInputDialog(this, "Harga per Jam:"));
                    PreparedStatement ps = conn.prepareStatement("INSERT INTO atv (nama, harga_jam, status) VALUES (?, ?, 'Tersedia')");
                    ps.setString(1, nama);
                    ps.setDouble(2, harga);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "ATV berhasil ditambahkan.");
                }
                case "Edit ATV" -> {
                    int id = Integer.parseInt(JOptionPane.showInputDialog(this, "Masukkan ID ATV:"));
                    String nama = JOptionPane.showInputDialog(this, "Nama baru:");
                    double harga = Double.parseDouble(JOptionPane.showInputDialog(this, "Harga per Jam baru:"));
                    PreparedStatement ps = conn.prepareStatement("UPDATE atv SET nama=?, harga_jam=? WHERE id_atv=?");
                    ps.setString(1, nama);
                    ps.setDouble(2, harga);
                    ps.setInt(3, id);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "ATV berhasil diupdate.");
                }
                case "Hapus ATV" -> {
                    int id = Integer.parseInt(JOptionPane.showInputDialog(this, "Masukkan ID ATV:"));
                    PreparedStatement ps = conn.prepareStatement("DELETE FROM atv WHERE id_atv=?");
                    ps.setInt(1, id);
                    int affected = ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, affected > 0 ? "ATV berhasil dihapus." : "ID tidak ditemukan.");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Terjadi kesalahan: " + e.getMessage());
        }
    }


    private void showPendapatan() {
        String sql = "SELECT SUM(total) AS pendapatan FROM trx WHERE status_pengembalian = 'Sudah'";
        try (Connection conn = DBConnection.getConnect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                double total = rs.getDouble("pendapatan");
                JOptionPane.showMessageDialog(this, "Total Pendapatan: Rp " + total);
            } else {
                JOptionPane.showMessageDialog(this, "Data pendapatan tidak tersedia.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menghitung pendapatan: " + e.getMessage());
        }
    }

    private void prosesPengembalian() {
    try {
        String inputId = JOptionPane.showInputDialog(this, "Masukkan ID Transaksi:");
        if (inputId == null || inputId.trim().isEmpty()) return;
        int idTrx = Integer.parseInt(inputId);

        int keterlambatan = Integer.parseInt(JOptionPane.showInputDialog(this, "Masukkan jam keterlambatan:"));
        double dendaPerJam = Double.parseDouble(JOptionPane.showInputDialog(this, "Masukkan denda per jam:"));

        boolean berhasil = Transaksi.prosesPengembalian(idTrx, keterlambatan, dendaPerJam);
        if (berhasil) {
            double totalDenda = Transaksi.getTotalDenda(keterlambatan, dendaPerJam);
            JOptionPane.showMessageDialog(this, "Pengembalian berhasil.\nTotal Denda: Rp " + totalDenda);
            loadTransaksi();
        } else {
            JOptionPane.showMessageDialog(this, "ID Transaksi tidak ditemukan.");
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal memproses pengembalian: " + e.getMessage());
    }
}



}

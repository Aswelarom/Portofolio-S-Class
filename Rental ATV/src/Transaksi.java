import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class Transaksi {

    public static boolean prosesSewa(String namaUser, int durasi) throws Exception {
        try (Connection conn = DBConnection.getConnect()) {
            String getAtv = "SELECT id_atv, harga_jam FROM atv WHERE status = 'Tersedia' LIMIT 1";
            PreparedStatement psAtv = conn.prepareStatement(getAtv);
            ResultSet rsAtv = psAtv.executeQuery();

            if (!rsAtv.next()) return false;

            int idAtv = rsAtv.getInt("id_atv");
            double hargaJam = rsAtv.getDouble("harga_jam");
            double total = hargaJam * durasi;

            String getUser = "SELECT id FROM users WHERE nama = ?";
            PreparedStatement psUser = conn.prepareStatement(getUser);
            psUser.setString(1, namaUser);
            ResultSet rsUser = psUser.executeQuery();
            int userId = rsUser.next() ? rsUser.getInt("id") : -1;

            String insertTrx = "INSERT INTO trx (id_user, id_atv, tanggal_sewa, durasi, total, denda, status_pengembalian) VALUES (?, ?, ?, ?, ?, 0, 'Belum')";
            PreparedStatement psInsert = conn.prepareStatement(insertTrx);
            psInsert.setInt(1, userId);
            psInsert.setInt(2, idAtv);
            psInsert.setString(3, LocalDate.now().toString());
            psInsert.setInt(4, durasi);
            psInsert.setDouble(5, total);
            psInsert.executeUpdate();

            String updateAtv = "UPDATE atv SET status = 'Disewa' WHERE id_atv = ?";
            PreparedStatement psUpdate = conn.prepareStatement(updateAtv);
            psUpdate.setInt(1, idAtv);
            psUpdate.executeUpdate();

            return true;
        }
    }

    public static boolean prosesPengembalian(int idTrx, int keterlambatanJam, double dendaPerJam) throws Exception {
        try (Connection conn = DBConnection.getConnect()) {
            String query = "SELECT id_atv FROM trx WHERE id_trx = ?";
            PreparedStatement psQuery = conn.prepareStatement(query);
            psQuery.setInt(1, idTrx);
            ResultSet rs = psQuery.executeQuery();

            if (!rs.next()) return false;

            int idAtv = rs.getInt("id_atv");
            double totalDenda = keterlambatanJam * dendaPerJam;

            String updateTrx = "UPDATE trx SET status_pengembalian = 'Sudah', denda = ? WHERE id_trx = ?";
            PreparedStatement psUpdate = conn.prepareStatement(updateTrx);
            psUpdate.setDouble(1, totalDenda);
            psUpdate.setInt(2, idTrx);
            psUpdate.executeUpdate();

            String updateAtv = "UPDATE atv SET status = 'Tersedia' WHERE id_atv = ?";
            PreparedStatement psAtv = conn.prepareStatement(updateAtv);
            psAtv.setInt(1, idAtv);
            psAtv.executeUpdate();

            return true;
        }
    }

    public static double getTotalDenda(int keterlambatan, double dendaPerJam) {
        return keterlambatan * dendaPerJam;
    }
}

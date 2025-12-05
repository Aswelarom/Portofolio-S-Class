import java.sql.*;

public class DBConnection {
    private static String url = "jdbc:sqlite:db_atv.db";

    public static Connection getConnect() {
        try {
            Connection conn = DriverManager.getConnection(url);
            createTableIfNotExist(conn);
            return conn;
        } catch (SQLException e) {
            System.out.println("Koneksi Gagal: " + e.getMessage());
            return null;
        }
    }

    private static void createTableIfNotExist(Connection conn) {
        String sqlUser = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL,
                role TEXT NOT NULL,
                nama TEXT
            );
        """;

        String sqlATV = """
            CREATE TABLE IF NOT EXISTS atv (
                id_atv INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT,
                tipe TEXT,
                harga_jam REAL DEFAULT 50000,
                status TEXT
            );
        """;

        String sqlTrx = """
            CREATE TABLE IF NOT EXISTS trx (
                id_trx INTEGER PRIMARY KEY AUTOINCREMENT,
                id_user INTEGER,
                id_atv INTEGER,
                tanggal_sewa TEXT,
                tanggal_kemabli TEXT,
                durasi INTEGER,
                total REAL,
                denda REAL,
                status_pengembalian TEXT,
                FOREIGN KEY(id_user) REFERENCES users(id),
                FOREIGN KEY(id_atv) REFERENCES atv(id_atv)
            );
        """;

        String sqlInsertUsers = """
            INSERT OR IGNORE INTO users (username, password, role, nama)
            SELECT 'admin', 'admin123', 'admin', 'Administrator'
            WHERE NOT EXISTS (SELECT 1 FROM users WHERE username='admin')
            UNION ALL
            SELECT 'staff', 'staff123', 'staff', 'Staff Rental'
            WHERE NOT EXISTS (SELECT 1 FROM users WHERE username='staff');
        """;

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sqlUser);
            stmt.execute(sqlATV);
            stmt.execute(sqlTrx);
            stmt.execute(sqlInsertUsers);
        } catch (SQLException e) {
            System.out.println("Error saat membuat tabel: " + e.getMessage());
        }
    }
}

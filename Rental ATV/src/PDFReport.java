import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.sql.*;

public class PDFReport {
    public static void generatePDF(String filename, int bulan, int tahun) {
        Document doc = new Document();
        try {
            PdfWriter.getInstance(doc, new FileOutputStream(filename));
            doc.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Font tableHeaderFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            Font cellFont = new Font(Font.FontFamily.HELVETICA, 11);

            // Judul
            Paragraph title = new Paragraph("Laporan Penyewaan", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            doc.add(new Paragraph("Bulan: " + bulan + " Tahun: " + tahun));
            doc.add(Chunk.NEWLINE);

            try (Connection conn = DBConnection.getConnect()) {

                // ========= TABEL HARIAN =========
                Paragraph harianTitle = new Paragraph("Laporan Harian", tableHeaderFont);
                harianTitle.setSpacingAfter(10);
                doc.add(harianTitle);

                PdfPTable tableHarian = new PdfPTable(5);
                tableHarian.setWidthPercentage(100);
                tableHarian.setWidths(new int[]{2, 3, 3, 3, 3});
                String[] headersHarian = {"Tanggal", "ID Transaksi", "Nama Pelanggan", "Durasi", "Total Bayar"};

                for (String header : headersHarian) {
                    PdfPCell cell = new PdfPCell(new Phrase(header, tableHeaderFont));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    tableHarian.addCell(cell);
                }

                String sqlHarian = "SELECT DATE(tanggal_sewa) AS tgl, id_trx, nama_pelanggan, durasi, total_bayar " +
                        "FROM trx " +
                        "WHERE MONTH(tanggal_sewa) = ? AND YEAR(tanggal_sewa) = ? " +
                        "ORDER BY tanggal_sewa";

                try (PreparedStatement ps = conn.prepareStatement(sqlHarian)) {
                    ps.setInt(1, bulan);
                    ps.setInt(2, tahun);

                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        tableHarian.addCell(new Phrase(rs.getString("tgl"), cellFont));
                        tableHarian.addCell(new Phrase(rs.getString("id_trx"), cellFont));
                        tableHarian.addCell(new Phrase(rs.getString("nama_pelanggan"), cellFont));
                        tableHarian.addCell(new Phrase(rs.getString("durasi"), cellFont));
                        tableHarian.addCell(new Phrase("Rp " + rs.getInt("total_bayar"), cellFont));
                    }
                }

                doc.add(tableHarian);
                doc.add(Chunk.NEWLINE);

                // ========= TABEL BULANAN =========
                Paragraph bulananTitle = new Paragraph("Ringkasan Bulanan", tableHeaderFont);
                bulananTitle.setSpacingAfter(10);
                doc.add(bulananTitle);

                PdfPTable tableBulanan = new PdfPTable(3);
                tableBulanan.setWidthPercentage(100);
                tableBulanan.setWidths(new int[]{4, 3, 3});
                String[] headersBulanan = {"Tanggal", "Jumlah Transaksi", "Total Pendapatan"};

                for (String header : headersBulanan) {
                    PdfPCell cell = new PdfPCell(new Phrase(header, tableHeaderFont));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    tableBulanan.addCell(cell);
                }

                String sqlBulanan = "SELECT DATE(tanggal_sewa) AS tgl, COUNT(*) AS jumlah_transaksi, SUM(total_bayar) AS total_pendapatan " +
                        "FROM trx " +
                        "WHERE MONTH(tanggal_sewa) = ? AND YEAR(tanggal_sewa) = ? " +
                        "GROUP BY DATE(tanggal_sewa) " +
                        "ORDER BY DATE(tanggal_sewa)";

                try (PreparedStatement ps = conn.prepareStatement(sqlBulanan)) {
                    ps.setInt(1, bulan);
                    ps.setInt(2, tahun);

                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        tableBulanan.addCell(new Phrase(rs.getString("tgl"), cellFont));
                        tableBulanan.addCell(new Phrase(rs.getString("jumlah_transaksi"), cellFont));
                        tableBulanan.addCell(new Phrase("Rp " + rs.getInt("total_pendapatan"), cellFont));
                    }
                }

                doc.add(tableBulanan);
                doc.add(Chunk.NEWLINE);
            }

            doc.add(new Paragraph("Generated on: " + new java.util.Date(), new Font(Font.FontFamily.HELVETICA, 9)));

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            doc.close();
        }
    }
}

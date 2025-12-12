package com.inventori.app.view;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.Color; // Hati-hati jangan tertukar dengan com.itextpdf.text.BaseColor
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PdfExportUtil {

    public static void exportTableToPDF(JTable table, String title, String fileName) {
        try {
            // 1. Pilih Lokasi Simpan
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Simpan Laporan PDF");
            fileChooser.setSelectedFile(new java.io.File(fileName + "_" + System.currentTimeMillis() + ".pdf"));

            if (fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                String path = fileChooser.getSelectedFile().getAbsolutePath();
                if (!path.endsWith(".pdf")) path += ".pdf";

                // 2. Setup Dokumen PDF
                Document document = new Document(PageSize.A4.rotate()); // Landscape biar muat banyak kolom
                PdfWriter.getInstance(document, new FileOutputStream(path));
                document.open();

                // 3. Tambahkan Judul & Meta Data
                addMetaData(document, title);
                
                // 4. Tambahkan Tabel Data
                PdfPTable pdfTable = createPdfTableFromJTable(table);
                document.add(pdfTable);

                // 5. Tambahkan Footer (Tanda Tangan/Total)
                document.add(new Paragraph("\n"));
                Paragraph footer = new Paragraph("Dicetak otomatis oleh sistem DataBoost Inventori pada " + new Date().toString());
                footer.setAlignment(Element.ALIGN_RIGHT);
                footer.getFont().setSize(8);
                document.add(footer);

                document.close();
                JOptionPane.showMessageDialog(null, "PDF Berhasil Disimpan!\n" + path);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal export PDF: " + e.getMessage());
        }
    }

    private static void addMetaData(Document document, String title) throws DocumentException {
        Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
        Font fontSub = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.GRAY);

        Paragraph pTitle = new Paragraph(title, fontTitle);
        pTitle.setAlignment(Element.ALIGN_CENTER);
        document.add(pTitle);

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy HH:mm");
        Paragraph pDate = new Paragraph("Tanggal Cetak: " + sdf.format(new Date()), fontSub);
        pDate.setAlignment(Element.ALIGN_CENTER);
        pDate.setSpacingAfter(20); // Jarak ke tabel
        document.add(pDate);
    }

    private static PdfPTable createPdfTableFromJTable(JTable table) {
        TableModel model = table.getModel();
        int colCount = table.getColumnCount();
        
        PdfPTable pdfTable = new PdfPTable(colCount);
        pdfTable.setWidthPercentage(100); // Lebar tabel 100% halaman

        // --- HEADER TABEL ---
        Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
        for (int i = 0; i < colCount; i++) {
            PdfPCell cell = new PdfPCell(new Phrase(table.getColumnName(i), fontHeader));
            cell.setBackgroundColor(new BaseColor(21, 34, 56)); // Warna PRIMARY_BLUE kita
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(8);
            pdfTable.addCell(cell);
        }

        // --- ISI DATA ---
        Font fontData = FontFactory.getFont(FontFactory.HELVETICA, 9, BaseColor.BLACK);
        
        // Kita loop JTable (bukan Model) agar urutan sesuai sorting user di layar
        for (int rows = 0; rows < table.getRowCount(); rows++) {
            for (int cols = 0; cols < colCount; cols++) {
                Object value = table.getValueAt(rows, cols);
                String text = (value == null) ? "" : value.toString();
                
                PdfPCell cell = new PdfPCell(new Phrase(text, fontData));
                cell.setPadding(5);
                
                // Selang-seling warna baris (Zebra Striping)
                if (rows % 2 == 0) {
                    cell.setBackgroundColor(BaseColor.WHITE);
                } else {
                    cell.setBackgroundColor(new BaseColor(240, 240, 240)); // Abu muda
                }
                
                // Rata kanan untuk kolom angka (biasanya harga/stok)
                if (isNumeric(text)) {
                    cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                }
                
                pdfTable.addCell(cell);
            }
        }
        return pdfTable;
    }
    
    // Helper kecil untuk cek angka agar rata kanan
    private static boolean isNumeric(String str) {
        return str.matches("-?\\d+(\\.\\d+)?") || str.contains("Rp");
    }
}
package hotel.util;

import hotel.model.Bill;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public final class PdfBillWriter {

    private PdfBillWriter() {}

    public static Path writeBillPdf(Bill bill) throws IOException {
        Path dir = Paths.get("generated_bills");
        Files.createDirectories(dir);
        Path output = dir.resolve("Bill_" + bill.getBillId() + ".pdf");

        List<String> lines = buildReceiptLines(bill);
        byte[] contentStream = buildContentStream(lines);
        byte[] pdfBytes = buildPdf(contentStream);
        Files.write(output, pdfBytes);
        return output;
    }

    private static List<String> buildReceiptLines(Bill bill) {
        List<String> lines = new ArrayList<>();
        lines.add("HOTEL VIEW - INVOICE");
        lines.add("");
        lines.add("Bill ID      : #" + bill.getBillId());
        lines.add("Date         : " + bill.getBilledAt());
        lines.add("Customer     : " + bill.getCustomerName() + " (#" + bill.getCustomerId() + ")");
        lines.add("Room         : #" + bill.getRoomNumber() + " (" + bill.getRoomType() + ")");
        lines.add("Nights       : " + bill.getNights());
        lines.add("Subtotal     : INR " + String.format("%.2f", bill.getSubtotal()));
        lines.add("GST (18%)    : INR " + String.format("%.2f", bill.getTaxAmount()));
        lines.add("Total Amount : INR " + String.format("%.2f", bill.getTotalAmount()));
        return lines;
    }

    private static byte[] buildContentStream(List<String> lines) {
        StringBuilder content = new StringBuilder();
        content.append("BT\n");
        content.append("/F1 12 Tf\n");
        content.append("40 800 Td\n");

        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                content.append("0 -18 Td\n");
            }
            content.append("(").append(escapePdfText(lines.get(i))).append(") Tj\n");
        }

        content.append("ET\n");
        return content.toString().getBytes(StandardCharsets.ISO_8859_1);
    }

    private static String escapePdfText(String raw) {
        String ascii = raw.replace("\\", "\\\\")
                          .replace("(", "\\(")
                          .replace(")", "\\)");
        StringBuilder clean = new StringBuilder();
        for (int i = 0; i < ascii.length(); i++) {
            char ch = ascii.charAt(i);
            clean.append(ch <= 255 ? ch : '?');
        }
        return clean.toString();
    }

    private static byte[] buildPdf(byte[] contentStream) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        offsets.add(0); // object 0 placeholder

        writeString(out, "%PDF-1.4\n");

        offsets.add(out.size());
        writeString(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        offsets.add(out.size());
        writeString(out, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        offsets.add(out.size());
        writeString(out, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                + "/Resources << /Font << /F1 5 0 R >> >> /Contents 4 0 R >>\nendobj\n");

        offsets.add(out.size());
        writeString(out, "4 0 obj\n<< /Length " + contentStream.length + " >>\nstream\n");
        out.write(contentStream);
        writeString(out, "endstream\nendobj\n");

        offsets.add(out.size());
        writeString(out, "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n");

        int xrefStart = out.size();
        writeString(out, "xref\n0 " + offsets.size() + "\n");
        writeString(out, "0000000000 65535 f \n");
        for (int i = 1; i < offsets.size(); i++) {
            writeString(out, String.format("%010d 00000 n %n", offsets.get(i)));
        }
        writeString(out, "trailer\n<< /Size " + offsets.size() + " /Root 1 0 R >>\n");
        writeString(out, "startxref\n" + xrefStart + "\n%%EOF");
        return out.toByteArray();
    }

    private static void writeString(ByteArrayOutputStream out, String text) {
        out.writeBytes(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}


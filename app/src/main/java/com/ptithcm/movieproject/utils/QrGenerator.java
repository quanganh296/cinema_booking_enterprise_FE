package com.ptithcm.movieproject.utils;

import android.graphics.Bitmap;
import android.graphics.Color;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class QrGenerator {

    /**
     * Compute CRC16 CCITT for EMVCo standard
     */
    public static String calculateCRC16Raw(String str) {
        int crc = 0xFFFF;          // initial value
        int polynomial = 0x1021;   // 0001 0000 0010 0001 (0, 5, 12)

        byte[] bytes = str.getBytes(StandardCharsets.US_ASCII);
        for (byte b : bytes) {
            for (int i = 0; i < 8; i++) {
                boolean bit = ((b >> (7 - i) & 1) == 1);
                boolean c15 = ((crc >> 15 & 1) == 1);
                crc <<= 1;
                if (c15 ^ bit) {
                    crc ^= polynomial;
                }
            }
        }
        crc &= 0xFFFF;
        return String.format(Locale.US, "%04X", crc);
    }

    /**
     * Formats a compliant VietQR payment string according to EMVCo Specifications.
     * Contains Bank BIN, recipient account, amount, transaction description (memo), and recipient name.
     */
    public static String buildVietQRString(String bin, String accNum, String amount, String memo, String name) {
        StringBuilder sb = new StringBuilder();
        sb.append("000201"); // Payload Format Indicator
        sb.append("010212"); // Point of Initiation Method: Dynamic QR
        
        // TAG 38: Merchant Account Information (VietQR)
        StringBuilder tag38 = new StringBuilder();
        tag38.append("0010A000000727"); // GUID for VietQR AID
        
        // Consumer Account Information
        StringBuilder sub01 = new StringBuilder();
        sub01.append(String.format(Locale.US, "0006%s", bin)); // Sub-tag 00: Bank BIN
        sub01.append(String.format(Locale.US, "01%02d%s", accNum.length(), accNum)); // Sub-tag 01: Account number
        
        tag38.append(String.format(Locale.US, "01%02d%s", sub01.length(), sub01.toString()));
        tag38.append("0208QRIBFTTA"); // Service Code: QRIBFTTA for instant transfer
        
        sb.append(String.format(Locale.US, "38%02d%s", tag38.length(), tag38.toString()));
        
        sb.append("5303704"); // Currency Code: 704 (VND)
        
        if (amount != null && !amount.isEmpty()) {
            String cleanAmount = amount.replaceAll("[^0-9]", "");
            if (!cleanAmount.isEmpty()) {
                sb.append(String.format(Locale.US, "54%02d%s", cleanAmount.length(), cleanAmount));
            }
        }
        
        sb.append("5802VN"); // Country Code: VN
        
        String cleanName = name != null ? name.toUpperCase() : "CINEPASS CORP";
        cleanName = cleanName.replaceAll("[^A-Z1-9 ]", "");
        if (cleanName.length() > 25) {
            cleanName = cleanName.substring(0, 25);
        }
        sb.append(String.format(Locale.US, "59%02d%s", cleanName.length(), cleanName));
        sb.append("6005HANOI");
        
        // TAG 62: Additional Data Field (Memo / Message)
        if (memo != null && !memo.isEmpty()) {
            StringBuilder tag62 = new StringBuilder();
            tag62.append(String.format(Locale.US, "08%02d%s", memo.length(), memo));
            sb.append(String.format(Locale.US, "62%02d%s", tag62.length(), tag62.toString()));
        }
        
        sb.append("6304"); // Tag 63 (CRC), Length 04
        
        String currentStr = sb.toString();
        String crc = calculateCRC16Raw(currentStr);
        return currentStr + crc;
    }

    /**
     * Generates a QR Code Bitmap from raw text content using ZXing MultiFormatWriter
     */
    public static Bitmap generateQRCodeBitmap(String content, int width, int height) {
        try {
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, width, height);
            int w = bitMatrix.getWidth();
            int h = bitMatrix.getHeight();
            int[] pixels = new int[w * h];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    pixels[y * w + x] = bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE;
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, w, 0, 0, w, h);
            return bitmap;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

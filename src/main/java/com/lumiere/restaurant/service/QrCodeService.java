package com.lumiere.restaurant.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.lumiere.restaurant.domain.dao.TableDao;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service for generating QR codes and managing QR-based customer sessions.
 *
 * <p>Uses the ZXing library to generate QR codes as Base64-encoded PNG data URIs
 * that can be embedded directly in HTML or downloaded.
 *
 * <p>Each QR code encodes a URL to {@code /customer/menu?token=<sessionToken>}.
 * Tokens expire after {@code qr.session.expiry-hours} hours (default: 24).
 */
@Service
public class QrCodeService {

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Value("${app.qr.session-expiry-hours:24}")
    private int sessionExpiryHours;

    private static final int QR_SIZE = 300;

    private final TableDao tableDao;

    public QrCodeService(TableDao tableDao) {
        this.tableDao = tableDao;
    }

    /**
     * Generates (or regenerates) the QR code image for a table and stores it.
     *
     * <p>The QR image encodes a <em>permanent</em> scan URL that uses the table's UUID:
     * {@code /customer/scan?t=<tableId>}. This URL is stable — it never changes even
     * after checkout or table reset, so the physical QR sticker on the table always
     * works. Sessions are created lazily the first time a customer hits that endpoint.
     *
     * @param tableId the UUID of the table
     * @return Base64-encoded PNG data URI (starts with {@code data:image/png;base64,})
     */
    @Transactional
    public String generateQrForTable(UUID tableId) {
        RestaurantTable table = tableDao.findById(tableId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Table not found: " + tableId));

        // Permanent URL — uses table ID, not a session token
        String scanUrl = baseUrl + "/customer/scan?t=" + tableId;
        String dataUri = generateQrDataUri(scanUrl);

        table.setQrCodeUrl(dataUri);
        tableDao.save(table);

        return dataUri;
    }

    /**
     * Encodes a URL string into a QR code and returns it as a Base64 PNG data URI.
     *
     * @param content the URL to encode
     * @return Base64 data URI string
     */
    public String generateQrDataUri(String content) {
        try {
            QRCodeWriter qrWriter = new QRCodeWriter();
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 2);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

            BitMatrix matrix = qrWriter.encode(content, BarcodeFormat.QR_CODE, QR_SIZE, QR_SIZE, hints);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", baos);
            byte[] pngBytes = baos.toByteArray();

            return "data:image/png;base64," + Base64.getEncoder().encodeToString(pngBytes);
        } catch (WriterException | IOException e) {
            throw new RuntimeException("Failed to generate QR code", e);
        }
    }
}

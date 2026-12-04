package itu.webdynamique.app.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import jakarta.servlet.ServletContext;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class QrCodeService {

    public String generate(ServletContext context, int patientId, String qrUrl) {
        try {
            String realPath = context.getRealPath("/qrcodes");
            if (realPath == null) {
                throw new IllegalStateException("Impossible de déterminer le dossier QR du déploiement");
            }

            Path directory = new File(realPath).toPath();
            Files.createDirectories(directory);

            String fileName = "patient-" + patientId + ".png";
            Path file = directory.resolve(fileName);

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(qrUrl, BarcodeFormat.QR_CODE, 280, 280);
            MatrixToImageWriter.writeToPath(matrix, "PNG", file);

            return context.getContextPath() + "/qrcodes/" + fileName;
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du QR code", e);
        }
    }
}

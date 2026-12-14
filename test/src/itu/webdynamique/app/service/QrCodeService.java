package itu.webdynamique.app.service;

/**
 * Le QR code n'est plus genere par l'application web :
 * l'application publique un message RabbitMQ (QrMessageProducer)
 * et le programme autonome qr-worker genere le PNG dans qrcodes/.
 * Cette classe ne sert qu'a calculer le nom/URL attendus du fichier.
 */
public class QrCodeService {

    public static String fileName(int patientId) {
        return "patient-" + patientId + ".png";
    }

    public static String buildImageUrl(String contextPath, int patientId) {
        return contextPath + "/qrcodes/" + fileName(patientId);
    }
}

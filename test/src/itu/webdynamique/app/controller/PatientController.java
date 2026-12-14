package itu.webdynamique.app.controller;

import itu.webdynamique.app.model.Patient;
import itu.webdynamique.app.service.PatientRepository;
import itu.webdynamique.app.service.QrCodeService;
import itu.webdynamique.framework.ModelAndView;
import itu.webdynamique.framework.annotation.AuthRequired;
import itu.webdynamique.framework.annotation.Controller;
import itu.webdynamique.framework.annotation.RequestParam;
import itu.webdynamique.framework.annotation.UrlMapping;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.ArrayList;
import java.util.List;

@Controller
public class PatientController {

    private final PatientRepository repository = new PatientRepository();
    private final itu.webdynamique.app.service.QrMessageProducer qrProducer =
            new itu.webdynamique.app.service.QrMessageProducer();

    @AuthRequired(value = "user", roles = {"patient", "medecin"}, redirect = "/login")
    @UrlMapping("/patients")
    public ModelAndView liste(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        String role = String.valueOf(session.getAttribute("role"));
        List<Patient> patients;

        if ("patient".equalsIgnoreCase(role)) {
            String cin = String.valueOf(session.getAttribute("patientCin"));
            Patient own = repository.findByCin(cin);
            patients = new ArrayList<>();
            if (own != null) patients.add(own);
        } else {
            patients = repository.findAll();
        }

        ModelAndView mv = new ModelAndView();
        mv.setUrl("patient/liste");
        mv.setAttribute("patients", patients);
        mv.setAttribute("role", role);
        return mv;
    }

    @AuthRequired(value = "user", roles = {"medecin"}, redirect = "/login")
    @UrlMapping("/patient/form")
    public ModelAndView form() {
        ModelAndView mv = new ModelAndView();
        mv.setUrl("patient/form");
        mv.setAttribute("titre", "Ajouter un patient");
        mv.setAttribute("action", "create");
        mv.setAttribute("patient", new Patient());
        mv.setAttribute("role", "medecin");
        return mv;
    }

    @AuthRequired(value = "user", roles = {"medecin"}, redirect = "/login")
    @UrlMapping(value = "/patient/create", method = "POST")
    public ModelAndView create(Patient patient, HttpServletRequest request) {
        Patient saved = repository.create(patient);
        String qrUrl = buildQrUrl(request, saved.getId());

        String message;
        try {
            qrProducer.publish(saved, qrUrl);
            message = "Patient créé avec succès. Message envoye a RabbitMQ : "
                    + "le programme autonome qr-worker va generer le QR code dans qrcodes/.";
        } catch (RuntimeException e) {
            message = "Patient créé, mais RabbitMQ indisponible (" + e.getMessage()
                    + ") : le QR code sera genere apres relance de RabbitMQ + qr-worker.";
        }

        ModelAndView mv = new ModelAndView();
        mv.setUrl("patient/details");
        mv.setAttribute("patient", saved);
        mv.setAttribute("qrImageUrl", QrCodeService.buildImageUrl(request.getContextPath(), saved.getId()));
        mv.setAttribute("message", message);
        mv.setAttribute("role", "medecin");
        return mv;
    }

    @AuthRequired(value = "user", roles = {"patient", "medecin"}, redirect = "/login")
    @UrlMapping("/patient/details")
    public ModelAndView details(@RequestParam("id") int id, HttpServletRequest request) {
        Patient patient = repository.findById(id);
        HttpSession session = request.getSession(false);
        String role = String.valueOf(session.getAttribute("role"));

        if ("patient".equalsIgnoreCase(role)) {
            String cin = String.valueOf(session.getAttribute("patientCin"));
            if (patient == null || !cin.equalsIgnoreCase(patient.getCin())) {
                ModelAndView mv = new ModelAndView();
                mv.setUrl("auth/forbidden");
                return mv;
            }
        }

        ModelAndView mv = new ModelAndView();
        mv.setUrl(patient == null ? "patient/introuvable" : "patient/details");
        mv.setAttribute("patient", patient);
        mv.setAttribute("role", role);
        if (patient != null) {
            mv.setAttribute("qrImageUrl", QrCodeService.buildImageUrl(request.getContextPath(), patient.getId()));
        }
        return mv;
    }

    @UrlMapping("/patient/qr-details")
    public ModelAndView qrDetails(@RequestParam("id") int id, HttpServletRequest request) {
        Patient patient = repository.findById(id);
        ModelAndView mv = new ModelAndView();
        mv.setUrl(patient == null ? "patient/introuvable" : "patient/details");
        mv.setAttribute("patient", patient);
        mv.setAttribute("role", "qr");
        if (patient != null) {
            mv.setAttribute("qrImageUrl", QrCodeService.buildImageUrl(request.getContextPath(), patient.getId()));
        }
        return mv;
    }

    @AuthRequired(value = "user", roles = {"medecin"}, redirect = "/login")
    @UrlMapping("/patient/edit")
    public ModelAndView edit(@RequestParam("id") int id) {
        Patient patient = repository.findById(id);
        ModelAndView mv = new ModelAndView();
        mv.setUrl(patient == null ? "patient/introuvable" : "patient/form");
        mv.setAttribute("titre", "Modifier le patient");
        mv.setAttribute("action", "update");
        mv.setAttribute("patient", patient);
        mv.setAttribute("role", "medecin");
        return mv;
    }

    @AuthRequired(value = "user", roles = {"medecin"}, redirect = "/login")
    @UrlMapping(value = "/patient/update", method = "POST")
    public ModelAndView update(Patient patient, HttpServletRequest request) {
        Patient saved = repository.update(patient);
        ModelAndView mv = new ModelAndView();
        mv.setUrl(saved == null ? "patient/introuvable" : "patient/details");
        mv.setAttribute("patient", saved);
        mv.setAttribute("message", saved == null ? null : "Patient modifié avec succès.");
        mv.setAttribute("role", "medecin");
        if (saved != null) {
            try { qrProducer.publish(saved, buildQrUrl(request, saved.getId())); } catch (RuntimeException ignored) {}
            mv.setAttribute("qrImageUrl", QrCodeService.buildImageUrl(request.getContextPath(), saved.getId()));
        }
        return mv;
    }

    @AuthRequired(value = "user", roles = {"medecin"}, redirect = "/login")
    @UrlMapping(value = "/patient/delete", method = "POST")
    public ModelAndView delete(@RequestParam("id") int id) {
        repository.delete(id);
        ModelAndView mv = new ModelAndView();
        mv.setUrl("patient/liste");
        mv.setAttribute("patients", repository.findAll());
        mv.setAttribute("role", "medecin");
        mv.setAttribute("message", "Patient supprimé avec succès.");
        return mv;
    }

    private String buildQrUrl(HttpServletRequest request, int patientId) {
        String host = "172.20.10.11"; //findLanIpv4();

        StringBuilder url = new StringBuilder();
        url.append(request.isSecure() ? "https://" : "http://")
           .append(host);

        int port = request.getServerPort();
        if (!(request.isSecure() && port == 443) && !(!request.isSecure() && port == 80)) {
            url.append(':').append(port);
        }

        url.append(request.getContextPath())
           .append("/patient/qr-details?id=")
           .append(patientId);
        return url.toString();
    }

    private String findLanIpv4() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                if (!networkInterface.isUp() || networkInterface.isLoopback()) continue;

                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    if (address instanceof Inet4Address && !address.isLoopbackAddress()) {
                        return address.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {
        }

        return requestServerNameFallback();
    }

    private String requestServerNameFallback() {
        return "localhost";
    }
}

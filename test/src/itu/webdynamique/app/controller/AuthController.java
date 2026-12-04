package itu.webdynamique.app.controller;

import itu.webdynamique.app.model.UserAccount;
import itu.webdynamique.app.service.AuthService;
import itu.webdynamique.framework.ModelAndView;
import itu.webdynamique.framework.annotation.Controller;
import itu.webdynamique.framework.annotation.RequestParam;
import itu.webdynamique.framework.annotation.UrlMapping;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final AuthService authService = new AuthService();

    @UrlMapping("/")
    public ModelAndView home(HttpServletRequest request) {
        ModelAndView mv = new ModelAndView();
        mv.setUrl("auth/home");
        HttpSession session = request.getSession(false);
        mv.setAttribute("username", session == null ? null : session.getAttribute("user"));
        mv.setAttribute("role", session == null ? null : session.getAttribute("role"));
        return mv;
    }

    @UrlMapping("/login")
    public ModelAndView loginPage() {
        ModelAndView mv = new ModelAndView();
        mv.setUrl("auth/login");
        return mv;
    }

    @UrlMapping(value = "/login/auth", method = "POST")
    public ModelAndView login(@RequestParam("username") String username,
                              @RequestParam("password") String password,
                              HttpServletRequest request) {
        UserAccount account = authService.authenticate(username, password);
        if (account == null) {
            ModelAndView mv = new ModelAndView();
            mv.setUrl("auth/login");
            mv.setAttribute("error", "Nom d'utilisateur ou mot de passe incorrect.");
            return mv;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("user", account.getUsername());
        session.setAttribute("role", account.getRole());
        session.setAttribute("patientCin", account.getPatientCin());

        ModelAndView mv = new ModelAndView();
        mv.setUrl("auth/home");
        mv.setAttribute("username", account.getUsername());
        mv.setAttribute("role", account.getRole());
        mv.setAttribute("message", "Connexion réussie.");
        return mv;
    }

    @UrlMapping(value = "/logout", method = "GET")
    public ModelAndView logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();

        ModelAndView mv = new ModelAndView();
        mv.setUrl("auth/login");
        mv.setAttribute("message", "Vous avez été déconnecté.");
        return mv;
    }

    @UrlMapping("/forbidden")
    public ModelAndView forbidden() {
        ModelAndView mv = new ModelAndView();
        mv.setUrl("auth/forbidden");
        return mv;
    }
}

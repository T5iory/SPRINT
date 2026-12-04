package itu.webdynamique.framework;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import itu.webdynamique.framework.annotation.AuthRequired;
import jakarta.servlet.http.HttpSession;

@MultipartConfig
public class FrontServlet extends HttpServlet {

    private Map<VerbUrl, Mapping> urlMappingMap;

    
    private String prefixe;
    private String suffixe;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

       
        ServletContext servletContext = config.getServletContext();
        Object attribute = servletContext.getAttribute(
            FrameworkContextListener.MAPPING_MAP_ATTRIBUTE
        );

        if (attribute instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<VerbUrl, Mapping> sharedMap = (Map<VerbUrl, Mapping>) attribute;
            this.urlMappingMap = sharedMap;
        } else {
            this.urlMappingMap = new HashMap<>();
            String packageToScan = config.getInitParameter("package_controllers");
            MappingInitializer initializer = new MappingInitializer();
            initializer.initializeMappings(packageToScan, this.urlMappingMap);
        }

        this.prefixe = config.getInitParameter("prefixe");
        this.suffixe = config.getInitParameter("suffixe");

        System.out.println("[Framework] prefixe = " + prefixe);
        System.out.println("[Framework] suffixe = " + suffixe);
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String httpMethod   = request.getMethod().toUpperCase();
        String contextPath  = request.getContextPath();
        String requestedUrl = request.getRequestURI().substring(contextPath.length());

        if (requestedUrl.equals("/") || requestedUrl.isEmpty()) {
            requestedUrl = "/";
        }

        if (requestedUrl.startsWith("/qrcodes/")) {
            String fileName = requestedUrl.substring("/qrcodes/".length());
            String realPath = getServletContext().getRealPath("/qrcodes/" + fileName);
            if (realPath != null && fileName.matches("patient-[0-9]+\\.png")) {
                File file = new File(realPath);
                if (file.isFile()) {
                    response.setContentType("image/png");
                    response.setContentLengthLong(file.length());
                    Files.copy(file.toPath(), response.getOutputStream());
                    return;
                }
            }
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        VerbUrl cle = new VerbUrl(requestedUrl, httpMethod);

        if (urlMappingMap.containsKey(cle)) {
            Mapping mapping = urlMappingMap.get(cle);

            try {
                Class<?> laClasse  = Class.forName(mapping.getClassName());
                Object instance = laClasse.getDeclaredConstructor().newInstance();

                // 1. Data binding sur les attributs du contrôleur (si le contrôleur a des champs)
                itu.webdynamique.framework.util.DataBinder.bindControllerAttributes(instance, request);

                Method laMethode = null;
                for (Method m : laClasse.getDeclaredMethods()) {
                    if (m.getName().equals(mapping.getMethodName())) {
                        laMethode = m;
                        break;
                    }
                }

                if (laMethode == null) {
                    throw new NoSuchMethodException("Methode " + mapping.getMethodName() + " non trouvee dans " + laClasse.getName());
                }

                if (laMethode.isAnnotationPresent(AuthRequired.class)) {
                    HttpSession session = request.getSession(false);
                    AuthRequired authRequired = laMethode.getAnnotation(AuthRequired.class);

                    boolean isConnected = session != null && session.getAttribute(authRequired.value()) != null;
                    if (!isConnected) {
                        response.sendRedirect(request.getContextPath() + authRequired.redirect());
                        return;
                    }

                    if (authRequired.roles() != null && authRequired.roles().length > 0) {
                        String roleAttributeName = authRequired.roleAttribute();
                        Object sessionRoleObj = session.getAttribute(roleAttributeName);
                        String sessionRole = sessionRoleObj == null ? null : String.valueOf(sessionRoleObj);

                        boolean hasRole = false;
                        for (String role : authRequired.roles()) {
                            if (role != null && role.equalsIgnoreCase(sessionRole)) {
                                hasRole = true;
                                break;
                            }
                        }

                        if (!hasRole) {
                            response.sendRedirect(request.getContextPath() + "/forbidden");
                            return;
                        }
                    }
                }

                // 2. Data binding sur les arguments de la méthode
                Object[] args = itu.webdynamique.framework.util.DataBinder.resolveMethodArguments(laMethode, request);

                // 3. Invocation
                Object resultat = laMethode.invoke(instance, args);

                if (resultat instanceof ModelAndView) {
                    ModelAndView mv = (ModelAndView) resultat;
                    String cheminJsp = prefixe + mv.getUrl() + suffixe;
                    if (!cheminJsp.startsWith("/")) {
                        cheminJsp = "/" + cheminJsp;
                    }

                    for (Map.Entry<String, Object> entry : mv.getData().entrySet()) {
                        request.setAttribute(entry.getKey(), entry.getValue());
                    }

                    RequestDispatcher dispatcher = getServletContext().getRequestDispatcher(cheminJsp);
                    dispatcher.forward(request, response);

                } else {
                    out.println("Methode executee. (pas de ModelAndView retourne)");
                }

            } catch (Exception e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.println("Erreur : " + e.getMessage());
                e.printStackTrace();
            }
            return;
        }

        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        out.println("=== URL non supportee ===");
        out.println("Demandee : " + cle);
        out.println("");
        out.println("URLs disponibles :");
        for (VerbUrl k : urlMappingMap.keySet()) {
            out.println("  " + k);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}
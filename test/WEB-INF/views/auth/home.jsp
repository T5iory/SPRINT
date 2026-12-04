<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><title>Accueil</title>
<style>body{font-family:Arial;background:#eef3f8;margin:0}.box{max-width:760px;margin:50px auto;background:white;padding:30px;border-radius:10px;box-shadow:0 4px 18px #ccd5df}.btn{display:inline-block;margin:8px 8px 8px 0;padding:10px 14px;background:#2563eb;color:white;text-decoration:none;border-radius:5px}.success{color:#166534}</style>
</head><body><main class="box"><h1>Application monolithique de gestion des patients</h1>
<p class="success">${message}</p>
<p>Profil : <b>${role != null ? role : "publique / anonyme"}</b>
${username != null ? " — utilisateur : " : ""}${username != null ? username : ""}</p>
<a class="btn" href="${pageContext.request.contextPath}/patients">Voir les patients</a>
<a class="btn" href="${pageContext.request.contextPath}/login">Se connecter</a>
<a class="btn" href="${pageContext.request.contextPath}/logout">Se déconnecter</a>
<hr><p><b>Rôles disponibles :</b> publique (accès accueil/login), patient (consultation de son dossier), médecin (CRUD complet).</p>
</main></body></html>

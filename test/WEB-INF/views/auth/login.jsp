<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><title>Connexion</title>
<style>body{font-family:Arial;background:#eef3f8;margin:0}.box{max-width:420px;margin:80px auto;background:white;padding:28px;border-radius:10px;box-shadow:0 4px 18px #ccd5df}label{display:block;margin-top:14px;font-weight:bold}input{width:100%;padding:10px;margin-top:6px;box-sizing:border-box}button,.btn{display:inline-block;margin-top:18px;padding:10px 16px;border:0;border-radius:5px;background:#2563eb;color:white;text-decoration:none}.error{color:#b91c1c}.info{color:#166534}</style>
</head><body><main class="box"><h1>Gestion des patients</h1>
<p class="error">${error}</p><p class="info">${message}</p>
<form action="${pageContext.request.contextPath}/login/auth" method="POST">
<label>Utilisateur</label><input name="username" required>
<label>Mot de passe</label><input type="password" name="password" required>
<button type="submit">Se connecter</button>
</form>
<p><b>Comptes de démonstration</b><br>Patient : patient / patient123<br>Médecin : medecin / medecin123</p>
<a class="btn" href="${pageContext.request.contextPath}/">Accueil public</a>
</main></body></html>

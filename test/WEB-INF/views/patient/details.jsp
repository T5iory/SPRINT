<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><title>Dossier patient</title>
<style>body{font-family:Arial;background:#eef3f8;margin:0}.box{max-width:700px;margin:40px auto;background:white;padding:28px;border-radius:10px}.grid{display:grid;grid-template-columns:1fr 1fr;gap:12px}.item{border-bottom:1px solid #e5e7eb;padding:8px}.btn{display:inline-block;margin:15px 6px 0 0;padding:9px 13px;background:#2563eb;color:white;text-decoration:none;border-radius:5px}.success{color:#166534}.qr-zone{text-align:center;margin-top:24px;border-top:1px solid #e5e7eb;padding-top:20px}.qr-zone img{width:280px;height:280px}</style>
</head><body><main class="box"><h1>Dossier du patient</h1><p class="success">${message}</p>
<div class="grid">
<div class="item"><b>ID</b><br>${patient.id}</div><div class="item"><b>CIN</b><br>${patient.cin}</div>
<div class="item"><b>Nom</b><br>${patient.nom}</div><div class="item"><b>Prénom</b><br>${patient.prenom}</div>
<div class="item"><b>Date de naissance</b><br>${patient.dateNaissance}</div><div class="item"><b>Lieu de naissance</b><br>${patient.lieuNaissance}</div>
<div class="item"><b>Sexe</b><br>${patient.sexe}</div><div class="item"><b>Téléphone</b><br>${patient.telephone}</div>
<div class="item"><b>E-mail</b><br>${patient.email}</div><div class="item"><b>Adresse</b><br>${patient.adresse}</div>
</div>
<div class="qr-zone">
    <h2>QR Code du Patient</h2>
    <p style="color:#6b7280;font-size:13px">Genere par le programme autonome qr-worker via RabbitMQ (dossier <b>qrcodes/</b>). Si l'image ne s'affiche pas encore, attendre 1-2 s puis rafraichir la page.</p>
    <img src="${qrImageUrl}" alt="QR Code du patient">
    <br>
    <a class="btn" href="${qrImageUrl}" download>Télécharger le QR Code</a>
</div>
<a class="btn" href="${pageContext.request.contextPath}/patients">Retour à la liste</a>
<% if ("medecin".equals(String.valueOf(request.getAttribute("role")))) { %>
<a class="btn" href="${pageContext.request.contextPath}/patient/edit?id=${patient.id}">Modifier</a>
<% } %>
</main></body></html>

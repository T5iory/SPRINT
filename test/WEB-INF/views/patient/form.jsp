<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><title>${titre}</title>
<style>body{font-family:Arial;background:#eef3f8;margin:0}.box{max-width:700px;margin:40px auto;background:white;padding:28px;border-radius:10px}.grid{display:grid;grid-template-columns:1fr 1fr;gap:14px}label{display:block;font-weight:bold;margin-bottom:5px}input,select{width:100%;padding:9px;box-sizing:border-box}.full{grid-column:1/3}.btn{display:inline-block;margin-top:16px;padding:10px 14px;border:0;border-radius:5px;background:#2563eb;color:white;text-decoration:none}</style>
</head><body><main class="box"><h1>${titre}</h1>
<form action="${pageContext.request.contextPath}/patient/${action}" method="POST">
<input type="hidden" name="id" value="${patient.id}">
<div class="grid">
<div><label>Nom</label><input name="nom" value="${patient.nom}" required></div>
<div><label>Prénom</label><input name="prenom" value="${patient.prenom}" required></div>
<div><label>Date de naissance</label><input type="date" name="dateNaissance" value="${patient.dateNaissance}" required></div>
<div><label>Lieu de naissance</label><input name="lieuNaissance" value="${patient.lieuNaissance}" required></div>
<div><label>Sexe</label><select name="sexe"><option ${patient.sexe == 'Masculin' ? 'selected' : ''}>Masculin</option><option ${patient.sexe == 'Feminin' ? 'selected' : ''}>Feminin</option></select></div>
<div><label>CIN</label><input name="cin" value="${patient.cin}" required></div>
<div><label>Téléphone</label><input name="telephone" value="${patient.telephone}"></div>
<div><label>E-mail</label><input type="email" name="email" value="${patient.email}"></div>
<div class="full"><label>Adresse</label><input name="adresse" value="${patient.adresse}"></div>
</div><button class="btn" type="submit">Enregistrer</button>
<a class="btn" href="${pageContext.request.contextPath}/patients">Annuler</a>
</form></main></body></html>

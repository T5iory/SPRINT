<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List,itu.webdynamique.app.model.Patient" %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><title>Liste des patients</title>
<style>body{font-family:Arial;background:#eef3f8;margin:0}.box{max-width:1000px;margin:40px auto;background:white;padding:25px;border-radius:10px}table{border-collapse:collapse;width:100%}th,td{border:1px solid #dbe3ec;padding:9px;text-align:left}th{background:#2563eb;color:white}.btn{display:inline-block;padding:8px 12px;margin:3px;background:#2563eb;color:white;text-decoration:none;border-radius:4px}.danger{background:#dc2626}.success{color:#166534}</style>
</head><body><main class="box"><h1>Liste des patients</h1><p class="success">${message}</p>
<a class="btn" href="${pageContext.request.contextPath}/">Accueil</a>
<% if ("medecin".equals(String.valueOf(request.getAttribute("role")))) { %>
<a class="btn" href="${pageContext.request.contextPath}/patient/form">Ajouter un patient</a>
<% } %>
<table><thead><tr><th>ID</th><th>Nom</th><th>Prénom</th><th>CIN</th><th>Téléphone</th><th>Actions</th></tr></thead><tbody>
<% List<Patient> patients=(List<Patient>)request.getAttribute("patients"); if(patients!=null){for(Patient p:patients){ %>
<tr><td><%=p.getId()%></td><td><%=p.getNom()%></td><td><%=p.getPrenom()%></td><td><%=p.getCin()%></td><td><%=p.getTelephone()%></td>
<td><a class="btn" href="${pageContext.request.contextPath}/patient/details?id=<%=p.getId()%>">Voir</a>
<% if ("medecin".equals(String.valueOf(request.getAttribute("role")))) { %>
<a class="btn" href="${pageContext.request.contextPath}/patient/edit?id=<%=p.getId()%>">Modifier</a>
<form style="display:inline" action="${pageContext.request.contextPath}/patient/delete" method="POST"><input type="hidden" name="id" value="<%=p.getId()%>"><button class="btn danger" type="submit" onclick="return confirm('Supprimer ce patient ?')">Supprimer</button></form>
<% } %></td></tr>
<% }} %>
</tbody></table></main></body></html>

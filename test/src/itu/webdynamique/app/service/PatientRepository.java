package itu.webdynamique.app.service;

import itu.webdynamique.app.model.Patient;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientRepository {

    public List<Patient> findAll() {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT id, nom, prenom, date_naissance, lieu_naissance, sexe, adresse, cin, telephone, email FROM patient ORDER BY id";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) patients.add(map(result));
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de lecture des patients", e);
        }
        return patients;
    }

    public Patient findById(int id) {
        String sql = "SELECT id, nom, prenom, date_naissance, lieu_naissance, sexe, adresse, cin, telephone, email FROM patient WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? map(result) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de recherche du patient", e);
        }
    }

    public Patient findByCin(String cin) {
        if (cin == null) return null;
        String sql = "SELECT id, nom, prenom, date_naissance, lieu_naissance, sexe, adresse, cin, telephone, email FROM patient WHERE cin = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cin);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? map(result) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de recherche du patient par CIN", e);
        }
    }

    public Patient create(Patient patient) {
        String sql = "INSERT INTO patient(nom, prenom, date_naissance, lieu_naissance, sexe, adresse, cin, telephone, email) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, patient);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) patient.setId(keys.getInt(1));
            }
            return patient;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de création du patient", e);
        }
    }

    public Patient update(Patient patient) {
        String sql = "UPDATE patient SET nom=?, prenom=?, date_naissance=?, lieu_naissance=?, sexe=?, adresse=?, cin=?, telephone=?, email=? WHERE id=?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, patient);
            statement.setInt(10, patient.getId());
            return statement.executeUpdate() > 0 ? patient : null;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de modification du patient", e);
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM patient WHERE id=?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de suppression du patient", e);
        }
    }

    private void bind(PreparedStatement statement, Patient patient) throws SQLException {
        statement.setString(1, patient.getNom());
        statement.setString(2, patient.getPrenom());
        statement.setString(3, patient.getDateNaissance());
        statement.setString(4, patient.getLieuNaissance());
        statement.setString(5, patient.getSexe());
        statement.setString(6, patient.getAdresse());
        statement.setString(7, patient.getCin());
        statement.setString(8, patient.getTelephone());
        statement.setString(9, patient.getEmail());
    }

    private Patient map(ResultSet result) throws SQLException {
        return new Patient(
            result.getInt("id"),
            result.getString("nom"),
            result.getString("prenom"),
            result.getString("date_naissance"),
            result.getString("lieu_naissance"),
            result.getString("sexe"),
            result.getString("adresse"),
            result.getString("cin"),
            result.getString("telephone"),
            result.getString("email")
        );
    }
}

package itu.webdynamique.app.service;

import itu.webdynamique.app.model.UserAccount;
import java.sql.*;

public class AuthService {
    public UserAccount authenticate(String username, String password) {
        if (username == null || password == null) return null;

        String sql = "SELECT username, password, role, patient_cin FROM user_account WHERE username=?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                if (!password.equals(result.getString("password"))) return null;
                return new UserAccount(
                    result.getString("username"),
                    result.getString("password"),
                    result.getString("role"),
                    result.getString("patient_cin")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur d'authentification avec MySQL", e);
        }
    }
}

package itu.webdynamique.app.model;

public class UserAccount {
    private String username;
    private String password;
    private String role;
    private String patientCin;

    public UserAccount(String username, String password, String role, String patientCin) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.patientCin = patientCin;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getPatientCin() { return patientCin; }
}

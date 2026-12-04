CREATE DATABASE IF NOT EXISTS sprint1_patient
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'sprint1'@'localhost' IDENTIFIED BY 'sprint123';
GRANT ALL PRIVILEGES ON sprint1_patient.* TO 'sprint1'@'localhost';
FLUSH PRIVILEGES;

USE sprint1_patient;

DROP TABLE IF EXISTS user_account;
DROP TABLE IF EXISTS patient;

CREATE TABLE patient (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    date_naissance VARCHAR(20),
    lieu_naissance VARCHAR(150),
    sexe VARCHAR(20),
    adresse VARCHAR(255),
    cin VARCHAR(30) UNIQUE,
    telephone VARCHAR(30),
    email VARCHAR(150)
);

CREATE TABLE user_account (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    patient_cin VARCHAR(30),
    CONSTRAINT fk_account_patient FOREIGN KEY (patient_cin)
        REFERENCES patient(cin)
        ON UPDATE CASCADE
        ON DELETE SET NULL
);

INSERT INTO patient(nom, prenom, date_naissance, lieu_naissance, sexe, adresse, cin, telephone, email) VALUES
('Rakoto', 'Jean', '1995-04-12', 'Antananarivo', 'Masculin', 'Ankadifotsy, Antananarivo', '101231234567', '0340000001', 'rakoto.jean@example.mg'),
('Rasoanaivo', 'Marie', '2001-09-23', 'Fianarantsoa', 'Feminin', 'Ambanidia, Antananarivo', '201231234567', '0340000002', 'marie.rasoanaivo@example.mg');

INSERT INTO user_account(username, password, role, patient_cin) VALUES
('patient', 'patient123', 'patient', '101231234567'),
('medecin', 'medecin123', 'medecin', NULL);

/*cd "/home/tsiory/ITU/L2/S4/WEB DYNAMIQUE/SPRINT"
./script.sh
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 \
  /home/tsiory/Bureau/programmation/JSP/tomcat/tomcat/bin/startup.sh*/
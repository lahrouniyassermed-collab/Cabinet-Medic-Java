package com.cabinet.dao;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            createTables(stmt);
            insertSampleData(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur initialisation base de données: " + e.getMessage(), e);
        }
    }

    private static void createTables(Statement stmt) throws SQLException {
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS roles (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                libelle VARCHAR(50) NOT NULL,
                privileges CLOB
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS utilisateurs (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                nom VARCHAR(100) NOT NULL,
                email VARCHAR(100),
                adresse VARCHAR(200),
                cin VARCHAR(20),
                tel VARCHAR(20),
                sexe VARCHAR(10),
                login VARCHAR(50) UNIQUE NOT NULL,
                mot_de_passe VARCHAR(255) NOT NULL,
                last_login_date DATE,
                date_naissance DATE,
                type_utilisateur VARCHAR(20),
                role_id BIGINT,
                actif BOOLEAN DEFAULT TRUE,
                salaire DOUBLE DEFAULT 0,
                prime DOUBLE DEFAULT 0,
                date_recrutement DATE,
                solde_conge INT DEFAULT 0,
                specialite VARCHAR(100),
                num_cnss VARCHAR(50),
                commission DOUBLE DEFAULT 0,
                FOREIGN KEY (role_id) REFERENCES roles(id)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS patients (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                nom VARCHAR(100) NOT NULL,
                date_naissance DATE,
                sexe VARCHAR(10),
                adresse VARCHAR(200),
                telephone VARCHAR(20),
                assurance VARCHAR(100)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS antecedents (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                patient_id BIGINT NOT NULL,
                categorie VARCHAR(100),
                niveau_de_risque VARCHAR(20),
                description VARCHAR(500),
                FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS dossiers_medicaux (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                patient_id BIGINT UNIQUE NOT NULL,
                date_de_creation DATE,
                FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS actes (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                libelle VARCHAR(100) NOT NULL,
                categorie VARCHAR(100),
                prix_de_base DOUBLE NOT NULL
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS consultations (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                dossier_medical_id BIGINT NOT NULL,
                medecin_id BIGINT NOT NULL,
                date DATE,
                statut VARCHAR(20),
                observation_medecin CLOB,
                FOREIGN KEY (dossier_medical_id) REFERENCES dossiers_medicaux(id) ON DELETE CASCADE,
                FOREIGN KEY (medecin_id) REFERENCES utilisateurs(id)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS interventions_medecin (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                consultation_id BIGINT NOT NULL,
                acte_id BIGINT NOT NULL,
                prix_de_patient DOUBLE,
                num_dent INT,
                FOREIGN KEY (consultation_id) REFERENCES consultations(id) ON DELETE CASCADE,
                FOREIGN KEY (acte_id) REFERENCES actes(id)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS rdv (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                patient_id BIGINT NOT NULL,
                medecin_id BIGINT NOT NULL,
                date DATE,
                heure TIME,
                motif VARCHAR(200),
                statut VARCHAR(20),
                note_medecin VARCHAR(500),
                FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
                FOREIGN KEY (medecin_id) REFERENCES utilisateurs(id)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS medicaments (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                nom VARCHAR(100) NOT NULL,
                laboratoire VARCHAR(100),
                type VARCHAR(50),
                quantite INT DEFAULT 0,
                forme VARCHAR(50),
                remboursable BOOLEAN DEFAULT FALSE,
                prix_unitaire DOUBLE,
                description CLOB
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS ordonnances (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                consultation_id BIGINT NOT NULL,
                patient_id BIGINT NOT NULL,
                date DATE,
                FOREIGN KEY (consultation_id) REFERENCES consultations(id) ON DELETE CASCADE,
                FOREIGN KEY (patient_id) REFERENCES patients(id)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS prescriptions (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                ordonnance_id BIGINT NOT NULL,
                medicament_id BIGINT NOT NULL,
                quantite INT,
                frequence VARCHAR(100),
                duree_en_jours INT,
                FOREIGN KEY (ordonnance_id) REFERENCES ordonnances(id) ON DELETE CASCADE,
                FOREIGN KEY (medicament_id) REFERENCES medicaments(id)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS certificats (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                consultation_id BIGINT NOT NULL,
                patient_id BIGINT NOT NULL,
                date_debut DATE,
                date_fin DATE,
                duree INT,
                note_medecin CLOB,
                FOREIGN KEY (consultation_id) REFERENCES consultations(id) ON DELETE CASCADE,
                FOREIGN KEY (patient_id) REFERENCES patients(id)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS situations_financieres (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                patient_id BIGINT UNIQUE NOT NULL,
                totale_des_actes DOUBLE DEFAULT 0,
                totale_paye DOUBLE DEFAULT 0,
                credit DOUBLE DEFAULT 0,
                statut VARCHAR(20),
                en_promo BOOLEAN DEFAULT FALSE,
                FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS factures (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                patient_id BIGINT NOT NULL,
                situation_financiere_id BIGINT,
                total_facture DOUBLE DEFAULT 0,
                total_paye DOUBLE DEFAULT 0,
                reste DOUBLE DEFAULT 0,
                statut VARCHAR(20),
                date_facture TIMESTAMP,
                FOREIGN KEY (patient_id) REFERENCES patients(id),
                FOREIGN KEY (situation_financiere_id) REFERENCES situations_financieres(id)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS notifications (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                date_creation DATE,
                date_derniere_modification TIMESTAMP,
                modifie_par VARCHAR(100),
                cree_par VARCHAR(100),
                utilisateur_id BIGINT,
                titre VARCHAR(100),
                message CLOB,
                date DATE,
                time TIME,
                type VARCHAR(50),
                priorite VARCHAR(20),
                lu BOOLEAN DEFAULT FALSE
            )
        """);
    }

    private static void insertSampleData(Statement stmt) throws SQLException {
        // Always fix demo passwords in case of corruption
        fixDemoPasswords();

        // Check if data already exists
        var rs = stmt.executeQuery("SELECT COUNT(*) FROM utilisateurs");
        rs.next();
        if (rs.getInt(1) > 0) return;

        // Insert roles
        stmt.execute("""
            INSERT INTO roles (date_creation, libelle, privileges, cree_par)
            VALUES (CURRENT_DATE, 'Administrateur', 'ALL', 'SYSTEM'),
                   (CURRENT_DATE, 'Médecin', 'MEDECIN_MODULE', 'SYSTEM'),
                   (CURRENT_DATE, 'Secrétaire', 'SECRETAIRE_MODULE', 'SYSTEM')
        """);

        String hashAdmin  = BCrypt.hashpw("admin123",      BCrypt.gensalt());
        String hashMed    = BCrypt.hashpw("medecin123",    BCrypt.gensalt());
        String hashSec    = BCrypt.hashpw("secretaire123", BCrypt.gensalt());

        Connection conn = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO utilisateurs (date_creation, nom, email, cin, tel, login, mot_de_passe, type_utilisateur, role_id, actif, cree_par) VALUES (CURRENT_DATE, ?, ?, ?, ?, ?, ?, ?, ?, TRUE, 'SYSTEM')")) {
            ps.setString(1, "Administrateur Système");
            ps.setString(2, "admin@cabinet.ma");
            ps.setString(3, "AB123456");
            ps.setString(4, "0600000001");
            ps.setString(5, "admin");
            ps.setString(6, hashAdmin);
            ps.setString(7, "ADMIN");
            ps.setInt(8, 1);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO utilisateurs (date_creation, nom, email, cin, tel, login, mot_de_passe, type_utilisateur, role_id, actif, specialite, salaire, date_recrutement, cree_par) VALUES (CURRENT_DATE, ?, ?, ?, ?, ?, ?, ?, ?, TRUE, ?, ?, CURRENT_DATE, 'SYSTEM')")) {
            ps.setString(1, "Dr. Youssef Benjelloun");
            ps.setString(2, "dr.youssef@cabinet.ma");
            ps.setString(3, "BC234567");
            ps.setString(4, "0600000002");
            ps.setString(5, "medecin");
            ps.setString(6, hashMed);
            ps.setString(7, "MEDECIN");
            ps.setInt(8, 2);
            ps.setString(9, "Chirurgie Dentaire");
            ps.setDouble(10, 15000);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO utilisateurs (date_creation, nom, email, cin, tel, login, mot_de_passe, type_utilisateur, role_id, actif, salaire, date_recrutement, num_cnss, commission, cree_par) VALUES (CURRENT_DATE, ?, ?, ?, ?, ?, ?, ?, ?, TRUE, ?, CURRENT_DATE, ?, ?, 'SYSTEM')")) {
            ps.setString(1, "Fatima Zahra Alami");
            ps.setString(2, "fatima@cabinet.ma");
            ps.setString(3, "CD345678");
            ps.setString(4, "0600000003");
            ps.setString(5, "secretaire");
            ps.setString(6, hashSec);
            ps.setString(7, "SECRETAIRE");
            ps.setInt(8, 3);
            ps.setDouble(9, 8000);
            ps.setString(10, "CNSS123456");
            ps.setDouble(11, 5.0);
            ps.executeUpdate();
        }

        // Sample patients
        stmt.execute("""
            INSERT INTO patients (date_creation, nom, date_naissance, sexe, adresse, telephone, assurance, cree_par)
            VALUES
                (CURRENT_DATE, 'Ahmed Benali', '1985-03-15', 'MASCULIN', '12 Rue Hassan II, Casablanca', '0661234567', 'CNSS', 'SYSTEM'),
                (CURRENT_DATE, 'Khadija Moussaoui', '1992-07-22', 'FEMININ', '5 Avenue Mohammed V, Rabat', '0672345678', 'CNSS', 'SYSTEM'),
                (CURRENT_DATE, 'Omar Tazi', '1978-11-08', 'MASCULIN', '30 Bd Anfa, Casablanca', '0683456789', 'AMO', 'SYSTEM'),
                (CURRENT_DATE, 'Nadia Berrada', '1995-01-30', 'FEMININ', '15 Rue Foucauld, Marrakech', '0694567890', 'Privé', 'SYSTEM'),
                (CURRENT_DATE, 'Younes Lahcen', '1988-05-12', 'MASCULIN', '7 Rue de la Palmeraie, Fès', '0605678901', 'CNSS', 'SYSTEM')
        """);

        // Sample actes
        stmt.execute("""
            INSERT INTO actes (date_creation, libelle, categorie, prix_de_base, cree_par)
            VALUES
                (CURRENT_DATE, 'Consultation générale', 'Consultation', 200.00, 'SYSTEM'),
                (CURRENT_DATE, 'Détartrage', 'Prophylaxie', 400.00, 'SYSTEM'),
                (CURRENT_DATE, 'Extraction dentaire simple', 'Chirurgie', 600.00, 'SYSTEM'),
                (CURRENT_DATE, 'Obturation composite', 'Soins conservateurs', 500.00, 'SYSTEM'),
                (CURRENT_DATE, 'Couronne céramique', 'Prothèse', 3500.00, 'SYSTEM'),
                (CURRENT_DATE, 'Traitement canalaire (1 canal)', 'Endodontie', 1200.00, 'SYSTEM'),
                (CURRENT_DATE, 'Blanchiment dentaire', 'Esthétique', 2000.00, 'SYSTEM'),
                (CURRENT_DATE, 'Radio dentaire', 'Radiologie', 150.00, 'SYSTEM')
        """);

        // Sample medicaments
        stmt.execute("""
            INSERT INTO medicaments (date_creation, nom, laboratoire, type, quantite, forme, remboursable, prix_unitaire, description, cree_par)
            VALUES
                (CURRENT_DATE, 'Amoxicilline 500mg', 'Sanofi', 'Antibiotique', 100, 'GELULE', TRUE, 45.00, 'Antibiotique pénicilline à large spectre', 'SYSTEM'),
                (CURRENT_DATE, 'Ibuprofène 400mg', 'Bayer', 'Anti-inflammatoire', 150, 'COMPRIME', TRUE, 25.00, 'AINS analgésique et antipyrétique', 'SYSTEM'),
                (CURRENT_DATE, 'Paracétamol 1g', 'Zentiva', 'Analgésique', 200, 'COMPRIME', TRUE, 15.00, 'Analgésique et antipyrétique', 'SYSTEM'),
                (CURRENT_DATE, 'Métronidazole 500mg', 'Maphar', 'Antibiotique', 80, 'COMPRIME', TRUE, 35.00, 'Antibiotique anti-anaérobie', 'SYSTEM'),
                (CURRENT_DATE, 'Lidocaïne 2%', 'Aguettant', 'Anesthésique', 50, 'INJECTABLE', TRUE, 120.00, 'Anesthésique local dentaire', 'SYSTEM')
        """);

        // Sample dossiers medicaux
        stmt.execute("""
            INSERT INTO dossiers_medicaux (date_creation, patient_id, date_de_creation, cree_par)
            VALUES
                (CURRENT_DATE, 1, CURRENT_DATE, 'SYSTEM'),
                (CURRENT_DATE, 2, CURRENT_DATE, 'SYSTEM'),
                (CURRENT_DATE, 3, CURRENT_DATE, 'SYSTEM')
        """);

        // Sample RDV
        stmt.execute("""
            INSERT INTO rdv (date_creation, patient_id, medecin_id, date, heure, motif, statut, cree_par)
            VALUES
                (CURRENT_DATE, 1, 2, DATEADD('DAY', 1, CURRENT_DATE), '09:00', 'Consultation de contrôle', 'PLANIFIE', 'SYSTEM'),
                (CURRENT_DATE, 2, 2, DATEADD('DAY', 1, CURRENT_DATE), '10:30', 'Détartrage', 'CONFIRME', 'SYSTEM'),
                (CURRENT_DATE, 3, 2, DATEADD('DAY', 2, CURRENT_DATE), '14:00', 'Traitement canalaire', 'PLANIFIE', 'SYSTEM'),
                (CURRENT_DATE, 4, 2, DATEADD('DAY', -1, CURRENT_DATE), '11:00', 'Extraction', 'TERMINE', 'SYSTEM'),
                (CURRENT_DATE, 5, 2, DATEADD('DAY', 3, CURRENT_DATE), '15:30', 'Pose couronne', 'PLANIFIE', 'SYSTEM')
        """);

        // Sample situations financieres
        stmt.execute("""
            INSERT INTO situations_financieres (date_creation, patient_id, totale_des_actes, totale_paye, credit, statut, en_promo, cree_par)
            VALUES
                (CURRENT_DATE, 1, 1200.00, 800.00, 400.00, 'ACTIF', FALSE, 'SYSTEM'),
                (CURRENT_DATE, 2, 400.00, 400.00, 0.00, 'SOLDE', FALSE, 'SYSTEM'),
                (CURRENT_DATE, 3, 3500.00, 1000.00, 2500.00, 'EN_RETARD', FALSE, 'SYSTEM')
        """);

        // Sample notifications
        stmt.execute("""
            INSERT INTO notifications (date_creation, utilisateur_id, titre, message, date, time, type, priorite, lu, cree_par)
            VALUES
                (CURRENT_DATE, 3, 'Nouveau RDV', 'RDV planifié pour Ahmed Benali demain à 09h00', CURRENT_DATE, CURRENT_TIME, 'RDV', 'NORMALE', FALSE, 'SYSTEM'),
                (CURRENT_DATE, 3, 'Paiement en attente', 'Omar Tazi a un crédit de 2500 DH', CURRENT_DATE, CURRENT_TIME, 'PAIEMENT', 'HAUTE', FALSE, 'SYSTEM'),
                (CURRENT_DATE, 2, 'Consultation planifiée', '3 consultations prévues aujourd''hui', CURRENT_DATE, CURRENT_TIME, 'INFO', 'NORMALE', FALSE, 'SYSTEM')
        """);
    }

    private static void fixDemoPasswords() {
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            String sql = "UPDATE utilisateurs SET mot_de_passe = ? WHERE login = ?";
            String[][] accounts = {
                { BCrypt.hashpw("admin123",      BCrypt.gensalt()), "admin"      },
                { BCrypt.hashpw("medecin123",    BCrypt.gensalt()), "medecin"    },
                { BCrypt.hashpw("secretaire123", BCrypt.gensalt()), "secretaire" }
            };
            for (String[] account : accounts) {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, account[0]);
                    ps.setString(2, account[1]);
                    ps.executeUpdate();
                }
            }
        } catch (Exception ignored) {
            // Table doesn't exist yet on first run — insertSampleData will handle it
        }
    }
}

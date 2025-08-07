package com.example.gpaconvert.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class DatabaseHandler {
    // Use Configs class for database configuration
    private final Configs config = new Configs();

    private String getConnectionString() {
        return "jdbc:mysql://" + config.dbHost + ":" + config.dbPort + "/" +
                config.dbName + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

    public Connection getDbConnection() throws ClassNotFoundException, SQLException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(getConnectionString(), config.dbUser, config.dbPass);
    }

    // User authentication methods


    public boolean insertUser(String username, String password) throws SQLException, ClassNotFoundException {
        String insertQuery = "INSERT INTO " + Const.USERS_TABLE + "(" +
                Const.USER_USERNAME + ", " +
                Const.USER_PASSWORD + ") VALUES (?, ?)";

        try (Connection conn = getDbConnection();
             PreparedStatement ps = conn.prepareStatement(insertQuery)) {

            ps.setString(1, username);
            ps.setString(2, hashPassword(password));

            int result = ps.executeUpdate();
            return result > 0;
        }
    }


    public boolean userExists(String username) throws SQLException, ClassNotFoundException {
        String query = "SELECT * FROM " + Const.USERS_TABLE +
                " WHERE " + Const.USER_USERNAME + "=?";

        try (Connection conn = getDbConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            return rs.next(); // Returns true if user exists
        }
    }


    public boolean authenticateUser(String username, String password) throws SQLException, ClassNotFoundException {
        String query = "SELECT * FROM " + Const.USERS_TABLE +
                " WHERE " + Const.USER_USERNAME + "=? AND " +
                Const.USER_PASSWORD + "=?";

        try (Connection conn = getDbConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, username);
            ps.setString(2, hashPassword(password));

            ResultSet rs = ps.executeQuery();

            return rs.next(); // Returns true if credentials match
        }
    }


    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();

            return password;
        }
    }


    public boolean insertStudentGrade(String name, String address, String term, String date,
                                      String subjects, String marks, double gpa) {
        String insertQuery = "INSERT INTO " + Const.STUDENT_GRADES_TABLE + "(" +
                Const.STUDENT_NAME + ", " +
                Const.ADDRESS + ", " +
                Const.TERM + ", " +
                Const.SUBJECT_1 + ", " +
                Const.SUBJECT_2 + ", " +
                Const.SUBJECT_3 + ", " +
                Const.SUBJECT_4 + ", " +
                Const.SUBJECT_5 + ", " +
                Const.SUBJECT_6 + ", " +  // NEW
                Const.SUBJECT_7 + ", " +  // NEW
                Const.SUBJECT_8 + ", " +  // NEW
                Const.GPA + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getDbConnection();
             PreparedStatement ps = conn.prepareStatement(insertQuery)) {

            ps.setString(1, name);
            ps.setString(2, address);
            ps.setString(3, term);

            // Parse subject data for 8 subjects
            String[] subjectArray = subjects.split(",");
            for (int i = 0; i < 8; i++) {  // Changed from 5 to 8
                if (i < subjectArray.length && !subjectArray[i].isEmpty()) {
                    ps.setString(4 + i, subjectArray[i]);
                } else {
                    ps.setString(4 + i, null);
                }
            }

            ps.setDouble(12, gpa);  // Updated from 9 to 12

            ps.executeUpdate();
            System.out.println("Student grade inserted successfully.");
            return true;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ResultSet getAllStudents() {
        String selectQuery = "SELECT * FROM " + Const.STUDENT_GRADES_TABLE;
        try {
            Connection conn = getDbConnection();
            PreparedStatement statement = conn.prepareStatement(selectQuery);
            return statement.executeQuery();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Add a method to delete records
    public boolean deleteStudentRecord(int id) {
        String deleteQuery = "DELETE FROM " + Const.STUDENT_GRADES_TABLE + " WHERE " + Const.STUDENT_ID + " = ?";

        try (Connection conn = getDbConnection();
             PreparedStatement ps = conn.prepareStatement(deleteQuery)) {

            ps.setInt(1, id);
            int rowsDeleted = ps.executeUpdate();

            return rowsDeleted > 0;

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }
}
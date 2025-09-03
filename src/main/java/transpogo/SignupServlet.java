package transpogo;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

//@WebServlet("/SignupServlet")
public class SignupServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Handle GET requests (Redirect to signup page)
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.sendRedirect("signup.html"); // Redirects user to signup page
    }

    // Handle POST requests (Signup Logic)
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirm-password");

        // Validate input fields
        if (username == null || username.isEmpty() ||
            password == null || password.isEmpty() ||
            confirmPassword == null || confirmPassword.isEmpty()) {
            
            response.getWriter().println("<script>alert('Please fill out all fields.');window.history.back();</script>");
            return;
        }

        if (!password.equals(confirmPassword)) {
            response.getWriter().println("<script>alert('Passwords do not match!');window.history.back();</script>");
            return;
        }

        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish Connection
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/vehicle_booking", "root", "NITHYA@2004");

            // Check if username already exists
            String checkUserQuery = "SELECT username FROM userDetail WHERE username=?";
            pst = conn.prepareStatement(checkUserQuery);
            pst.setString(1, username);
            rs = pst.executeQuery();

            if (rs.next()) {
                response.getWriter().println("<script>alert('Username already exists! Try another.');window.history.back();</script>");
                return;
            }

            // Hash the password before storing
            String hashedPassword = hashPassword(password);

            // Insert new user into database
            String insertUserQuery = "INSERT INTO userDetail (username, password, confirmPassword) VALUES (?, ?, ?)";
            pst = conn.prepareStatement(insertUserQuery);
            pst.setString(1, username);
            pst.setString(2, hashedPassword);
            pst.setString(3, hashedPassword);
            int rowsInserted = pst.executeUpdate();

            if (rowsInserted > 0) {
                response.sendRedirect("home.html");  // ✅ Redirects to home.html after successful signup
            } else {
                response.getWriter().println("<script>alert('Sign-up failed. Please try again.');window.history.back();</script>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<script>alert('An error occurred: " + e.getMessage() + "');window.history.back();</script>");
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                if (conn != null) conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    // Password hashing function using SHA-256
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();

            for (byte b : hashBytes) {
                hexString.append(String.format("%02x", b));
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password: " + e.getMessage());
        }
    }
}

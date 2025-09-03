package transpogo;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

//@WebServlet("/FeedbackServlet")
public class FeedbackServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String feedback = request.getParameter("feedback");

        if (feedback == null || feedback.trim().isEmpty()) {
            out.println("<script>alert('Feedback cannot be empty!'); window.history.back();</script>");
            return;
        }

        try {
            String jdbcURL = "jdbc:mysql://localhost:3306/vehicle_booking?useSSL=false&allowPublicKeyRetrieval=true";
            String dbUser = "root";
            String dbPassword = "NITHYA@2004";

            // Load MySQL Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(jdbcURL, dbUser, dbPassword);

            // Insert Feedback
            String sql = "INSERT INTO feedback (message) VALUES (?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, feedback);
            stmt.executeUpdate();

            stmt.close();
            conn.close();

            out.println("<script>alert('Feedback submitted successfully!'); window.location='success.html';</script>");
        } catch (Exception e) {
            out.println("<script>alert('Error: " + e.getMessage().replace("'", "\\'") + "'); window.history.back();</script>");
        }
    }
}

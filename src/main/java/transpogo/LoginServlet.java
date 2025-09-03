package transpogo;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

//@WebServlet("/LoginServlet")  // ✅ Use cleaner URL mapping
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish database connection
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/vehicle_booking",
                "root",
                "NITHYA@2004"
            );

            // Check if user exists
            String sql = "SELECT * FROM user WHERE username=? AND password=?";
            pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, password);
            rs = pst.executeQuery();

            if (rs.next()) {
                // ✅ Successful login
                HttpSession session = request.getSession();
                session.setAttribute("username", username);

                out.println("<script type='text/javascript'>");
                out.println("alert('Login successful! Welcome, " + username + "');");
                out.println("window.location='" + request.getContextPath() + "/home.html';");
                out.println("</script>");
            } else {
                // ✅ User does not exist → insert new record
                String insertSql = "INSERT INTO user (username, password) VALUES (?, ?)";
                pst = conn.prepareStatement(insertSql);
                pst.setString(1, username);
                pst.setString(2, password);
                pst.executeUpdate();

                out.println("<script type='text/javascript'>");
                out.println("alert('New user registered successfully! Please log in again.');");
                out.println("window.location='" + request.getContextPath() + "/loginpage.html';");
                out.println("</script>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<script type='text/javascript'>");
            out.println("alert('An error occurred. Please try again later.');");
            out.println("window.location='" + request.getContextPath() + "/loginpage.html';");
            out.println("</script>");
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                if (conn != null) conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        out.close();
    }
}

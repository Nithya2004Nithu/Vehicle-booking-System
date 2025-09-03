package transpogo;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

//@WebServlet("/BookingServlet")
public class BookingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    // ✅ Database credentials
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/vehicle_booking?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "NITHYA@2004";
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        // ✅ Get form values
        String pickup = request.getParameter("pickup");
        String destination = request.getParameter("destination");
        String date = request.getParameter("date");
        String weightStr = request.getParameter("weight");
        // ✅ Validate empty fields
        if (pickup == null || pickup.isEmpty() ||
            destination == null || destination.isEmpty() ||
            date == null || date.isEmpty() ||
            weightStr == null || weightStr.isEmpty()) {
            response.getWriter().println("<script>alert('Please fill out all fields.');window.history.back();</script>");
            return;
        }
        // ✅ Validate weight value
        int weight;
        try {
            weight = Integer.parseInt(weightStr);
            if (weight <= 0) {
                response.getWriter().println("<script>alert('Weight must be a positive number.');window.history.back();</script>");
                return;
            }
        } catch (NumberFormatException e) {
            response.getWriter().println("<script>alert('Invalid weight value.');window.history.back();</script>");
            return;
        }
        // ✅ Insert booking into database
        try {
            // ✅ Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            // ✅ Establish connection
            try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                 PreparedStatement pst = conn.prepareStatement(
                    "INSERT INTO bookings (pickup, destination, date, weight) VALUES (?, ?, ?, ?)"
                 )) {
                pst.setString(1, pickup);
                pst.setString(2, destination);
                pst.setString(3, date);
                pst.setInt(4, weight);
                int rowsInserted = pst.executeUpdate();
                if (rowsInserted > 0) {
                    // ✅ Redirect to payment page
                    response.sendRedirect("payment.html");
                } else {
                    response.getWriter().println("<script>alert('Booking failed. Please try again.');window.history.back();</script>");
                }
            }
        } catch (ClassNotFoundException e) {
            response.getWriter().println("<script>alert('JDBC Driver not found. Please check your JAR file.');window.history.back();</script>");
            e.printStackTrace();
        } catch (SQLException e) {
            response.getWriter().println("<script>alert('Database error: " + e.getMessage() + "');window.history.back();</script>");
            e.printStackTrace();
        }
    }
}
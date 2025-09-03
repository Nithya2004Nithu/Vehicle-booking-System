package transpogo;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

//@WebServlet("/PaymentServlet")
public class PaymentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String name = request.getParameter("name");
        String cardNumber = request.getParameter("card-number");
        String expiry = request.getParameter("expiry");
        String cvv = request.getParameter("cvv");
        String paymentMethod = request.getParameter("payment-method");

        // Remove spaces from card number for validation
        if (cardNumber != null) {
            cardNumber = cardNumber.replaceAll("\\s+", "");
        }

        if (name == null || name.isEmpty() || cardNumber == null || cardNumber.length() != 16 ||
            expiry == null || expiry.isEmpty() || cvv == null || cvv.length() != 3 || 
            paymentMethod == null || paymentMethod.isEmpty()) {
            out.println("<script>alert('Invalid input. Please check your payment details.');window.history.back();</script>");
            return;
        }

        Connection conn = null;
        PreparedStatement pst = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/vehicle_booking", "root", "NITHYA@2004");

            String sql = "INSERT INTO payments (name, card_number, expiry, cvv, payment_method) VALUES (?, ?, ?, ?, ?)";
            pst = conn.prepareStatement(sql);
            pst.setString(1, name);
            pst.setString(2, cardNumber);
            pst.setString(3, expiry);
            pst.setString(4, cvv);
            pst.setString(5, paymentMethod);

            int rowsInserted = pst.executeUpdate();
            if (rowsInserted > 0) {
                response.sendRedirect("confirmation.html");
            } else {
                out.println("<script>alert('Payment failed. Try again.');window.history.back();</script>");
            }
        } catch (ClassNotFoundException | SQLException e) {
            out.println("<script>alert('Database error: " + e.getMessage() + "');window.history.back();</script>");
            e.printStackTrace();
        } finally {
            try {
                if (pst != null) pst.close();
                if (conn != null) conn.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}
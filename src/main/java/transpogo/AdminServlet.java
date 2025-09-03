package transpogo;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

//@WebServlet("/AdminServlet")
public class AdminServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/vehicle_booking?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "NITHYA@2004";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
        
        PrintWriter out = response.getWriter();
        String action = request.getParameter("action");

        System.out.println("AdminServlet called with action: " + action);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            if ("bookings".equals(action)) {
                String result = getBookingsJson();
                out.print(result);
            } else if ("payments".equals(action)) {
                String result = getPaymentsJson();
                out.print(result);
            } else if ("test".equals(action)) {
                out.print("{\"status\":\"success\",\"message\":\"Servlet is working\"}");
            } else {
                out.print("{\"error\":\"Invalid action. Use 'bookings' or 'payments'\"}");
            }
            
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found: " + e.getMessage());
            out.print("{\"error\":\"Database driver not found\"}");
        } catch (Exception e) {
            System.err.println("Error in AdminServlet: " + e.getMessage());
            e.printStackTrace();
            out.print("{\"error\":\"Server error: " + escapeJson(e.getMessage()) + "\"}");
        } finally {
            out.flush();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
    
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
        response.setStatus(200);
    }

    private String getBookingsJson() {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        StringBuilder json = new StringBuilder();
        
        try {
            conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
            System.out.println("Database connection successful for bookings");
            
            // First check if table exists and has data
            pst = conn.prepareStatement("SELECT COUNT(*) as total FROM bookings");
            rs = pst.executeQuery();
            
            int totalCount = 0;
            if (rs.next()) {
                totalCount = rs.getInt("total");
                System.out.println("Total bookings in database: " + totalCount);
            }
            rs.close();
            pst.close();
            
            if (totalCount == 0) {
                return "[]";
            }
            
            // Get actual data - check what columns exist first
            pst = conn.prepareStatement("SELECT * FROM bookings ORDER BY id DESC LIMIT 50");
            rs = pst.executeQuery();
            
            json.append("[");
            boolean first = true;
            int count = 0;
            
            while (rs.next()) {
                if (!first) {
                    json.append(",");
                }
                
                json.append("{");
                
                // ID is required
                json.append("\"id\":").append(rs.getInt("id"));
                
                // Handle other fields safely
                try { json.append(",\"pickup\":\"").append(escapeJson(rs.getString("pickup"))).append("\""); } 
                catch (SQLException e) { json.append(",\"pickup\":\"N/A\""); }
                
                try { json.append(",\"destination\":\"").append(escapeJson(rs.getString("destination"))).append("\""); } 
                catch (SQLException e) { json.append(",\"destination\":\"N/A\""); }
                
                try { 
                    String dateStr = rs.getDate("date") != null ? rs.getDate("date").toString() : "N/A";
                    json.append(",\"date\":\"").append(dateStr).append("\""); 
                } catch (SQLException e) { json.append(",\"date\":\"N/A\""); }
                
                try { json.append(",\"weight\":").append(rs.getInt("weight")); } 
                catch (SQLException e) { json.append(",\"weight\":0"); }
                
                try { 
                    String createdAt = rs.getTimestamp("created_at") != null ? 
                        rs.getTimestamp("created_at").toString() : "N/A";
                    json.append(",\"created_at\":\"").append(createdAt).append("\""); 
                } catch (SQLException e) { json.append(",\"created_at\":\"N/A\""); }
                
                json.append("}");
                first = false;
                count++;
            }
            
            json.append("]");
            System.out.println("Successfully built JSON for " + count + " bookings");
            return json.toString();
            
        } catch (SQLException e) {
            System.err.println("SQL Error in getBookingsJson: " + e.getMessage());
            e.printStackTrace();
            return "{\"error\":\"Database error: " + escapeJson(e.getMessage()) + "\"}";
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    private String getPaymentsJson() {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        StringBuilder json = new StringBuilder();
        
        try {
            conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
            System.out.println("Database connection successful for payments");
            
            // First check if table exists and has data
            pst = conn.prepareStatement("SELECT COUNT(*) as total FROM payments");
            rs = pst.executeQuery();
            
            int totalCount = 0;
            if (rs.next()) {
                totalCount = rs.getInt("total");
                System.out.println("Total payments in database: " + totalCount);
            }
            rs.close();
            pst.close();
            
            if (totalCount == 0) {
                return "[]";
            }
            
            // Get actual data
            pst = conn.prepareStatement("SELECT * FROM payments ORDER BY id DESC LIMIT 50");
            rs = pst.executeQuery();
            
            json.append("[");
            boolean first = true;
            int count = 0;
            
            while (rs.next()) {
                if (!first) {
                    json.append(",");
                }
                
                json.append("{");
                
                // ID is required
                json.append("\"id\":").append(rs.getInt("id"));
                
                // Handle other fields safely
                try { json.append(",\"name\":\"").append(escapeJson(rs.getString("name"))).append("\""); } 
                catch (SQLException e) { json.append(",\"name\":\"N/A\""); }
                
                try { json.append(",\"card_number\":\"").append(escapeJson(rs.getString("card_number"))).append("\""); } 
                catch (SQLException e) { json.append(",\"card_number\":\"N/A\""); }
                
                try { json.append(",\"payment_method\":\"").append(escapeJson(rs.getString("payment_method"))).append("\""); } 
                catch (SQLException e) { json.append(",\"payment_method\":\"N/A\""); }
                
                try { 
                    String createdAt = rs.getTimestamp("created_at") != null ? 
                        rs.getTimestamp("created_at").toString() : "N/A";
                    json.append(",\"created_at\":\"").append(createdAt).append("\""); 
                } catch (SQLException e) { json.append(",\"created_at\":\"N/A\""); }
                
                json.append("}");
                first = false;
                count++;
            }
            
            json.append("]");
            System.out.println("Successfully built JSON for " + count + " payments");
            return json.toString();
            
        } catch (SQLException e) {
            System.err.println("SQL Error in getPaymentsJson: " + e.getMessage());
            e.printStackTrace();
            return "{\"error\":\"Database error: " + escapeJson(e.getMessage()) + "\"}";
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\b", "\\b")
                  .replace("\f", "\\f")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}
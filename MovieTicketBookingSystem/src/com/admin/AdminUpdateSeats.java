package com.admin;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.connection.DatabaseConnection;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;

@WebServlet("/adminUpdateSeats")
public class AdminUpdateSeats extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Get parameters from the request
        String seatId = request.getParameter("seatId");
        String seatStatus = request.getParameter("seatStatus");

        if (seatId == null || seatStatus == null) {
            response.sendRedirect("adminDashboard.jsp?status=invalid");
            return;
        }

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            // Get database connection
            conn = DatabaseConnection.getConnection();

            // SQL query to update seat status
            String sql = "UPDATE seats SET status = ? WHERE id = ?";

            // Prepare statement
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, seatStatus);
            pstmt.setInt(2, Integer.parseInt(seatId));

            // Execute update
            int rowsUpdated = pstmt.executeUpdate();

            // Check if update was successful
            if (rowsUpdated > 0) {
                response.sendRedirect("adminDashboard.jsp?status=success");
            } else {
                response.sendRedirect("adminDashboard.jsp?status=failure");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("adminDashboard.jsp?status=error");
        } finally {
            // Close resources
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

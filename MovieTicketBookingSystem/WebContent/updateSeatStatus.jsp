<%@ page import="java.sql.*" %>
<%
    String seatId = request.getParameter("seat_id");
    String currentStatus = request.getParameter("current_status");
    int newStatus = Integer.parseInt(currentStatus) == 1 ? 0 : 1;

    Connection con = null;
    PreparedStatement ps = null;
    String url = "jdbc:mysql://localhost:3306/Movie";
    String user = "root";
    String password = "password";

    try {
        Class.forName("com.mysql.jdbc.Driver");
        con = DriverManager.getConnection(url, user, password);
        String sql = "UPDATE seats SET is_booked = ? WHERE id = ?";
        ps = con.prepareStatement(sql);
        ps.setInt(1, newStatus);
        ps.setInt(2, Integer.parseInt(seatId));
        ps.executeUpdate();
        response.sendRedirect("manageSeats.jsp"); // Redirect back to the manage seats page
    } catch (Exception e) {
        e.printStackTrace();
    } finally {
        if (ps != null) try { ps.close(); } catch (SQLException e) { e.printStackTrace(); }
        if (con != null) try { con.close(); } catch (SQLException e) { e.printStackTrace(); }
    }
%>

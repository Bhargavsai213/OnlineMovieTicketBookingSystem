<%@ page import="java.sql.*, java.util.*" %>
<%
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    String url = "jdbc:mysql://localhost:3306/mtbsdb";
    String user = "root";
    String password = "lakshman";

    try {
        Class.forName("com.mysql.jdbc.Driver");
        con = DriverManager.getConnection(url, user, password);
        String sql = "SELECT s.id, s.movie_id, s.seat_number, s.is_booked, m.movie_name " +
                     "FROM seats s " +
                     "JOIN tblmovie m ON s.movie_id = m.movie_id";
        ps = con.prepareStatement(sql);
        rs = ps.executeQuery();
%>
        <table border="1">
            <tr>
                <th>Movie Name</th>
                <th>Seat Number</th>
                <th>Status</th>
                <th>Action</th>
            </tr>
<%
        while (rs.next()) {
            String status = rs.getInt("is_booked") == 1 ? "Booked" : "Available";
%>
            <tr>
                <td><%= rs.getString("movie_name") %></td>
                <td><%= rs.getString("seat_number") %></td>
                <td><%= status %></td>
                <td>
                    <form action="updateSeatStatus.jsp" method="post">
                        <input type="hidden" name="seat_id" value="<%= rs.getInt("id") %>">
                        <input type="hidden" name="current_status" value="<%= rs.getInt("is_booked") %>">
                        <input type="submit" value="Toggle Status">
                    </form>
                </td>
            </tr>
<%
        }
%>
        </table>
<%
    } catch (Exception e) {
        e.printStackTrace();
    } finally {
        if (rs != null) try { rs.close(); } catch (SQLException e) { e.printStackTrace(); }
        if (ps != null) try { ps.close(); } catch (SQLException e) { e.printStackTrace(); }
        if (con != null) try { con.close(); } catch (SQLException e) { e.printStackTrace(); }
    }
%>

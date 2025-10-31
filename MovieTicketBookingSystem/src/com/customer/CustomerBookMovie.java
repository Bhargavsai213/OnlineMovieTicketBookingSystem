package com.customer;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import com.connection.DatabaseConnection;

@WebServlet("/CustomerBookMovie")
public class CustomerBookMovie extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int id = 0;
        int movieId = Integer.parseInt(request.getParameter("movieId"));
        String movieName = request.getParameter("movieName");
        String bookingDate = request.getParameter("bookingDate");
        String showTime = request.getParameter("showTime");
        int noOfPerson = Integer.parseInt(request.getParameter("noOfPerson"));
        double moviePrice = Double.parseDouble(request.getParameter("moviePrice"));
        double finalAmount = noOfPerson * moviePrice;

        HttpSession hs = request.getSession();
        hs.setAttribute("finalAmount", finalAmount);

        try {
            ResultSet rs = DatabaseConnection.getResultFromSqlQuery("SELECT seats_available FROM tblmovie WHERE movie_id = '" + movieId + "'");
            if (rs.next()) {
                int seatsAvailable = rs.getInt("seats_available");
                if (seatsAvailable >= noOfPerson) {
                    int i = DatabaseConnection.insertUpdateFromSqlQuery("INSERT INTO tblmoviebooking (id, customer_name, email, mobile, movie_id, movie_name, book_date, movie_show_time, no_of_Person, finalAmount, seats_booked) VALUES ('" + id + "', '" + hs.getAttribute("customer_name") + "', '" + hs.getAttribute("email") + "', '" + hs.getAttribute("customer_mobile") + "', '" + movieId + "', '" + movieName + "', '" + bookingDate + "', '" + showTime + "', '" + noOfPerson + "', '" + finalAmount + "', '" + noOfPerson + "')");
                    if (i > 0) {
                        DatabaseConnection.insertUpdateFromSqlQuery("UPDATE tblmovie SET seats_available = seats_available - '" + noOfPerson + "' WHERE movie_id = '" + movieId + "'");
                        response.sendRedirect("customer-proceed-payment.jsp");
                    }
                } else {
                    hs.setAttribute("message", "Not enough seats available!");
                    response.sendRedirect("customer-view-movie-list.jsp");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

package com.customer;

import java.io.IOException;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.*;
import java.sql.ResultSet;
import java.util.Random;
import java.util.UUID;

import javax.servlet.http.HttpSession;

import com.connection.DatabaseConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/CustomerLogin")
public class CustomerLogin extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String uname = request.getParameter("uname");
            String pass = request.getParameter("upass");
            String vercode = request.getParameter("vercode");
            String captchaDB = null;
            HttpSession hs = (HttpSession) request.getSession();
            String token = UUID.randomUUID().toString(); // Generate token
            Random random = new Random();
            int newRandomCaptcha = random.nextInt(9000) + 10000;
            Connection con = DatabaseConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet captchResultSet = DatabaseConnection.getResultFromSqlQuery("select * from tblcaptcha");
            if (captchResultSet.next()) {
                captchaDB = captchResultSet.getString(1);
            }
            if (captchaDB.equals(vercode)) {
                ResultSet resultset = st.executeQuery("select * from tblcustomer where uname='" + uname + "' AND upass='" + pass + "'");
                if (resultset.next()) {
                    hs.setAttribute("uname", resultset.getString("uname"));
                    hs.setAttribute("customer_name", resultset.getString("customer_name"));
                    hs.setAttribute("email", resultset.getString("email"));
                    hs.setAttribute("customer_mobile", resultset.getString("mobile_no"));
                    hs.setAttribute("authToken", token); // Store token in session
                    int update = DatabaseConnection.insertUpdateFromSqlQuery("update tblcaptcha set captcha='" + newRandomCaptcha + "'");
                    response.sendRedirect("customer-dashboard.jsp?token=" + URLEncoder.encode(token, "UTF-8"));
                } else {
                    String message = "You have entered wrong credentials";
                    hs.setAttribute("credential", message);
                    response.sendRedirect("customer-login.jsp");
                    int update = DatabaseConnection.insertUpdateFromSqlQuery("update tblcaptcha set captcha='" + newRandomCaptcha + "'");
                }
            } else {
                String message = "You have entered an invalid verification code";
                hs.setAttribute("verificationCode", message);
                response.sendRedirect("customer-login.jsp");
                int update = DatabaseConnection.insertUpdateFromSqlQuery("update tblcaptcha set captcha='" + newRandomCaptcha + "'");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

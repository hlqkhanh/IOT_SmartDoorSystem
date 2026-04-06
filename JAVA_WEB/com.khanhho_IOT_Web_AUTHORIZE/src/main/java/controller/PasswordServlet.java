package controller;

import entity.SecurityKey;
import entity.StatusVariable;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import utils.ESPRequestSender;

@WebServlet(name = "PasswordServlet", urlPatterns = {"/Password"})
public class PasswordServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("Password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String formMessage = (String) request.getParameter("formMessage");
        String oldpass = (String) request.getParameter("oldpass");
        String newpass = (String) request.getParameter("newpass");

        HttpSession session = request.getSession();
        if (formMessage.equalsIgnoreCase("keypad")) {
            String responseMessage = ESPRequestSender.sendEdit("keypad", oldpass, newpass);

            Boolean statusNoti = null;
            if (responseMessage.equalsIgnoreCase("Đổi mật khẩu thành công")) {
                statusNoti = true;
            } else {
                statusNoti = false;
            }

            session.setAttribute("methodNoti", "keypad");
            session.setAttribute("titleNoti", "Thay đổi password");
            session.setAttribute("statusNoti", statusNoti);
            session.setAttribute("messageNoti", responseMessage);

        } else if (formMessage.equalsIgnoreCase("key")) {
            if (oldpass.equals(SecurityKey.getSECURITY_KEY())) {
                SecurityKey.setSECURITY_KEY(newpass);

                session.setAttribute("methodNoti", "key");
                session.setAttribute("titleNoti", "Thay đổi security key");
                session.setAttribute("statusNoti", true);
                session.setAttribute("messageNoti", "Security key đã được thay đổi trong hệ thống");
            }else{
                session.setAttribute("methodNoti", "key");
                session.setAttribute("titleNoti", "Thay đổi security key");
                session.setAttribute("statusNoti", false);
                session.setAttribute("messageNoti", "Security key cũ không đúng");
            }

        }

        request.getRequestDispatcher("Password.jsp").forward(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}

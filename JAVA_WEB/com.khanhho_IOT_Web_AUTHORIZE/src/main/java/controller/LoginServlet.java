/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import entity.IPAddress;
import entity.SmartDoor;
import entity.User;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.SmartDoorService;
import service.UserService;
import utils.FlaskRequestSender;

/**
 *
 * @author khanhho
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/Login"})
public class LoginServlet extends HttpServlet {
    private UserService userService = new UserService();
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
    }

    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = null;
        if(session != null){
            user = (User)session.getAttribute("user");
        }

        if(user!=null){
            session.removeAttribute("user");
            response.sendRedirect("Home");
            return;
        }
        
        request.getRequestDispatcher("Login.jsp").forward(request, response);
    }

 
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        // 👉 Gọi Flask API thay vì userService
        User user = FlaskRequestSender.sendLoginUser(username, password);
        if(user!=null){
            SmartDoorService smartDoorService = new SmartDoorService();
            SmartDoor door = smartDoorService.getDoorById(user.getDoors().getFirst());
            IPAddress.setESP_IP(door.getIpAddress());
            
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            response.sendRedirect("Home");
        }else{
            Boolean checkLogin = false;
            request.setAttribute("checkLogin", checkLogin);
            request.getRequestDispatcher("Login.jsp").forward(request, response);
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}

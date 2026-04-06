package controller;

import entity.SmartDoor;
import entity.User;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.SmartDoorService;
import service.UserService;
import utils.FlaskRequestSender;

@WebServlet(name = "RegisterServlet", urlPatterns = { "/Register" })
public class RegisterServlet extends HttpServlet {

    private UserService userService = new UserService();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("Register.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String key = request.getParameter("key");
        String espId = request.getParameter("espId");

        
        SmartDoorService smartDoorService = new SmartDoorService();
        Boolean checkRegister = smartDoorService.checkValidESP(espId, key);
        HttpSession session = request.getSession();
        
        boolean isSuccess = false;
        boolean doorExists = false;
        
        SmartDoor door = smartDoorService.getDoorByEspId(espId);
        
        if (checkRegister) {
            isSuccess = FlaskRequestSender.sendRegisterUser(username, fullname, email, phone, password, door.getDoorId()+"");
        
        }
        
        if(checkRegister==false){
            session.setAttribute("methodNoti", "Register");
            session.setAttribute("titleNoti", "Đăng kí tài khoản");
            session.setAttribute("statusNoti", false);
            session.setAttribute("messageNoti", "ESP ID và Security Key không khớp");
        }else if(isSuccess){
            session.setAttribute("methodNoti", "Register");
            session.setAttribute("titleNoti", "Đăng kí tài khoản");
            session.setAttribute("statusNoti", isSuccess);
            session.setAttribute("messageNoti", "Tài khoản đã tạo! Vui lòng đăng nhập");
        }else{
            session.setAttribute("methodNoti", "Register");
            session.setAttribute("titleNoti", "Đăng kí tài khoản");
            session.setAttribute("statusNoti", false);
            session.setAttribute("messageNoti", "Đã có lỗi không xác định xảy ra");
        }

        request.getRequestDispatcher("Register.jsp").forward(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }

}

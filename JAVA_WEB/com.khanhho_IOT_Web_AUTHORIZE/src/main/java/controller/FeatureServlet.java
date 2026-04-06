package controller;

import entity.StatusVariable;
import entity.User;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import utils.ESPRequestSender;
import utils.FlaskRequestSender;

@WebServlet(name = "FeatureServlet", urlPatterns = {"/Feature"})
public class FeatureServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("Feature.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String message = request.getParameter("message");

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        String form = "";
        if (message.equals("form1")) {

            if (StatusVariable.cameraOn) {
                FlaskRequestSender.sendStop_Camera();  // Tắt camera nếu đang bật
                form = "form1_off";
                StatusVariable.cameraOn = false;
            } else {
                FlaskRequestSender.sendStart_Camera(); // Bật camera nếu đang tắt
                form = "form1_on";
                StatusVariable.cameraOn = true;
            }

        } else if (message.equals("form2")) {
            form = "form2";
            
            String responseMessage = ESPRequestSender.sendWarning("Web");

            Boolean statusNoti = responseMessage.startsWith("Warning signal sent") ? true : false;
            
            if(statusNoti)
                responseMessage = "Cảnh báo sẽ được gửi đến mail sau 5s";
            

            session.setAttribute("methodNoti", "Warning");
            session.setAttribute("titleNoti", "Gửi báo động");
            session.setAttribute("statusNoti", statusNoti);
            session.setAttribute("messageNoti", responseMessage);
            

        } else if (message.equals("form3")) {

            StatusVariable.protectMode = !StatusVariable.protectMode;

            if (StatusVariable.protectMode) {
                form = "form3_on";
                String responseMessage = ESPRequestSender.sendEditProtectMode("protectMode", "true");

                Boolean statusNoti = responseMessage.startsWith("ProtectMode đã được") ? true : false;

                if(statusNoti == false){
                    StatusVariable.protectMode = !StatusVariable.protectMode;
                }
                
                session.setAttribute("methodNoti", "ProtectMode");
                session.setAttribute("titleNoti", "Kích hoạt ProtectMode");
                session.setAttribute("statusNoti", statusNoti);
                session.setAttribute("messageNoti", responseMessage);
            } else {
                form = "form3_off";
                String responseMessage = ESPRequestSender.sendEditProtectMode("protectMode", "false");

                Boolean statusNoti = responseMessage.startsWith("ProtectMode đã được") ? true : false;

                if(statusNoti == false){
                    StatusVariable.protectMode = !StatusVariable.protectMode;
                }
                
                session.setAttribute("methodNoti", "ProtectMode");
                session.setAttribute("titleNoti", "Tắt ProtectMode");
                session.setAttribute("statusNoti", statusNoti);
                session.setAttribute("messageNoti", responseMessage);
            }

        } else if (message.equals("form4")) {
            form = "form4";
            String responseMessage = ESPRequestSender.sendUnlock("Web", user.getUsername());

            Boolean statusNoti = responseMessage.startsWith("Unlock signal sent") ? true : false;

            if(statusNoti)
                responseMessage = "Cửa đang được mở trong vòng 5s";
            
            session.setAttribute("methodNoti", "Unlock");
            session.setAttribute("titleNoti", "Mở cửa");
            session.setAttribute("statusNoti", statusNoti);
            session.setAttribute("messageNoti", responseMessage);
        }

        request.setAttribute("form", form);
        request.getRequestDispatcher("Feature.jsp").forward(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}

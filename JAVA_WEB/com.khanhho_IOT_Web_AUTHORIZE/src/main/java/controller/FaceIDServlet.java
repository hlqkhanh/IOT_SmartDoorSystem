package controller;

import entity.IPAddress;
import entity.SmartDoor;
import entity.StatusVariable;
import entity.User;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import service.FaceDataService;
import service.SmartDoorService;
import utils.ESPRequestSender;
import utils.FlaskRequestSender;

@WebServlet(name = "FaceIDServlet", urlPatterns = {"/FaceID"})
public class FaceIDServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("FaceID.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        
        User user = (User)session.getAttribute("user");
        
        String formMessage = request.getParameter("formMessage");

        String form = "";

        //Bat cam khi nhan Create new FaceID
        if (formMessage != null) {
            if (formMessage.equals("form1")) {
                if (StatusVariable.cameraOn) {
                    FlaskRequestSender.sendStop_Camera();  // Tắt camera nếu đang bật
                    form = "form1_off";
                    StatusVariable.cameraOn = false;
                } else {
                    FlaskRequestSender.sendStart_Camera(); // Bật camera nếu đang tắt
                    form = "form1_on";
                    StatusVariable.cameraOn = true;
                }

            }
            
            
        }

        //Xử lí create new faceId
        String faceName = request.getParameter("faceName");
        if (faceName != null) {
            String responseMessage = FlaskRequestSender.sendRegister_Face(user.getDoors().getFirst(), faceName);
            
            Boolean statusNoti = null;
            if(responseMessage.startsWith("FaceID đã được thêm vào hệ thống với ID")){
                statusNoti = true;
            }else{
                statusNoti = false;
            }
            
            
            session.setAttribute("methodNoti", "FaceID");
            session.setAttribute("titleNoti", "Đăng kí FaceID");
            session.setAttribute("statusNoti", statusNoti);
            session.setAttribute("messageNoti", responseMessage);
            
            
            FlaskRequestSender.sendStop_Camera();
            form = "form1_off";
            StatusVariable.cameraOn = false;
        }
        
        FaceDataService faceDataService = new FaceDataService();
        
        //Xử lí delete FaceID
        String faceIDString = request.getParameter("faceID");
        if(faceIDString!=null){
            int faceID = Integer.parseInt(faceIDString);
            String responseMessage = faceDataService.deleteFaceData(faceID);
            
            Boolean statusNoti = null;
            if(responseMessage.startsWith("FaceId đã được xóa khỏi hệ thống")){
                statusNoti = true;
            }else{
                statusNoti = false;
            }
            
            session.setAttribute("methodNoti", "Delete");
            session.setAttribute("titleNoti", "Xoá FaceID");
            session.setAttribute("statusNoti", statusNoti);
            session.setAttribute("messageNoti", responseMessage);
        }
        
        //Xử lí delete ALL FaceID
        String deleteAll = request.getParameter("deleteAll");
        if(deleteAll!=null){
            String responseMessage = faceDataService.deleteAllFaceDate();
            
            Boolean statusNoti = null;
            if(responseMessage.startsWith("Toàn bộ FaceID đã xóa khỏi hệ thống")){
                statusNoti = true;
            }else{
                statusNoti = false;
            }
            
            session.setAttribute("methodNoti", "Delete");
            session.setAttribute("titleNoti", "Xoá toàn bộ FaceID");
            session.setAttribute("statusNoti", statusNoti);
            session.setAttribute("messageNoti", responseMessage);
        }
        

        request.setAttribute("form", form);
        request.getRequestDispatcher("FaceID.jsp").forward(request, response); // Trả về lại trang JSP
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}

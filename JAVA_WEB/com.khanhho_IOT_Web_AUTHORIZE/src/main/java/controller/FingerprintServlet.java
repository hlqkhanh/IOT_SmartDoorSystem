/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dao.FingerprintDataDAO;
import entity.FingerprintData;
import entity.User;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.time.LocalDateTime;
import java.util.List;
import org.json.JSONObject;
import service.FingerprintDataService;
import utils.ESPRequestSender;

/**
 *
 * @author khanhho
 */
@WebServlet(name = "FingerprintServlet", urlPatterns = {"/Fingerprint"})
public class FingerprintServlet extends HttpServlet {

    private FingerprintDataService fingerprintDataService = new FingerprintDataService();
    private FingerprintDataDAO fingerprintDataDAO = new FingerprintDataDAO();
    

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("Fingerprint.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        
        User user = (User)session.getAttribute("user");

        String delete = request.getParameter("delete");

        if (delete != null) {
            if (delete.equals("id")) {
                int fingerprintId = Integer.parseInt(request.getParameter("fingerprintId"));

                FingerprintData fingerprintData = fingerprintDataService.getFingerprintData(user.getDoors().get(0) ,fingerprintId);
                
                String responseMessage1 = fingerprintDataService.deleteFingerprint(user.getDoors().get(0), fingerprintId);
                Boolean statusNoti1 = responseMessage1.startsWith("Vân tay đã được xóa khỏi hệ thống")? true : false;
                
                
                String responseMessage2 = "";
                Boolean statusNoti2 = false;
                
                if (statusNoti1) {
                    responseMessage2 = ESPRequestSender.sendEdit("fingerprint", 2, fingerprintId);
                    if (responseMessage2.startsWith("Xóa vân tay thành công")) {
                        statusNoti2 = true;
                    } else {
                        statusNoti2 = false;
                        fingerprintDataService.add(fingerprintData);
                        
                    }
                }

                if (statusNoti1 == false) {
                    session.setAttribute("methodNoti", "Delete");
                    session.setAttribute("titleNoti", "Xoá vân tay");
                    session.setAttribute("statusNoti", statusNoti1);
                    session.setAttribute("messageNoti", responseMessage1);
                } else if (statusNoti2 == false) {
                    session.setAttribute("methodNoti", "Delete");
                    session.setAttribute("titleNoti", "Xoá vân tay");
                    session.setAttribute("statusNoti", statusNoti2);
                    session.setAttribute("messageNoti", responseMessage2);
                } else {
                    session.setAttribute("methodNoti", "Delete");
                    session.setAttribute("titleNoti", "Xoá vân tay");
                    session.setAttribute("statusNoti", statusNoti1);
                    session.setAttribute("messageNoti", responseMessage1);
                }

            } else if (delete.equals("all")) {
                List<FingerprintData> fingerprintDataList = fingerprintDataService.getFingerprintList();
                
                String responseMessage1 = fingerprintDataService.deleteAllFingerprint();
                Boolean statusNoti1 = responseMessage1.startsWith("Toàn bộ vân tay đã xóa khỏi hệ thống") ? true:false;
                
                String responseMessage2 = "";
                Boolean statusNoti2 = false;
                if (statusNoti1) {
                    responseMessage2 = ESPRequestSender.sendEdit("fingerprint", 3);
                    if (responseMessage2.startsWith("Toàn bộ vân tay đã được xóa")) {
                        statusNoti2 = true;
                    } else {
                        statusNoti2 = false;
                        fingerprintDataService.addAll(fingerprintDataList);
                    }
                }

                if (statusNoti1 == false) {
                    session.setAttribute("methodNoti", "Delete");
                    session.setAttribute("titleNoti", "Xoá toàn bộ vân tay");
                    session.setAttribute("statusNoti", statusNoti1);
                    session.setAttribute("messageNoti", responseMessage1);
                } else if (statusNoti2 == false) {
                    session.setAttribute("methodNoti", "Delete");
                    session.setAttribute("titleNoti", "Xoá toàn bộ vân tay");
                    session.setAttribute("statusNoti", statusNoti2);
                    session.setAttribute("messageNoti", responseMessage2);
                } else {
                    session.setAttribute("methodNoti", "Delete");
                    session.setAttribute("titleNoti", "Xoá toàn bộ vân tay");
                    session.setAttribute("statusNoti", statusNoti1);
                    session.setAttribute("messageNoti", responseMessage1);
                }

            }
            request.getRequestDispatcher("Fingerprint.jsp").forward(request, response);
        } else {
            BufferedReader reader = request.getReader();
            StringBuilder jsonBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonBuilder.append(line);
            }

            String json = jsonBuilder.toString();
            JSONObject obj = new JSONObject(json);
            int id = obj.getInt("id");
            String name = obj.getString("name");
            LocalDateTime registerDate = LocalDateTime.now();

            // Hibernate xử lý lưu
            FingerprintData data = new FingerprintData(id, user.getDoors().get(0) ,name, registerDate);
            FingerprintDataService fingerprintDataService = new FingerprintDataService();
            fingerprintDataService.add(data);

            response.setContentType("application/json");
            response.getWriter().write("{\"status\":\"ok\"}");

        }

    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}

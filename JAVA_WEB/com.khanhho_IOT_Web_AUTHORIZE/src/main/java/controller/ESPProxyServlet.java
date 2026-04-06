/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import entity.IPAddress;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 *
 * @author khanhho
 */
@WebServlet(name = "ESPProxyServlet", urlPatterns = { "/ESPProxy" })
public class ESPProxyServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
 
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Lấy method và value từ query params
        String method = request.getParameter("method");
        String value = request.getParameter("value");

        // Build URL đến ESP local
        String espUrl = "http://" + IPAddress.getESP_IP() + "/edit?method=" + method + "&value=" + value;
        URL url = new URL(espUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("GET");

        // THÊM HEADER BỎ QUA CẢNH BÁO NGROK
        conn.setRequestProperty("ngrok-skip-browser-warning", "true");

        // Đảm bảo truyền chuẩn SSE về client
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");

        try (InputStream is = conn.getInputStream(); OutputStream os = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
                os.flush(); // Flush ngay lập tức để giữ kết nối EventStream liên tục
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}

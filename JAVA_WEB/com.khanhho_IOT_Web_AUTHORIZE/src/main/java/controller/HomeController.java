/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dao.AccessLogDAO;
import entity.AccessLog;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import service.AccessLogService;

/**
 *
 * @author khanhho
 */
@WebServlet(name = "HomeController", urlPatterns = {"/Home"})
public class HomeController extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fromStr = request.getParameter("from");
        String toStr = request.getParameter("to");

        List<AccessLog> accessLogList = new ArrayList<>();
        AccessLogService accessLogService = new AccessLogService();

        if (fromStr != null && toStr != null && !fromStr.isEmpty() && !toStr.isEmpty()) {
            try {
                LocalDate fromDate = LocalDate.parse(fromStr);
                LocalDate toDate = LocalDate.parse(toStr);
                accessLogList = accessLogService.getByDateRange(fromDate, toDate);
            } catch (DateTimeParseException e) {
                e.printStackTrace();
                accessLogList = accessLogService.getAccessLogList(); // fallback nếu sai định dạng
            }
        } else {
            accessLogList = accessLogService.getAccessLogList(); // nếu không có filter
        }

        request.setAttribute("accessLogList", accessLogList);
        request.getRequestDispatcher("Home.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }

}

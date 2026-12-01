package com.example.score.web;

import com.example.score.model.ReportView;
import com.example.score.service.GradeService;
import com.example.score.util.WebUtil;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/teacher/reports")
public class ReportServlet extends HttpServlet {
    private final GradeService gradeService = new GradeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer classId = WebUtil.parseInteger(request.getParameter("classId"));
        ReportView report = gradeService.report(classId);
        request.setAttribute("report", report);
        request.getRequestDispatcher("/WEB-INF/views/teacher/reports.jsp").forward(request, response);
    }
}

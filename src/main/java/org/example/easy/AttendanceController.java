package org.example.easy;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

public class AttendanceController extends HttpServlet {

    private final AttendanceService service = new AttendanceService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("students", service.listStudents());
            req.getRequestDispatcher("/easy/attendance.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                service.delete(id);
            } catch (Exception ignored) {}
            resp.sendRedirect(req.getContextPath() + "/easy/attendance");
            return;
        }

        String name = req.getParameter("name");
        String groupName = req.getParameter("groupName");
        boolean attended = "on".equalsIgnoreCase(req.getParameter("isAttended"))
                || "true".equalsIgnoreCase(req.getParameter("isAttended"));

        if (name == null || name.isBlank() || groupName == null || groupName.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/easy/attendance?error=bad_input");
            return;
        }

        try {
            service.addStudent(name.trim(), groupName.trim(), attended);
            resp.sendRedirect(req.getContextPath() + "/easy/attendance");  // EASY: redirect
        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/easy/attendance?error=db");
        }
    }
}


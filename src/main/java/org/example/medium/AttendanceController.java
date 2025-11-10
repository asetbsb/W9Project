package org.example.medium;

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
            req.setAttribute("groups", service.listGroups());
            req.getRequestDispatcher("/medium/attendance.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        req.setCharacterEncoding("UTF-8");

        // simple delete support (optional)
        String action = req.getParameter("action");
        if ("delete".equals(action)) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                service.delete(id);
            } catch (Exception ignored) {}
            resp.sendRedirect(req.getContextPath() + "/medium/attendance");
            return;
        }

        String name = req.getParameter("name");
        String groupIdStr = req.getParameter("groupId");
        boolean attended = "true".equalsIgnoreCase(req.getParameter("isAttended"))
                || "on".equalsIgnoreCase(req.getParameter("isAttended"));

        if (name == null || name.isBlank() || groupIdStr == null) {
            resp.sendRedirect(req.getContextPath() + "/medium/attendance?error=bad_input");
            return;
        }

        try {
            int groupId = Integer.parseInt(groupIdStr);
            service.addStudent(name.trim(), groupId, attended);
            resp.sendRedirect(req.getContextPath() + "/medium/attendance");
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/medium/attendance?error=db");
        }
    }
}

package org.example.hard;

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

        // Optional group filter
        Integer selectedGroupId = null;
        String gid = req.getParameter("groupId");
        if (gid != null && !gid.isBlank() && !"all".equalsIgnoreCase(gid)) {
            try { selectedGroupId = Integer.parseInt(gid); } catch (NumberFormatException ignored) {}
        }

        try {
            req.setAttribute("groups", service.listGroups());
            req.setAttribute("students", service.listStudents(selectedGroupId));
            req.setAttribute("selectedGroupId", selectedGroupId);
            req.getRequestDispatcher("/hard/attendance.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        // Keep the current filter after actions
        String keepFilter = req.getParameter("keepGroupId");
        String redirect = req.getContextPath() + "/hard/attendance" +
                ((keepFilter != null && !keepFilter.isBlank()) ? ("?groupId=" + keepFilter) : "");

        if ("delete".equals(action)) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                service.delete(id);
            } catch (Exception ignored) {}
            resp.sendRedirect(redirect);
            return;
        }

        // Add
        String name = req.getParameter("name");
        String groupIdStr = req.getParameter("groupId");
        boolean attended = "true".equalsIgnoreCase(req.getParameter("isAttended"))
                || "on".equalsIgnoreCase(req.getParameter("isAttended"));

        if (name == null || name.isBlank() || groupIdStr == null || groupIdStr.isBlank()) {
            resp.sendRedirect(redirect + (redirect.contains("?") ? "&" : "?") + "error=bad_input");
            return;
        }

        try {
            int groupId = Integer.parseInt(groupIdStr);
            service.addStudent(name.trim(), groupId, attended);
            resp.sendRedirect(redirect);
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(redirect + (redirect.contains("?") ? "&" : "?") + "error=db");
        }
    }
}

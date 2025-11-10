<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="org.example.model.Student" %>
<%@ page import="org.example.model.Group" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8"/>
  <title>Посещение (Medium)</title>
  <style>
    table { border-collapse: collapse; width: 100%; }
    th, td { border: 1px solid #ccc; padding: 6px 10px; text-align: left; }
    th { background: #f5f5f5; }
    form.inline { display:inline; }
    .row { margin: 8px 0; }
  </style>
</head>
<body>

<h2>Посещение лекций (Medium)</h2>

<!-- Add form uses normalized schema: group is chosen from <select> -->
<form method="post" action="<%=request.getContextPath()%>/medium/attendance">
  <div class="row">
    ФИО: <input type="text" name="name" required/>
    Группа:
    <select name="groupId" required>
      <%
        List<Group> groups = (List<Group>) request.getAttribute("groups");
        if (groups != null) {
          for (Group g : groups) {
      %>
        <option value="<%= g.getId() %>"><%= g.getName() %></option>
      <%
          }
        }
      %>
    </select>
    Посетил:
    <select name="isAttended">
      <option value="true">Да</option>
      <option value="false">Нет</option>
    </select>
    <button type="submit">Добавить</button>
  </div>
</form>

<hr/>

<table>
  <tr><th>ФИО</th><th>Группа</th><th>Посетил</th><th></th></tr>
  <%
    List<Student> students = (List<Student>) request.getAttribute("students");
    if (students != null) {
      for (Student s : students) {
  %>
    <tr>
      <td><%= s.getName() %></td>
      <td><%= s.getGroupName() %></td>
      <td><%= s.isAttended() ? "Да" : "Нет" %></td>
      <td>
        <form method="post" action="<%=request.getContextPath()%>/medium/attendance" class="inline">
          <input type="hidden" name="action" value="delete"/>
          <input type="hidden" name="id" value="<%= s.getId() %>"/>
          <button type="submit" onclick="return confirm('Удалить?')">Удалить</button>
        </form>
      </td>
    </tr>
  <%
      }
    }
  %>
</table>

</body>
</html>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="org.example.model.Student" %>

<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8"/>
  <title>Посещение лекций</title>
  <style>
    table { border-collapse: collapse; width: 100%; }
    th, td { border: 1px solid #ccc; padding: 6px 10px; text-align: left; }
    th { background: #f5f5f5; }
    form.inline { display:inline; }
  </style>
</head>
<body>

<h2>Посещение лекций</h2>

<form method="post" action="<%=request.getContextPath()%>/easy/attendance">
  ФИО: <input type="text" name="name" required/>
  Группа: <input type="text" name="groupName" required/>
  Посетил:
  <select name="isAttended">
    <option value="true">Да</option>
    <option value="false">Нет</option>
  </select>
  <button type="submit">Добавить</button>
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
        <form method="post" action="<%=request.getContextPath()%>/easy/attendance" class="inline">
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

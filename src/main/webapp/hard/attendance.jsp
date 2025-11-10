<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="org.example.model.Group" %>
<%@ page import="org.example.model.Student" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8"/>
  <title>Посещение (Hard)</title>
  <style>
    table { border-collapse: collapse; width: 100%; }
    th, td { border: 1px solid #ccc; padding: 6px 10px; text-align: left; }
    th { background: #f5f5f5; }
    form.inline { display:inline; }
    .row { margin: 8px 0; }
  </style>
</head>
<body>

<h2>Посещение лекций (Hard)</h2>

<%
  List<Group> groups = (List<Group>) request.getAttribute("groups");
  Integer selectedGroupId = (Integer) request.getAttribute("selectedGroupId");
%>

<!-- Filter by group (GET) -->
<form method="get" action="<%=request.getContextPath()%>/hard/attendance" class="row">
  Фильтр по группе:
  <select name="groupId" onchange="this.form.submit()">
    <option value="all"<%= (selectedGroupId == null ? " selected" : "") %>>Все группы</option>
    <%
      if (groups != null) {
        for (Group g : groups) {
          boolean sel = (selectedGroupId != null && selectedGroupId == g.getId());
    %>
      <option value="<%= g.getId() %>" <%= sel ? "selected" : "" %>><%= g.getName() %></option>
    <%
        }
      }
    %>
  </select>
  <noscript><button type="submit">Показать</button></noscript>
</form>

<!-- Add student (POST) -->
<form method="post" action="<%=request.getContextPath()%>/hard/attendance" class="row">
  ФИО: <input type="text" name="name" required/>

  Группа:
  <select name="groupId" required>
    <%
      if (groups != null) {
        for (Group g : groups) {
          boolean sel = (selectedGroupId != null && selectedGroupId == g.getId());
    %>
      <option value="<%= g.getId() %>" <%= sel ? "selected" : "" %>><%= g.getName() %></option>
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

  <!-- to keep current filter after POST -->
  <input type="hidden" name="keepGroupId"
         value="<%= (selectedGroupId == null) ? "" : String.valueOf(selectedGroupId) %>"/>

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
        <form method="post" action="<%=request.getContextPath()%>/hard/attendance" class="inline">
          <input type="hidden" name="action" value="delete"/>
          <input type="hidden" name="id" value="<%= s.getId() %>"/>
          <input type="hidden" name="keepGroupId"
                 value="<%= (selectedGroupId == null) ? "" : String.valueOf(selectedGroupId) %>"/>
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

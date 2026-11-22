<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>


<c:set var="pageTitle" value="Админка — пользователи"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Административная панель</h1>

<h2>Пользователи</h2>

<table>
  <thead>
  <tr>
    <th>ID</th>
    <th>Имя</th>
    <th>Email</th>
    <th>Роль</th>
  </tr>
  </thead>

  <tbody>
  <c:forEach items="${requestScope.users}" var="user">
    <tr>
      <td><c:out value="${user.id}"/></td>
      <td><c:out value="${user.name}"/></td>
      <td><c:out value="${user.email}"/></td>
      <td><c:out value="${user.role}"/></td>
    </tr>
  </c:forEach>
  </tbody>
</table>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
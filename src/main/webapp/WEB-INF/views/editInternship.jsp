<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Редактирование стажировки — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Редактирование стажировки</h1>

<p>
    <c:out value="${requestScope.errorMessage}"/>
</p>

<form action="${pageContext.request.contextPath}/employer/internship/edit"
      method="post">

    <input type="hidden"
           name="id"
           value="${requestScope.internshipId}">

    <p>
        <label for="company">Компания</label>
        <select id="company" name="companyId" required>
            <option value="">Выберите компанию</option>

            <c:forEach items="${requestScope.companies}" var="company">
                <c:set var="companyIdText">${company.id}</c:set>

                <option value="${company.id}"
                    ${companyIdText eq requestScope.form.companyId
                            ? 'selected' : ''}>
                    <c:out value="${company.name}"/>
                </option>
            </c:forEach>
        </select>
    </p>

    <p>
        <label for="category">Категория</label>
        <select id="category" name="categoryId" required>
            <option value="">Выберите категорию</option>

            <c:forEach items="${requestScope.categories}" var="category">
                <c:set var="categoryIdText">${category.id}</c:set>

                <option value="${category.id}"
                    ${categoryIdText eq requestScope.form.categoryId
                            ? 'selected' : ''}>
                    <c:out value="${category.name}"/>
                </option>
            </c:forEach>
        </select>
    </p>

    <p>
        <label for="title">Название стажировки</label>
        <input id="title"
               name="title"
               type="text"
               maxlength="200"
               value="<c:out value='${requestScope.form.title}'/>"
               required>
    </p>

    <p>
        <label for="description">Описание</label>
        <textarea id="description"
                  name="description"
                  rows="8"
                  cols="50"
                  required><c:out value="${requestScope.form.description}"/></textarea>
    </p>

    <p>
        <label for="deadline">Последняя дата подачи отклика</label>
        <input id="deadline"
               name="deadline"
               type="date"
               value="<c:out value='${requestScope.form.deadline}'/>">
    </p>

    <button type="submit">Сохранить изменения</button>

</form>

<p>
    <a href="${pageContext.request.contextPath}/employer/internships">
        К моим стажировкам
    </a>
</p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>

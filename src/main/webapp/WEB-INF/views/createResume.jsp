<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Создание резюме — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Создание резюме</h1>

<p>
    <c:out value="${requestScope.errorMessage}"/>
</p>

<form action="${pageContext.request.contextPath}/student/resume/create"
      method="post"
      enctype="multipart/form-data">

    <p>
        <label for="title">Название резюме</label>
        <input id="title"
               name="title"
               type="text"
               maxlength="150"
               value="<c:out value='${requestScope.form.title}'/>"
               required>
    </p>

    <p>
        <label for="category">Категория</label>
        <select id="category" name="categoryId" required>
            <option value="">Выберите категорию</option>

            <c:forEach items="${requestScope.categories}"
                       var="category">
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
        <label for="file">Резюме в формате PDF</label>
        <input id="file"
               name="file"
               type="file"
               accept=".pdf,application/pdf"
               required>
    </p>

    <p>Максимальный размер файла — 5 МиБ.</p>

    <button type="submit">Сохранить резюме</button>

</form>

<p>
    <a href="${pageContext.request.contextPath}/home">
        На главную
    </a>
</p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>

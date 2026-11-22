<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="value"
              required="true"
              type="java.lang.String"
              rtexprvalue="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:choose>
    <c:when test="${value eq 'OPEN'}">
        Приём откликов открыт
    </c:when>

    <c:when test="${value eq 'CLOSED'}">
        Приём откликов закрыт
    </c:when>

    <c:when test="${value eq 'NEW'}">
        На рассмотрении
    </c:when>

    <c:when test="${value eq 'ACCEPTED'}">
        Принят
    </c:when>

    <c:when test="${value eq 'REJECTED'}">
        Отклонён
    </c:when>

    <c:otherwise>
        Неизвестный статус
    </c:otherwise>
</c:choose>
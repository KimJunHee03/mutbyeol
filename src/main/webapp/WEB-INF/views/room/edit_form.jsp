<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>뭇별 Room Update</title>
	<link rel="icon" type="image/svg+xml" href="<c:url value='/resources/images/favicon.svg' />">
	<link rel="stylesheet" href="<c:url value='/resources/css/main.css' />">
	<script defer src="<c:url value='/resources/js/room-calendar.js' />"></script>
</head>
<body>
	<div class="app-shell record-shell">
		<div class="space-layer" aria-hidden="true">
			<div class="space-dust"></div>
			<div class="main-orbit orbit-one"></div>
			<div class="main-planet"></div>
		</div>

		<header class="main-header">
			<div>
				<p class="eyebrow">ROOM SETTINGS</p>
				<h1>방 내용 수정</h1>
			</div>
			<nav class="utility-nav" aria-label="상단 메뉴">
				<a class="utility-link" href="<c:url value='/rooms/edit' />">목록</a>
				<a class="utility-link" href="<c:url value='/main' />">홈</a>
				<a class="utility-link" href="<c:url value='/member/my' />">마이</a>
				<form class="utility-form" action="<c:url value='/member/logout' />" method="post">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<button class="utility-link" type="submit">로그아웃</button>
				</form>
			</nav>
		</header>

		<main class="record-layout single-form-layout">
			<section class="record-panel room-form-panel">
				<form action="<c:url value='/rooms/update' />" method="post" class="record-form">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<input type="hidden" name="roomId" value="${roomStar.roomId}">

					<label for="title">약속 이름</label>
					<input id="title" type="text" name="title" maxlength="100" required value="${fn:escapeXml(roomStar.title)}">

					<label for="placeName">장소</label>
					<input id="placeName" type="text" name="placeName" maxlength="120" value="${fn:escapeXml(roomStar.placeName)}">

					<label>실제로 모이는 날</label>
					<input id="meetingAt" type="hidden" name="meetingAt" value="${fn:escapeXml(roomStar.displayAtInputText)}">
					<div class="calendar-collapsible">
						<button class="calendar-toggle" type="button" data-calendar-toggle data-empty-text="날짜 선택" aria-expanded="false">
							<span>날짜 선택</span>
							<i></i>
						</button>
						<div class="calendar-panel" data-calendar-panel>
							<div class="mutbyeol-calendar" data-calendar data-mode="single" data-target="#meetingAt">
								<div class="calendar-top">
									<button type="button" data-calendar-prev aria-label="이전 달">‹</button>
									<strong data-calendar-title></strong>
									<button type="button" data-calendar-next aria-label="다음 달">›</button>
								</div>
								<div class="calendar-weekdays" data-calendar-weekdays></div>
								<div class="calendar-days" data-calendar-days></div>
								<p class="calendar-selected" data-calendar-selected></p>
							</div>
						</div>
					</div>

					<label for="status">상태</label>
					<div class="status-edit-row">
						<select id="status" name="status">
							<c:choose>
								<c:when test="${roomStar.effectiveStatus eq 'COORDINATING'}">
									<option value="COORDINATING" selected>성운기</option>
								</c:when>
								<c:otherwise>
									<option value="COORDINATING">성운기</option>
								</c:otherwise>
							</c:choose>
							<c:choose>
								<c:when test="${roomStar.effectiveStatus eq 'CONFIRMED'}">
									<option value="CONFIRMED" selected>점화된 별</option>
								</c:when>
								<c:otherwise>
									<option value="CONFIRMED">점화된 별</option>
								</c:otherwise>
							</c:choose>
							<c:choose>
								<c:when test="${roomStar.effectiveStatus eq 'COMPLETED'}">
									<option value="COMPLETED" selected>잔광 기록</option>
								</c:when>
								<c:otherwise>
									<option value="COMPLETED">잔광 기록</option>
								</c:otherwise>
							</c:choose>
							<c:choose>
								<c:when test="${roomStar.status eq 'CANCELLED'}">
									<option value="CANCELLED" selected>취소</option>
								</c:when>
								<c:otherwise>
									<option value="CANCELLED">취소</option>
								</c:otherwise>
							</c:choose>
						</select>
						<p class="status-description" data-status-description></p>
					</div>

					<label for="description">메모</label>
					<textarea id="description" name="description" rows="6" maxlength="2000"
						placeholder="방 내용을 수정해 주세요."><c:out value="${roomStar.description}" /></textarea>

					<div class="record-actions">
						<a href="<c:url value='/rooms/edit' />">취소</a>
						<button type="submit">수정 저장</button>
					</div>
				</form>
			</section>
		</main>
	</div>
	<script>
		document.addEventListener("DOMContentLoaded", function () {
			var statusSelect = document.getElementById("status");
			var statusDescription = document.querySelector("[data-status-description]");
			if (!statusSelect || !statusDescription) {
				return;
			}
			var descriptions = {
				COORDINATING: "아직 모이는 날을 함께 맞추는 중인 별입니다.",
				CONFIRMED: "실제로 모이는 날이 정해진 별입니다.",
				COMPLETED: "모이는 날이 지나 기록을 남기는 단계입니다.",
				CANCELLED: "더 이상 진행하지 않는 별입니다."
			};
			function syncStatusDescription() {
				statusDescription.textContent = descriptions[statusSelect.value] || "";
			}
			statusSelect.addEventListener("change", syncStatusDescription);
			syncStatusDescription();
		});
	</script>
</body>
</html>

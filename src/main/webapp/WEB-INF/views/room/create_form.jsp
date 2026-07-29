<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>뭇별 Room Create</title>
	<link rel="icon" type="image/svg+xml" href="<c:url value='/resources/images/favicon.svg' />">
	<link rel="stylesheet" href="<c:url value='/resources/css/main.css' />">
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
				<p class="eyebrow">CREATE STAR</p>
				<h1>별 만들기</h1>
			</div>
			<nav class="utility-nav" aria-label="상단 메뉴">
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
				<c:if test="${roomError}">
					<div class="form-alert">별을 만들 수 없습니다. 약속 이름을 확인해 주세요.</div>
				</c:if>

				<form action="<c:url value='/rooms/create' />" method="post" class="record-form guarded-submit-form">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<label for="title">약속 이름</label>
					<input id="title" type="text" name="title" maxlength="100" required
						placeholder="예: 금요일 저녁 약속" value="${fn:escapeXml(title)}">

					<label for="placeName">장소</label>
					<input id="placeName" type="text" name="placeName" maxlength="120"
						placeholder="예: 성수 카페" value="${fn:escapeXml(placeName)}">
					<p class="field-help">날짜는 방을 만든 뒤, 참여자들이 각자 가능한 날을 투표해서 정합니다.</p>

					<div class="record-actions">
						<a href="<c:url value='/main' />">취소</a>
						<button type="submit">별 만들기</button>
					</div>
				</form>
			</section>
		</main>
	</div>
	<script>
		document.addEventListener("DOMContentLoaded", function () {
			document.querySelectorAll(".guarded-submit-form").forEach(function (form) {
				form.addEventListener("submit", function () {
					var button = form.querySelector("button[type='submit']");
					if (button) {
						button.disabled = true;
						button.textContent = "처리 중";
					}
				});
			});
		});
	</script>
</body>
</html>

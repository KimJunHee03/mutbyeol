<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>뭇별 Invite</title>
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
				<p class="eyebrow">INVITE</p>
				<h1>별 합류 확인</h1>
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
				<div class="room-select-head">
					<p class="eyebrow">ROOM CODE</p>
					<h2>초대받은 별에 합류할까요?</h2>
				</div>
				<p class="field-help">아래 버튼을 누르면 초대 코드로 별에 합류합니다.</p>
				<div class="invite-code"><c:out value="${roomCode}" /></div>

				<form class="record-form" action="<c:url value='/rooms/join' />" method="post">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<input type="hidden" name="roomCode" value="${fn:escapeXml(roomCode)}">
					<div class="record-actions">
						<a href="<c:url value='/main' />">취소</a>
						<button type="submit">합류하기</button>
					</div>
				</form>
			</section>
		</main>
	</div>
</body>
</html>

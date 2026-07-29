<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>뭇별 Account</title>
	<link rel="icon" type="image/svg+xml" href="<c:url value='/resources/images/favicon.svg' />">
	<link rel="stylesheet" href="<c:url value='/resources/css/main.css' />">
</head>
<body>
	<div class="app-shell my-shell">
		<div class="space-layer" aria-hidden="true">
			<div class="space-dust"></div>
			<div class="main-orbit orbit-one"></div>
			<div class="main-orbit orbit-two"></div>
			<div class="main-planet"></div>
		</div>

		<header class="main-header">
			<div>
				<p class="eyebrow">ACCOUNT SETTING</p>
				<h1>ID/PW 변경</h1>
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

		<c:if test="${param.accountFail eq 'true'}">
			<div class="page-alert">ID 또는 비밀번호 입력값을 다시 확인해 주세요.</div>
		</c:if>

		<main class="record-layout single-form-layout">
			<section class="record-panel room-form-panel account-form-panel">
				<div class="section-heading">
					<div>
						<p class="eyebrow">LOGIN INFO</p>
						<h2>로그인 정보 수정</h2>
					</div>
				</div>

				<form class="my-form" action="<c:url value='/member/my/account' />" method="post">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<label for="currentPassword">현재 비밀번호</label>
					<input id="currentPassword" type="password" name="currentPassword" maxlength="72" autocomplete="current-password" required>

					<label for="loginId">로그인 ID</label>
					<input id="loginId" type="text" name="loginId" maxlength="255" value="${fn:escapeXml(myMember.email)}" autocomplete="username" required>

					<label for="newPassword">새 비밀번호</label>
					<input id="newPassword" type="password" name="newPassword" maxlength="72" autocomplete="new-password" placeholder="변경하지 않으려면 비워두세요">

					<label for="newPasswordConfirm">새 비밀번호 확인</label>
					<input id="newPasswordConfirm" type="password" name="newPasswordConfirm" maxlength="72" autocomplete="new-password" placeholder="새 비밀번호를 한 번 더 입력">

					<p class="field-help">로그인 ID/PW 변경 전 현재 비밀번호를 확인합니다. 새 비밀번호는 4자 이상이며, 유지하려면 새 비밀번호 두 칸은 비워두세요.</p>

					<div class="record-actions">
						<a href="<c:url value='/member/my' />">취소</a>
						<button type="submit">저장하기</button>
					</div>
				</form>
			</section>
		</main>

		<nav class="bottom-nav" aria-label="하단 내비게이션">
			<a class="nav-item" href="<c:url value='/main' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-home.svg' />" alt="">
				<em>홈</em>
			</a>
			<a class="nav-item" href="<c:url value='/stars' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-stars.svg' />" alt="">
				<em>별들</em>
			</a>
			<a class="nav-item" href="<c:url value='/rooms/edit' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-edit.svg' />" alt="">
				<em>수정</em>
			</a>
			<a class="nav-item active" href="<c:url value='/member/my' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-my.svg' />" alt="">
				<em>마이</em>
			</a>
		</nav>
	</div>
</body>
</html>

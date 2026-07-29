<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>뭇별</title>
	<link rel="icon" type="image/svg+xml" href="<c:url value='/resources/images/favicon.svg' />">
	<link rel="stylesheet" href="<c:url value='/resources/css/home.css' />">
</head>
<body>
	<div class="page-shell">
		<div class="space-glow glow-top"></div>
		<div class="space-glow glow-bottom"></div>
		<div class="orbit orbit-large"></div>
		<div class="orbit orbit-small"></div>
		<div class="planet-horizon"></div>
		<div class="star star-primary"></div>
		<div class="star star-secondary"></div>

		<header class="top-bar">
			<nav class="auth-nav" aria-label="auth navigation">
				<a class="join-link" href="<c:url value='/member/create' />">회원가입</a>
			</nav>
		</header>

		<main class="hero">
			<section class="hero-copy">
				<div class="brand-mark">
					<img class="brand-logo" src="<c:url value='/resources/images/logo-mutbyeol.svg' />" alt="뭇별 MUTBYEOL">
				</div>

				<h1>사람과 시간 사이,<br>흩어진 별을 연결합니다</h1>
				<p>
					친구들과의 일정 조율을 더 자연스럽게,<br>
					함께한 시간은 별이 되어 기록됩니다.
				</p>
			</section>

			<section class="login-panel">
				<c:if test="${param.loginFail eq 'true'}">
					<p class="form-alert" role="alert">로그인 정보가 올바르지 않습니다.</p>
				</c:if>
				<c:if test="${param.loginRequired eq 'true'}">
					<p class="form-alert" role="alert">로그인 후 이용할 수 있습니다.</p>
				</c:if>
				<c:if test="${param.join eq 'success'}">
					<p class="form-alert success-alert" role="status">뭇별에 오신 것을 환영합니다.</p>
				</c:if>
				<c:if test="${param.passwordHelp eq 'true'}">
					<p class="form-alert" role="alert">비밀번호를 잊으셨다면 관리자에게 문의해 주세요.</p>
				</c:if>

				<form class="login-form" action="<c:url value='/member/login' />" method="post">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<label class="field" for="loginId">
						<span class="field-icon field-icon-image user-icon">
							<img src="<c:url value='/resources/images/icons/auth-user.svg' />" alt="">
						</span>
						<input id="loginId" type="text" name="memberId" placeholder="아이디 또는 사용자명" autocomplete="username" required>
					</label>

					<label class="field" for="loginPassword">
						<span class="field-icon field-icon-image lock-icon">
							<img src="<c:url value='/resources/images/icons/auth-lock.svg' />" alt="">
						</span>
						<input id="loginPassword" type="password" name="memberPassword" placeholder="비밀번호" autocomplete="current-password" required>
						<button class="field-action eye-icon password-toggle" type="button" aria-label="비밀번호 보기" aria-pressed="false" data-target="loginPassword">
							<span class="password-toggle-track" aria-hidden="true">
								<span class="password-toggle-eye"></span>
								<span class="password-toggle-dot"></span>
							</span>
						</button>
					</label>

					<div class="login-meta">
						<c:url var="passwordHelpUrl" value="/home">
							<c:param name="passwordHelp" value="true" />
						</c:url>
						<a href="${passwordHelpUrl}">비밀번호 찾기</a>
					</div>

					<button class="login-button" type="submit">
						<span>로그인</span>
						<span class="arrow-icon"></span>
					</button>
				</form>
			</section>
		</main>
	</div>
	<script>
		document.querySelectorAll('.password-toggle').forEach(function(toggle) {
			toggle.addEventListener('click', function(event) {
				event.preventDefault();
				var input = document.getElementById(toggle.dataset.target);
				if (!input) return;

				var isHidden = input.type === 'password';
				input.type = isHidden ? 'text' : 'password';
				toggle.setAttribute('aria-pressed', String(isHidden));
				toggle.setAttribute('aria-label', isHidden ? '비밀번호 숨기기' : '비밀번호 보기');
			});
		});
	</script>
</body>
</html>

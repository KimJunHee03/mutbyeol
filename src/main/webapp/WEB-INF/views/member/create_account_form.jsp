<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>뭇별 회원가입</title>
	<link rel="icon" type="image/svg+xml" href="<c:url value='/resources/images/favicon.svg' />">
	<link rel="stylesheet" href="<c:url value='/resources/css/home.css' />">
</head>
<body>
	<div class="page-shell register-page">
		<div class="space-glow glow-top"></div>
		<div class="orbit orbit-large"></div>
		<div class="planet-horizon"></div>

		<header class="top-bar">
			<nav class="auth-nav" aria-label="auth navigation">
				<a class="join-link" href="<c:url value='/home' />">&#47196;&#44536;&#51064;</a>
			</nav>
		</header>

		<main class="hero register-hero">
			<section class="hero-copy">
				<div class="brand-mark compact-brand">
					<img class="brand-logo" src="<c:url value='/resources/images/logo-mutbyeol.svg' />" alt="뭇별 MUTBYEOL">
				</div>

				<h1>&#45208;&#51032;&#32;&#52395;&#32;&#48324;&#51012;<br>&#47564;&#46308;&#50612;&#48372;&#49464;&#50836;</h1>
			</section>

			<section class="login-panel register-panel">
				<c:if test="${joinError}">
					<p class="form-alert" role="alert">
						<c:choose>
							<c:when test="${joinErrorCode eq 'INVALID_EMAIL'}">&#50500;&#51060;&#46356;&#45716;&#32;&#50;&#53;&#53;&#51088;&#32;&#51060;&#54616;&#47196;&#32;&#51077;&#47141;&#54644;&#32;&#51452;&#49464;&#50836;&#46;</c:when>
							<c:when test="${joinErrorCode eq 'INVALID_USERNAME'}">&#49324;&#50857;&#51088;&#47749;&#51008;&#32;&#53;&#48;&#51088;&#32;&#51060;&#54616;&#47196;&#32;&#51077;&#47141;&#54644;&#32;&#51452;&#49464;&#50836;&#46;</c:when>
							<c:when test="${joinErrorCode eq 'INVALID_PASSWORD'}">&#48708;&#48128;&#48264;&#54840;&#45716;&#32;&#52;&#51088;&#32;&#51060;&#49345;&#51004;&#47196;&#32;&#51077;&#47141;&#54644;&#32;&#51452;&#49464;&#50836;&#46;</c:when>
							<c:when test="${joinErrorCode eq 'INVALID_DISPLAY_NAME'}">&#54364;&#49884;&#32;&#51060;&#47492;&#51008;&#32;&#53;&#48;&#51088;&#32;&#51060;&#54616;&#47196;&#32;&#51077;&#47141;&#54644;&#32;&#51452;&#49464;&#50836;&#46;</c:when>
							<c:when test="${joinErrorCode eq 'DUPLICATED'}">&#51060;&#48120;&#32;&#49324;&#50857;&#32;&#51473;&#51064;&#32;&#50500;&#51060;&#46356;&#32;&#46608;&#45716;&#32;&#49324;&#50857;&#51088;&#47749;&#51077;&#45768;&#45796;&#46;</c:when>
							<c:otherwise>&#51077;&#47141;&#44050;&#51012;&#32;&#54869;&#51064;&#54644;&#32;&#51452;&#49464;&#50836;&#46;</c:otherwise>
						</c:choose>
					</p>
				</c:if>

				<form class="login-form" action="<c:url value='/member/create' />" method="post">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<label class="field" for="email">
						<span class="field-icon field-icon-image user-icon">
							<img src="<c:url value='/resources/images/icons/auth-user.svg' />" alt="">
						</span>
						<input id="email" type="text" name="email" value="${fn:escapeXml(email)}" placeholder="&#50500;&#51060;&#46356;" autocomplete="username" required>
					</label>

					<label class="field" for="username">
						<span class="field-icon field-icon-image user-icon">
							<img src="<c:url value='/resources/images/icons/auth-user.svg' />" alt="">
						</span>
						<input id="username" type="text" name="username" value="${fn:escapeXml(username)}" placeholder="&#49324;&#50857;&#51088;&#47749;" autocomplete="username" required>
					</label>

					<label class="field" for="displayName">
						<span class="field-icon field-icon-image user-icon">
							<img src="<c:url value='/resources/images/icons/auth-user.svg' />" alt="">
						</span>
						<input id="displayName" type="text" name="displayName" value="${fn:escapeXml(displayName)}" placeholder="닉네임" required>
					</label>

					<label class="field" for="password">
						<span class="field-icon field-icon-image lock-icon">
							<img src="<c:url value='/resources/images/icons/auth-lock.svg' />" alt="">
						</span>
						<input id="password" type="password" name="password" placeholder="&#48708;&#48128;&#48264;&#54840;" autocomplete="new-password" required>
					</label>

					<button class="login-button" type="submit">
						<span>&#54924;&#50896;&#44032;&#51077;</span>
						<span class="arrow-icon"></span>
					</button>
				</form>
			</section>
		</main>
	</div>
</body>
</html>

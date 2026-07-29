<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>접근 제한 - 뭇별</title>
	<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/resources/images/favicon.svg">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/main.css">
</head>
<body>
	<main class="app-shell error-shell">
		<section class="error-panel">
			<p class="eyebrow">FORBIDDEN</p>
			<h1>403 ERROR</h1>
			<p>접근할 수 없는 페이지입니다. 로그인 상태와 권한을 확인해 주세요.</p>
			<a class="soft-action" href="${pageContext.request.contextPath}/home">로그인으로</a>
		</section>
	</main>
</body>
</html>

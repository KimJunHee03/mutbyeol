<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>요청 확인 - 뭇별</title>
	<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/resources/images/favicon.svg">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/main.css">
</head>
<body>
	<main class="app-shell error-shell">
		<section class="error-panel">
			<p class="eyebrow">BAD REQUEST</p>
			<h1>400 ERROR</h1>
			<p>요청 형식이 올바르지 않습니다. 입력 내용을 다시 확인해 주세요.</p>
			<a class="soft-action" href="${pageContext.request.contextPath}/main">메인으로</a>
		</section>
	</main>
</body>
</html>

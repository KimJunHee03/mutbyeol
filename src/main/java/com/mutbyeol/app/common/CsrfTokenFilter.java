package com.mutbyeol.app.common;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class CsrfTokenFilter implements Filter {

	public static final String PARAMETER_NAME = "_csrf";
	private static final String HEADER_NAME = "X-CSRF-TOKEN";
	private static final String SESSION_ATTRIBUTE = "MUTBYEOL_CSRF_TOKEN";
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;

		if (isStaticRequest(httpRequest)) {
			chain.doFilter(request, response);
			return;
		}

		if (isSafeMethod(httpRequest.getMethod())) {
			exposeToken(httpRequest);
			chain.doFilter(request, response);
			return;
		}

		if (!isValidToken(httpRequest)) {
			httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
			return;
		}

		exposeToken(httpRequest);
		chain.doFilter(request, response);
	}

	@Override
	public void destroy() {
	}

	private boolean isSafeMethod(String method) {
		return "GET".equalsIgnoreCase(method)
				|| "HEAD".equalsIgnoreCase(method)
				|| "OPTIONS".equalsIgnoreCase(method)
				|| "TRACE".equalsIgnoreCase(method);
	}

	private boolean isStaticRequest(HttpServletRequest request) {
		String uri = request.getRequestURI();
		String contextPath = request.getContextPath();
		String path = contextPath == null || contextPath.isEmpty() ? uri : uri.substring(contextPath.length());
		return path.startsWith("/resources/") || path.startsWith("/uploads/");
	}

	private void exposeToken(HttpServletRequest request) {
		HttpSession session = request.getSession(true);
		String token = (String) session.getAttribute(SESSION_ATTRIBUTE);
		if (token == null) {
			token = createToken();
			session.setAttribute(SESSION_ATTRIBUTE, token);
		}
		request.setAttribute("csrfToken", token);
		request.setAttribute("csrfParameterName", PARAMETER_NAME);
	}

	private boolean isValidToken(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null) {
			return false;
		}

		String expected = (String) session.getAttribute(SESSION_ATTRIBUTE);
		if (expected == null || expected.isEmpty()) {
			return false;
		}

		String actual = request.getHeader(HEADER_NAME);
		if (actual == null || actual.isEmpty()) {
			actual = request.getParameter(PARAMETER_NAME);
		}
		if (actual == null || actual.isEmpty()) {
			actual = getQueryToken(request.getQueryString());
		}

		return expected.equals(actual);
	}

	private String getQueryToken(String queryString) {
		if (queryString == null || queryString.isEmpty()) {
			return null;
		}
		String prefix = PARAMETER_NAME + "=";
		String[] pairs = queryString.split("&");
		for (String pair : pairs) {
			if (pair.startsWith(prefix)) {
				return pair.substring(prefix.length());
			}
		}
		return null;
	}

	private String createToken() {
		byte[] bytes = new byte[32];
		SECURE_RANDOM.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

}

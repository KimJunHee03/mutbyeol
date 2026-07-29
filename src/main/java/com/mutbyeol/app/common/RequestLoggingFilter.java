package com.mutbyeol.app.common;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mutbyeol.app.member.MemberVo;

public class RequestLoggingFilter implements Filter {

	private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest httpRequest = (HttpServletRequest) request;
		StatusCaptureResponse httpResponse = new StatusCaptureResponse((HttpServletResponse) response);
		long startedAt = System.currentTimeMillis();
		Throwable failure = null;

		try {
			chain.doFilter(request, httpResponse);
		} catch (IOException | ServletException | RuntimeException e) {
			failure = e;
			throw e;
		} finally {
			logRequest(httpRequest, httpResponse, startedAt, failure);
		}
	}

	@Override
	public void destroy() {
	}

	private void logRequest(HttpServletRequest request, StatusCaptureResponse response, long startedAt, Throwable failure) {
		if (isStaticRequest(request)) {
			return;
		}
		long elapsed = System.currentTimeMillis() - startedAt;
		MemberVo member = request.getSession(false) == null ? null
				: (MemberVo) request.getSession(false).getAttribute("loginMember");
		String memberId = member == null ? "-" : String.valueOf(member.getMemberId());
		String query = request.getQueryString() == null ? "" : "?...";
		int status = response.getCapturedStatus();
		String message = "request method=" + request.getMethod()
				+ " path=" + getPath(request) + query
				+ " status=" + status
				+ " elapsedMs=" + elapsed
				+ " memberId=" + memberId
				+ " ip=" + getClientIp(request);
		if (failure == null && status < 500) {
			logger.info(message);
		} else if (failure == null) {
			logger.warn(message + " failure=-");
		} else {
			logger.warn(message + " failure=" + failure.getClass().getSimpleName(), failure);
		}
	}

	private boolean isStaticRequest(HttpServletRequest request) {
		String path = getPath(request);
		return path.startsWith("/resources/") || path.startsWith("/uploads/");
	}

	private String getPath(HttpServletRequest request) {
		String uri = request.getRequestURI();
		String contextPath = request.getContextPath();
		if (contextPath != null && !contextPath.isEmpty() && uri != null && uri.startsWith(contextPath)) {
			return uri.substring(contextPath.length());
		}
		return uri == null ? "" : uri;
	}

	private String getClientIp(HttpServletRequest request) {
		String forwardedFor = request.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.trim().isEmpty()) {
			return forwardedFor.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

	private static class StatusCaptureResponse extends HttpServletResponseWrapper {

		private int status = HttpServletResponse.SC_OK;

		StatusCaptureResponse(HttpServletResponse response) {
			super(response);
		}

		@Override
		public void setStatus(int sc) {
			status = sc;
			super.setStatus(sc);
		}

		@Override
		public void setStatus(int sc, String sm) {
			status = sc;
			super.setStatus(sc, sm);
		}

		@Override
		public void sendError(int sc) throws IOException {
			status = sc;
			super.sendError(sc);
		}

		@Override
		public void sendError(int sc, String msg) throws IOException {
			status = sc;
			super.sendError(sc, msg);
		}

		@Override
		public void sendRedirect(String location) throws IOException {
			status = HttpServletResponse.SC_FOUND;
			super.sendRedirect(location);
		}

		@Override
		public void reset() {
			status = HttpServletResponse.SC_OK;
			super.reset();
		}

		int getCapturedStatus() {
			return status;
		}
	}

}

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

public class SecurityHeaderFilter implements Filter {

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		if (response instanceof HttpServletResponse) {
			HttpServletRequest httpRequest = (HttpServletRequest) request;
			HttpServletResponse httpResponse = (HttpServletResponse) response;
			httpResponse.setHeader("X-Content-Type-Options", "nosniff");
			httpResponse.setHeader("X-Frame-Options", "DENY");
			httpResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
			httpResponse.setHeader("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
			if (isStaticRequest(httpRequest)) {
				httpResponse.setHeader("Cache-Control", "public, max-age=604800");
			} else {
				httpResponse.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
				httpResponse.setHeader("Pragma", "no-cache");
			}
		}

		chain.doFilter(request, response);
	}

	@Override
	public void destroy() {
	}

	private boolean isStaticRequest(HttpServletRequest request) {
		String uri = request.getRequestURI();
		String contextPath = request.getContextPath();
		String path = contextPath == null || contextPath.isEmpty() ? uri : uri.substring(contextPath.length());
		return path.startsWith("/resources/") || path.startsWith("/uploads/");
	}

}

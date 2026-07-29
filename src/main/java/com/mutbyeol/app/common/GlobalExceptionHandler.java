package com.mutbyeol.app.common;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler({ MissingServletRequestParameterException.class, TypeMismatchException.class })
	public String handleBadRequest(HttpServletRequest request) {
		String path = getPath(request);
		if (path.startsWith("/records")) {
			return "redirect:/rooms/edit?badRequest=true";
		}
		if (path.startsWith("/rooms")) {
			return "redirect:/main?badRequest=true";
		}
		if (path.startsWith("/member/my")) {
			return "redirect:/member/my?badRequest=true";
		}
		if (path.startsWith("/member")) {
			return "redirect:/home?badRequest=true";
		}
		return "redirect:/main?badRequest=true";
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public String handleUploadTooLarge(HttpServletRequest request) {
		String path = getPath(request);
		if (path.startsWith("/records")) {
			return "redirect:/rooms/edit?fileTooLarge=true";
		}
		if (path.startsWith("/member")) {
			return "redirect:/member/my?profileImageTooLarge=true";
		}
		return "redirect:/main?fileTooLarge=true";
	}

	@ExceptionHandler(DataAccessException.class)
	public String handleDataAccess(HttpServletRequest request) {
		String path = getPath(request);
		if (path.startsWith("/member/login") || path.startsWith("/member/create")) {
			return "redirect:/home?serverError=true";
		}
		if (path.startsWith("/member/my")) {
			return "redirect:/member/my?serverError=true";
		}
		return "redirect:/main?serverError=true";
	}

	private String getPath(HttpServletRequest request) {
		String uri = request.getRequestURI();
		String contextPath = request.getContextPath();
		if (contextPath != null && !contextPath.isEmpty() && uri != null && uri.startsWith(contextPath)) {
			return uri.substring(contextPath.length());
		}
		return uri == null ? "" : uri;
	}

}

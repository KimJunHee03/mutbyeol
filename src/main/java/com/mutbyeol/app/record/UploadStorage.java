package com.mutbyeol.app.record;

import java.io.File;

import javax.servlet.http.HttpSession;

final class UploadStorage {

	static final String EXTERNAL_RECORD_URL_PREFIX = "/uploads/records/";
	static final String WEBAPP_RECORD_URL_PREFIX = "/resources/uploads/records/";

	private UploadStorage() {
	}

	static File getRecordDirectory(HttpSession session, String imageUrl) {
		if (imageUrl != null && imageUrl.startsWith(EXTERNAL_RECORD_URL_PREFIX)) {
			File externalRoot = getExternalUploadRoot();
			return externalRoot == null ? null : new File(externalRoot, "records");
		}
		if (imageUrl != null && imageUrl.startsWith(WEBAPP_RECORD_URL_PREFIX)) {
			return getWebappRecordDirectory(session);
		}
		File externalRoot = getExternalUploadRoot();
		if (externalRoot != null) {
			return new File(externalRoot, "records");
		}
		return getWebappRecordDirectory(session);
	}

	static File getExternalRecordDirectory() {
		File externalRoot = getExternalUploadRoot();
		return externalRoot == null ? null : new File(externalRoot, "records");
	}

	static String buildPublicRecordUrl(String fileName) {
		return getExternalUploadRoot() == null
				? WEBAPP_RECORD_URL_PREFIX + fileName
				: EXTERNAL_RECORD_URL_PREFIX + fileName;
	}

	static String getRecordFileName(String imageUrl) {
		if (imageUrl == null) {
			return null;
		}
		String fileName = null;
		if (imageUrl.startsWith(EXTERNAL_RECORD_URL_PREFIX)) {
			fileName = imageUrl.substring(EXTERNAL_RECORD_URL_PREFIX.length());
		} else if (imageUrl.startsWith(WEBAPP_RECORD_URL_PREFIX)) {
			fileName = imageUrl.substring(WEBAPP_RECORD_URL_PREFIX.length());
		}
		if (fileName == null || fileName.contains("/") || fileName.contains("\\") || fileName.contains("..")) {
			return null;
		}
		return fileName;
	}

	static boolean isSafeFileName(String fileName) {
		return fileName != null
				&& !fileName.trim().isEmpty()
				&& !fileName.contains("/")
				&& !fileName.contains("\\")
				&& !fileName.contains("..");
	}

	private static File getWebappRecordDirectory(HttpSession session) {
		if (session == null || session.getServletContext() == null) {
			return null;
		}
		String uploadRoot = session.getServletContext().getRealPath(WEBAPP_RECORD_URL_PREFIX);
		return uploadRoot == null ? null : new File(uploadRoot);
	}

	private static File getExternalUploadRoot() {
		String uploadRoot = System.getProperty("mutbyeol.upload.root");
		if (uploadRoot == null || uploadRoot.trim().isEmpty()) {
			uploadRoot = System.getenv("MUTBYEOL_UPLOAD_ROOT");
		}
		if (uploadRoot == null || uploadRoot.trim().isEmpty()) {
			return null;
		}
		return new File(uploadRoot.trim());
	}
}

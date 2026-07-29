package com.mutbyeol.app.member;

import java.io.File;

import javax.servlet.http.HttpSession;

import com.mutbyeol.app.common.RuntimeConfig;

final class ProfileImageStorage {

	static final String EXTERNAL_PROFILE_URL_PREFIX = "/uploads/profiles/";
	static final String WEBAPP_PROFILE_URL_PREFIX = "/resources/uploads/profiles/";

	private ProfileImageStorage() {
	}

	static File getProfileDirectory(HttpSession session, String profileImageUrl) {
		if (profileImageUrl != null && profileImageUrl.startsWith(EXTERNAL_PROFILE_URL_PREFIX)) {
			File externalRoot = getExternalUploadRoot();
			return externalRoot == null ? null : new File(externalRoot, "profiles");
		}
		if (profileImageUrl != null && profileImageUrl.startsWith(WEBAPP_PROFILE_URL_PREFIX)) {
			return getWebappProfileDirectory(session);
		}

		File externalRoot = getExternalUploadRoot();
		if (externalRoot != null) {
			return new File(externalRoot, "profiles");
		}
		return getWebappProfileDirectory(session);
	}

	static File getExternalProfileDirectory() {
		File externalRoot = getExternalUploadRoot();
		return externalRoot == null ? null : new File(externalRoot, "profiles");
	}

	static String buildPublicProfileUrl(String fileName) {
		return getExternalUploadRoot() == null
				? WEBAPP_PROFILE_URL_PREFIX + fileName
				: EXTERNAL_PROFILE_URL_PREFIX + fileName;
	}

	static String getProfileFileName(String profileImageUrl) {
		if (profileImageUrl == null) {
			return null;
		}
		String fileName = null;
		if (profileImageUrl.startsWith(EXTERNAL_PROFILE_URL_PREFIX)) {
			fileName = profileImageUrl.substring(EXTERNAL_PROFILE_URL_PREFIX.length());
		} else if (profileImageUrl.startsWith(WEBAPP_PROFILE_URL_PREFIX)) {
			fileName = profileImageUrl.substring(WEBAPP_PROFILE_URL_PREFIX.length());
		}
		if (!isSafeFileName(fileName)) {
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

	private static File getWebappProfileDirectory(HttpSession session) {
		if (session == null || session.getServletContext() == null) {
			return null;
		}
		String uploadRoot = session.getServletContext().getRealPath(WEBAPP_PROFILE_URL_PREFIX);
		return uploadRoot == null ? null : new File(uploadRoot);
	}

	private static File getExternalUploadRoot() {
		String uploadRoot = RuntimeConfig.get("mutbyeol.upload.root", "MUTBYEOL_UPLOAD_ROOT", "");
		if (uploadRoot == null || uploadRoot.trim().isEmpty()) {
			return null;
		}
		return new File(uploadRoot.trim());
	}

}

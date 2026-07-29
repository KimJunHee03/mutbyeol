package com.mutbyeol.app.member;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Locale;

import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
public class ProfileImageResourceController {

	@RequestMapping(value = "/uploads/profiles/{fileName:.+}", method = RequestMethod.GET)
	public void profileImage(@PathVariable("fileName") String fileName, HttpServletResponse response)
			throws IOException {

		if (!ProfileImageStorage.isSafeFileName(fileName)) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		File uploadDirectory = ProfileImageStorage.getExternalProfileDirectory();
		if (uploadDirectory == null) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		File target = new File(uploadDirectory, fileName).getCanonicalFile();
		File base = uploadDirectory.getCanonicalFile();
		if (!target.getParentFile().equals(base) || !target.isFile()) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		String contentType = Files.probeContentType(target.toPath());
		if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		response.setContentType(contentType);
		response.setHeader("X-Content-Type-Options", "nosniff");
		response.setHeader("Cache-Control", "private, max-age=604800");
		Files.copy(target.toPath(), response.getOutputStream());
	}

}

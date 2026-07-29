package com.mutbyeol.app.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RuntimeConfig {

	private RuntimeConfig() {
	}

	public static String get(String systemPropertyName, String environmentName, String fallback) {
		String value = trimToNull(System.getProperty(systemPropertyName));
		if (value != null) {
			return value;
		}

		value = trimToNull(System.getenv(environmentName));
		if (value != null) {
			return value;
		}

		value = trimToNull(readWindowsUserEnvironment(environmentName));
		if (value != null) {
			return value;
		}

		return fallback == null ? "" : fallback.trim();
	}

	private static String readWindowsUserEnvironment(String environmentName) {
		String osName = System.getProperty("os.name", "");
		if (!osName.toLowerCase().contains("win")) {
			return null;
		}

		Process process = null;
		try {
			process = new ProcessBuilder("reg", "query", "HKCU\\Environment", "/v", environmentName)
					.redirectErrorStream(true)
					.start();
			String output = readOutput(process);
			if (!process.waitFor(2, TimeUnit.SECONDS) || process.exitValue() != 0) {
				return null;
			}
			return extractRegistryValue(environmentName, output);
		} catch (IOException ex) {
			return null;
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			return null;
		} finally {
			if (process != null) {
				process.destroy();
			}
		}
	}

	private static String readOutput(Process process) throws IOException {
		StringBuilder output = new StringBuilder();
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
			String line;
			while ((line = reader.readLine()) != null) {
				output.append(line).append('\n');
			}
		}
		return output.toString();
	}

	private static String extractRegistryValue(String environmentName, String output) {
		Pattern pattern = Pattern.compile("^\\s*" + Pattern.quote(environmentName) + "\\s+REG_\\w+\\s+(.*)$",
				Pattern.MULTILINE);
		Matcher matcher = pattern.matcher(output);
		return matcher.find() ? matcher.group(1) : null;
	}

	private static String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

}

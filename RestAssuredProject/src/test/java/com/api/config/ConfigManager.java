package com.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Single place that reads environment settings.
 *
 * Loads src/test/resources/config/{env}.properties, where env comes from -Denv
 * (default "qa"). A system property with the same name as a key wins over the file,
 * so CI can override any value without editing code: -Dbase.uri=https://other-host
 *
 * Secrets such as api.key go in config/secrets.properties, which is git-ignored and
 * optional. Its values win over {env}.properties, so keys never have to be committed.
 *
 * Priority, highest first: -D system property, secrets.properties, {env}.properties.
 */
public final class ConfigManager {

	private static final String ENV = System.getProperty("env", "qa").trim().toLowerCase();
	private static final String SECRETS_FILE = "config/secrets.properties";
	private static final Properties PROPERTIES = load(ENV);

	private ConfigManager() {
		// utility class: no instances
	}

	private static Properties load(String env) {
		String path = "config/" + env + ".properties";
		Properties properties = new Properties();
		try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream(path)) {
			if (in == null) {
				throw new IllegalStateException("Config file not found on the classpath: " + path
						+ " (check the -Denv value)");
			}
			properties.load(in);
		} catch (IOException e) {
			throw new UncheckedIOException("Could not read " + path, e);
		}
		loadSecrets(properties);
		return properties;
	}

	/** Adds non-empty values from the optional, git-ignored secrets file on top of the env file. */
	private static void loadSecrets(Properties properties) {
		try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream(SECRETS_FILE)) {
			if (in == null) {
				return; // no secrets file: fine, e.g. on CI where -D values are used instead
			}
			Properties secrets = new Properties();
			secrets.load(in);
			secrets.forEach((key, value) -> {
				if (!value.toString().isBlank()) {
					properties.setProperty(key.toString(), value.toString());
				}
			});
		} catch (IOException e) {
			throw new UncheckedIOException("Could not read " + SECRETS_FILE, e);
		}
	}

	public static String env() {
		return ENV;
	}

	/** Returns the value for a required key, failing fast if it is missing or blank. */
	public static String get(String key) {
		String value = System.getProperty(key, PROPERTIES.getProperty(key));
		if (value == null || value.isBlank()) {
			throw new IllegalStateException("Missing required config key '" + key + "' for env '" + ENV + "'");
		}
		return value.trim();
	}

	/** Returns the value for an optional key, or the default when it is missing. */
	public static String get(String key, String defaultValue) {
		String value = System.getProperty(key, PROPERTIES.getProperty(key));
		return value == null ? defaultValue : value.trim();
	}

	public static int getInt(String key) {
		return Integer.parseInt(get(key));
	}

	public static long getLong(String key) {
		return Long.parseLong(get(key));
	}

	public static boolean getBoolean(String key) {
		return Boolean.parseBoolean(get(key));
	}
}

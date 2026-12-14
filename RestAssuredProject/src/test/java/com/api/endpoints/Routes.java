package com.api.endpoints;

/**
 * Every endpoint path in one place. Paths are relative to base.uri + base.path from the config,
 * so they stay the same in every environment. If the API renames a path, only this file changes.
 */
public final class Routes {

	private Routes() {
	}

	public static final String USERS = "/users";
	public static final String USER_BY_ID = "/users/{id}";
	public static final String Login= "/login";
}

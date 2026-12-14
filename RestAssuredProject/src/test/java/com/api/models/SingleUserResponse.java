package com.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Response body of GET /users/{id}: {"data": { ...one user... }}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SingleUserResponse {

	private UserData data;

	public UserData getData() {
		return data;
	}

	public void setData(UserData data) {
		this.data = data;
	}
}

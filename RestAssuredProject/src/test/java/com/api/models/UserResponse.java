package com.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response body of POST, PUT and PATCH /users.
 *
 * ignoreUnknown = true: the API adds extra fields (support, _meta). Ignoring them keeps the
 * test focused on the fields it cares about and stops it breaking when new fields appear.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserResponse {

	private String id;
	private String name;
	private String job;
	private String createdAt;
	private String updatedAt;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getJob() {
		return job;
	}

	public void setJob(String job) {
		this.job = job;
	}

	public String getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}

	public String getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(String updatedAt) {
		this.updatedAt = updatedAt;
	}
}

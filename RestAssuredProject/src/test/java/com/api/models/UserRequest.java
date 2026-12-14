package com.api.models;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request body for creating or updating a user: {"name": "...", "job": "..."}.
 *
 * A POJO (plain Java object) instead of a hand-written JSON string: the compiler catches typos,
 * Jackson does the JSON conversion, and the Builder makes test data readable:
 *   UserRequest.builder().name("Lindsay").job("QA Engineer").build()
 *
 * NON_NULL leaves unset fields out of the JSON, which is what a PATCH (partial update) needs.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserRequest {

	private String name;
	private String job;

	public UserRequest() {
		// needed by Jackson when reading test data from JSON files
	}

	private UserRequest(Builder builder) {
		this.name = builder.name;
		this.job = builder.job;
	}

	public static Builder builder() {
		return new Builder();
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

	@Override
	public String toString() {
		// shown by TestNG as the data-driven test's parameter, so keep it readable
		return "UserRequest{name='" + name + "', job='" + job + "'}";
	}

	public static final class Builder {
		private String name;
		private String job;

		public Builder name(String name) {
			this.name = name;
			return this;
		}

		public Builder job(String job) {
			this.job = job;
			return this;
		}

		public UserRequest build() {
			return new UserRequest(this);
		}
	}
}

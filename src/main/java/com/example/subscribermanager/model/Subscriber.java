
package com.example.subscribermanager.model;

import java.time.LocalDate;

public class Subscriber {

	private String id;
	private String name;
	private String email;
	private String subscriptionType;
	private LocalDate startDate;
	private LocalDate endDate;
	private String status;

	public Subscriber() {
	}

	public Subscriber(String id, String name, String email, String subscriptionType, LocalDate startDate,
			LocalDate endDate, String status) {

		this.id = id;
		this.name = name;
		this.email = email;
		this.subscriptionType = subscriptionType;
		this.startDate = startDate;
		this.endDate = endDate;
		this.status = status;

	}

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

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getSubscriptionType() {
		return subscriptionType;
	}

	public void setSubscriptionType(String subscriptionType) {
		this.subscriptionType = subscriptionType;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

}

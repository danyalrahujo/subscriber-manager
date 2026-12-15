
package com.example.subscribermanager.model;

import java.time.LocalDate;
import java.util.Objects;

public class Subscriber {

	@Override
	public int hashCode() {
		return Objects.hash(email, endDate, id, name, startDate, status, subscriptionType);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Subscriber other = (Subscriber) obj;
		return Objects.equals(email, other.email) && Objects.equals(endDate, other.endDate)
				&& Objects.equals(id, other.id) && Objects.equals(name, other.name)
				&& Objects.equals(startDate, other.startDate) && Objects.equals(status, other.status)
				&& Objects.equals(subscriptionType, other.subscriptionType);
	}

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

	@Override
	public String toString() {
		return "Subscriber [id=" + id + ", name=" + name + ", email=" + email + ", subscriptionType=" + subscriptionType
				+ ", startDate=" + startDate + ", endDate=" + endDate + ", status=" + status + "]";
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

package com.example.subscribermanager.view;

import java.util.List;

import com.example.subscribermanager.model.Subscriber;

public interface SubscriberView {

	void showAllSubscribers(List<Subscriber> subscribers);

	void showError(String message, Subscriber subscriber);

	void subscriberAdded(Subscriber subscriber);

	void subscriberRemoved(Subscriber subscriber);

	void subscriberUpdated(Subscriber subscriber);
}
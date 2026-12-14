package com.example.subscribermanager.controller;

import com.example.subscribermanager.model.Subscriber;
import com.example.subscribermanager.repository.SubscriberRepository;
import com.example.subscribermanager.view.SubscriberView;

public class SubscriberController {

	private SubscriberView subscriberView;
	private SubscriberRepository subscriberRepository;

	public SubscriberController(SubscriberView subscriberView, SubscriberRepository subscriberRepository) {
		this.subscriberView = subscriberView;
		this.subscriberRepository = subscriberRepository;
	}

	public void allSubscribers() {
	}

	public void newSubscriber(Subscriber subscriber) {
	}

	public void deleteSubscriber(Subscriber subscriber) {
	}
}
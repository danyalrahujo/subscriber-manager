package com.example.subscribermanager.controller;

import com.example.subscribermanager.model.Subscriber;
import com.example.subscribermanager.repository.SubscriberRepository;
import com.example.subscribermanager.view.SubscriberView;

public class SubscriberController {

	private final SubscriberView subscriberView;
	private final SubscriberRepository subscriberRepository;

	public SubscriberController(SubscriberView subscriberView, SubscriberRepository subscriberRepository) {
		this.subscriberView = subscriberView;
		this.subscriberRepository = subscriberRepository;
	}

	public void allSubscribers() {
		subscriberView.showAllSubscribers(subscriberRepository.findAll());
	}

	public synchronized void newSubscriber(Subscriber subscriber) {
		Subscriber existingSubscriber = subscriberRepository.findById(subscriber.getId());

		if (existingSubscriber != null) {
			subscriberView.showError("Already existing subscriber with id " + subscriber.getId(), existingSubscriber);
			return;
		}

		subscriberRepository.save(subscriber);
		subscriberView.subscriberAdded(subscriber);
	}

	public synchronized void updateSubscriber(Subscriber subscriber) {
		Subscriber existingSubscriber = subscriberRepository.findById(subscriber.getId());

		if (existingSubscriber == null) {
			subscriberView.showError("No existing subscriber with id " + subscriber.getId(), subscriber);
			return;
		}

		subscriberRepository.update(subscriber);
		subscriberView.subscriberUpdated(subscriber);
	}

	public synchronized void deleteSubscriber(Subscriber subscriber) {
		Subscriber existingSubscriber = subscriberRepository.findById(subscriber.getId());

		if (existingSubscriber == null) {
			subscriberView.showError("No existing subscriber with id " + subscriber.getId(), subscriber);
			return;
		}

		subscriberRepository.delete(subscriber.getId());
		subscriberView.subscriberRemoved(subscriber);
	}
}
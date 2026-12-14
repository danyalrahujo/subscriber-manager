package com.example.subscribermanager.repository;

import java.util.List;

import com.example.subscribermanager.model.Subscriber;

public interface SubscriberRepository {

	List<Subscriber> findAll();

	Subscriber findById(String id);

	void save(Subscriber subscriber);

	void delete(String id);
	
	void update(Subscriber subscriber);
}

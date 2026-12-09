package com.example.subscribermanager.repository.mongo;

import java.util.List;

import org.bson.Document;

import com.example.subscribermanager.model.Subscriber;
import com.example.subscribermanager.repository.SubscriberRepository;
import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import java.util.Collections;

public class SubscriberMongoRepository implements SubscriberRepository {

	public static final String DATABASE_NAME = "subscriber_manager";
	public static final String COLLECTION_NAME = "subscriber";

	private MongoCollection<Document> subscriberCollection;

	public SubscriberMongoRepository(MongoClient client) {
		subscriberCollection = client.getDatabase(DATABASE_NAME).getCollection(COLLECTION_NAME);
	}

	@Override
	public List<Subscriber> findAll() {
	    return Collections.emptyList();
	}

	@Override
	public Subscriber findById(String id) {
		return null;
	}

	@Override
	public void save(Subscriber subscriber) {
	}

	@Override
	public void delete(String id) {
	}
}
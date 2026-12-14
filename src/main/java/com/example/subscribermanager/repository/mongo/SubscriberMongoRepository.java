package com.example.subscribermanager.repository.mongo;

import java.util.List;

import org.bson.Document;

import com.example.subscribermanager.model.Subscriber;
import com.example.subscribermanager.repository.SubscriberRepository;
import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import java.util.Collections;
import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import com.mongodb.client.model.Filters;

public class SubscriberMongoRepository implements SubscriberRepository {

	public static final String DATABASE_NAME = "subscriber_manager";
	public static final String COLLECTION_NAME = "subscriber";

	private MongoCollection<Document> subscriberCollection;

	public SubscriberMongoRepository(MongoClient client) {
		subscriberCollection = client.getDatabase(DATABASE_NAME).getCollection(COLLECTION_NAME);
	}

	@Override
	public List<Subscriber> findAll() {
		return StreamSupport.stream(subscriberCollection.find().spliterator(), false)
				.map(this::fromDocumentToSubscriber).collect(Collectors.toList());
	}

	private Subscriber fromDocumentToSubscriber(Document document) {
		return new Subscriber(document.getString("id"), document.getString("name"), document.getString("email"),
				document.getString("subscriptionType"),
				document.getDate("startDate") == null ? null
						: document.getDate("startDate").toInstant().atZone(java.time.ZoneId.systemDefault())
								.toLocalDate(),
				document.getDate("endDate") == null ? null
						: document.getDate("endDate").toInstant().atZone(java.time.ZoneId.systemDefault())
								.toLocalDate(),
				document.getString("status"));
	}

	@Override
	public Subscriber findById(String id) {
		Document document = subscriberCollection.find(Filters.eq("id", id)).first();

		if (document != null) {
			return fromDocumentToSubscriber(document);
		}

		return null;
	}

	@Override
	public void save(Subscriber subscriber) {
		subscriberCollection.insertOne(new Document().append("id", subscriber.getId())
				.append("name", subscriber.getName()).append("email", subscriber.getEmail())
				.append("subscriptionType", subscriber.getSubscriptionType())
				.append("startDate", subscriber.getStartDate()).append("endDate", subscriber.getEndDate())
				.append("status", subscriber.getStatus()));
	}

	@Override
	public void delete(String id) {
		subscriberCollection.deleteOne(Filters.eq("id", id));
	}

	@Override
	public void update(Subscriber subscriber) {
		subscriberCollection.replaceOne(Filters.eq("id", subscriber.getId()),
				new Document().append("id", subscriber.getId()).append("name", subscriber.getName())
						.append("email", subscriber.getEmail())
						.append("subscriptionType", subscriber.getSubscriptionType())
						.append("startDate", subscriber.getStartDate()).append("endDate", subscriber.getEndDate())
						.append("status", subscriber.getStatus()));
	}
}
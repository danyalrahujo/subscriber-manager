package com.example.subscribermanager.repository.mongo;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;

import com.example.subscribermanager.model.Subscriber;
import com.example.subscribermanager.repository.SubscriberRepository;
import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;

public class SubscriberMongoRepository implements SubscriberRepository {

	public static final String DATABASE_NAME = "subscriber_manager";
	public static final String COLLECTION_NAME = "subscriber";
	private static final String ID = "id";
	private static final String NAME = "name";
	private static final String EMAIL = "email";
	private static final String SUBSCRIPTION_TYPE = "subscriptionType";
	private static final String START_DATE = "startDate";
	private static final String END_DATE = "endDate";
	private static final String STATUS = "status";

	private final MongoCollection<Document> subscriberCollection;

	public SubscriberMongoRepository(MongoClient client, String databaseName, String collectionName) {
		subscriberCollection = client.getDatabase(databaseName).getCollection(collectionName);
	}

	@Override
	public List<Subscriber> findAll() {
		return StreamSupport.stream(subscriberCollection.find().spliterator(), false)
				.map(this::fromDocumentToSubscriber).collect(Collectors.toList());
	}

	private Subscriber fromDocumentToSubscriber(Document document) {
		return new Subscriber(document.getString(ID), document.getString(NAME), document.getString(EMAIL),
				document.getString(SUBSCRIPTION_TYPE),
				document.getDate(START_DATE) == null ? null
						: document.getDate(START_DATE).toInstant().atZone(java.time.ZoneId.systemDefault())
								.toLocalDate(),
				document.getDate(END_DATE) == null ? null
						: document.getDate(END_DATE).toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate(),
				document.getString(STATUS));
	}

	@Override
	public Subscriber findById(String id) {
		Document document = subscriberCollection.find(Filters.eq(ID, id)).first();

		if (document != null) {
			return fromDocumentToSubscriber(document);
		}

		return null;
	}

	@Override
	public void save(Subscriber subscriber) {
		subscriberCollection.insertOne(new Document().append(ID, subscriber.getId()).append(NAME, subscriber.getName())
				.append(EMAIL, subscriber.getEmail()).append(SUBSCRIPTION_TYPE, subscriber.getSubscriptionType())
				.append(START_DATE, subscriber.getStartDate()).append(END_DATE, subscriber.getEndDate())
				.append(STATUS, subscriber.getStatus()));
	}

	@Override
	public void delete(String id) {
		subscriberCollection.deleteOne(Filters.eq(ID, id));
	}

	@Override
	public void update(Subscriber subscriber) {
		subscriberCollection.replaceOne(Filters.eq(ID, subscriber.getId()),
				new Document().append(ID, subscriber.getId()).append(NAME, subscriber.getName())
						.append(EMAIL, subscriber.getEmail())
						.append(SUBSCRIPTION_TYPE, subscriber.getSubscriptionType())
						.append(START_DATE, subscriber.getStartDate()).append(END_DATE, subscriber.getEndDate())
						.append(STATUS, subscriber.getStatus()));
	}
}
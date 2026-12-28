package com.example.subscribermanager.controller;

import static java.util.Arrays.asList;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.subscribermanager.model.Subscriber;
import com.example.subscribermanager.repository.SubscriberRepository;
import com.example.subscribermanager.repository.mongo.SubscriberMongoRepository;
import com.example.subscribermanager.view.SubscriberView;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

public class SubscriberControllerIT {

	private static int mongoPort = Integer.parseInt(System.getProperty("mongo.port", "27017"));

	@Mock
	private SubscriberView subscriberView;

	private SubscriberRepository subscriberRepository;
	private SubscriberController subscriberController;
	private MongoClient client;
	private AutoCloseable closeable;

	@Before
	public void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
		client = new MongoClient(new ServerAddress("localhost", mongoPort));
		subscriberRepository = new SubscriberMongoRepository(client, SubscriberMongoRepository.DATABASE_NAME,
				SubscriberMongoRepository.COLLECTION_NAME);

		for (Subscriber subscriber : subscriberRepository.findAll()) {
			subscriberRepository.delete(subscriber.getId());
		}

		subscriberController = new SubscriberController(subscriberView, subscriberRepository);
	}

	@After
	public void tearDown() throws Exception {
		client.close();
		closeable.close();
	}

	@Test
	public void testAllSubscribers() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		subscriberRepository.save(subscriber);

		subscriberController.allSubscribers();

		verify(subscriberView).showAllSubscribers(asList(subscriber));
	}

	@Test
	public void testNewSubscriber() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");

		subscriberController.newSubscriber(subscriber);

		verify(subscriberView).subscriberAdded(subscriber);
	}

	@Test
	public void testUpdateSubscriber() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		subscriberRepository.save(subscriber);

		Subscriber updatedSubscriber = new Subscriber("1", "updated", "updated@example.com", "yearly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "inactive");

		subscriberController.updateSubscriber(updatedSubscriber);

		verify(subscriberView).subscriberUpdated(updatedSubscriber);
	}

	@Test
	public void testDeleteSubscriber() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		subscriberRepository.save(subscriber);

		subscriberController.deleteSubscriber(subscriber);

		verify(subscriberView).subscriberRemoved(subscriber);
	}
}
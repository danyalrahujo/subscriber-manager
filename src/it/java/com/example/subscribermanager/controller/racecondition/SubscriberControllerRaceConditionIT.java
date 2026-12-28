package com.example.subscribermanager.controller.racecondition;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.bson.Document;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.subscribermanager.controller.SubscriberController;
import com.example.subscribermanager.model.Subscriber;
import com.example.subscribermanager.repository.SubscriberRepository;
import com.example.subscribermanager.repository.mongo.SubscriberMongoRepository;
import com.example.subscribermanager.view.SubscriberView;
import com.mongodb.MongoClient;
import com.mongodb.MongoWriteException;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;

public class SubscriberControllerRaceConditionIT {

	@Mock
	private SubscriberView subscriberView;

	private SubscriberRepository subscriberRepository;

	private MongoClient mongoClient;

	private AutoCloseable closeable;

	@Before
	public void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
		int mongoPort = Integer.parseInt(System.getProperty("mongo.port", "27017"));
		mongoClient = new MongoClient(new ServerAddress("localhost", mongoPort));
		MongoDatabase database = mongoClient.getDatabase("subscriber_manager");
		database.drop();
		MongoCollection<Document> subscriberCollection = database.getCollection("subscriber");
		subscriberCollection.createIndex(Indexes.ascending("id"), new IndexOptions().unique(true));
		subscriberRepository = new SubscriberMongoRepository(mongoClient, SubscriberMongoRepository.DATABASE_NAME,
				SubscriberMongoRepository.COLLECTION_NAME);
	}

	@After
	public void tearDown() throws Exception {
		mongoClient.close();
		closeable.close();
	}

	@Test
	public void testNewSubscriberConcurrent() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		List<Thread> threads = IntStream.range(0, 10).mapToObj(i -> new Thread(() -> {
			try {
				new SubscriberController(subscriberView, subscriberRepository).newSubscriber(subscriber);
			} catch (MongoWriteException e) {
				e.printStackTrace();
			}
		})).peek(t -> t.start()).collect(Collectors.toList());
		await().atMost(10, SECONDS).until(() -> threads.stream().noneMatch(t -> t.isAlive()));
		assertThat(subscriberRepository.findAll()).containsExactly(subscriber);
	}
}
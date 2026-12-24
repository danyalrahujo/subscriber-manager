package com.example.subscribermanager.repository.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import org.bson.Document;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MongoDBContainer;

import com.example.subscribermanager.model.Subscriber;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class SubscriberMongoRepositoryTestcontainersIT {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.3");

	private MongoClient client;
	private SubscriberMongoRepository subscriberRepository;
	private MongoCollection<Document> subscriberCollection;

	@Before
	public void setup() {
		client = new MongoClient(new ServerAddress(mongo.getHost(), mongo.getMappedPort(27017)));
		subscriberRepository = new SubscriberMongoRepository(client, SubscriberMongoRepository.DATABASE_NAME,
				SubscriberMongoRepository.COLLECTION_NAME);

		MongoDatabase database = client.getDatabase(SubscriberMongoRepository.DATABASE_NAME);
		database.drop();

		subscriberCollection = database.getCollection(SubscriberMongoRepository.COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void testFindAll() {
		addTestSubscriberToDatabase("1", "test1");
		addTestSubscriberToDatabase("2", "test2");

		assertThat(subscriberRepository.findAll()).containsExactly(
				new Subscriber("1", "test1", "test1@example.com", "monthly", LocalDate.parse("2026-12-15"),
						LocalDate.parse("2027-12-15"), "active"),
				new Subscriber("2", "test2", "test2@example.com", "monthly", LocalDate.parse("2026-12-15"),
						LocalDate.parse("2027-12-15"), "active"));
	}

	private void addTestSubscriberToDatabase(String id, String name) {
		subscriberCollection.insertOne(new Document().append("id", id).append("name", name)
				.append("email", name + "@example.com").append("subscriptionType", "monthly")
				.append("startDate", toDate(LocalDate.parse("2026-12-15")))
				.append("endDate", toDate(LocalDate.parse("2027-12-15"))).append("status", "active"));
	}

	private Date toDate(LocalDate localDate) {
		return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
	}

	@Test
	public void testFindById() {
		addTestSubscriberToDatabase("1", "test1");
		addTestSubscriberToDatabase("2", "test2");

		assertThat(subscriberRepository.findById("2")).isEqualTo(new Subscriber("2", "test2", "test2@example.com",
				"monthly", LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active"));
	}

	@Test
	public void testSave() {
		Subscriber subscriber = new Subscriber("1", "test1", "test1@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");

		subscriberRepository.save(subscriber);

		assertThat(subscriberRepository.findById("1")).isEqualTo(subscriber);
	}

	@Test
	public void testUpdate() {
		addTestSubscriberToDatabase("1", "test1");

		Subscriber updatedSubscriber = new Subscriber("1", "updated", "updated@example.com", "yearly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "inactive");

		subscriberRepository.update(updatedSubscriber);

		assertThat(subscriberRepository.findById("1")).isEqualTo(updatedSubscriber);
	}

	@Test
	public void testDelete() {
		addTestSubscriberToDatabase("1", "test1");

		subscriberRepository.delete("1");

		assertThat(subscriberRepository.findAll()).isEmpty();
	}
}
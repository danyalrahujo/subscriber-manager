package com.example.subscribermanager.repository.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.example.subscribermanager.model.Subscriber;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

public class SubscriberMongoRepositoryTest {

	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient client;
	private SubscriberMongoRepository subscriberRepository;
	private MongoCollection<Document> subscriberCollection;

	@BeforeClass
	public static void setupServer() {
		server = new MongoServer(new MemoryBackend());
		serverAddress = server.bind();
	}

	@AfterClass
	public static void shutdownServer() {
		server.shutdown();
	}

	@Before
	public void setup() {
		client = new MongoClient(new ServerAddress(serverAddress));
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
	public void testFindAllWhenDatabaseIsEmpty() {
		assertThat(subscriberRepository.findAll()).isEmpty();
	}

	@Test
	public void testFindAllWhenDatabaseIsNotEmpty() {
		addTestSubscriberToDatabase("1", "test1");
		addTestSubscriberToDatabase("2", "test2");

		assertThat(subscriberRepository.findAll()).hasSize(2);
	}

	private void addTestSubscriberToDatabase(String id, String name) {
		subscriberCollection.insertOne(new Document().append("id", id).append("name", name));
	}

	@Test
	public void testFindByIdNotFound() {
		assertThat(subscriberRepository.findById("1")).isNull();
	}

	@Test
	public void testFindByIdFound() {
		addTestSubscriberToDatabase("1", "test1");
		addTestSubscriberToDatabase("2", "test2");

		Subscriber subscriber = subscriberRepository.findById("2");

		assertThat(subscriber).isNotNull();
		assertThat(subscriber.getId()).isEqualTo("2");
		assertThat(subscriber.getName()).isEqualTo("test2");
	}

	@Test
	public void testSaveNewSubscriber() {
		Subscriber subscriber = new Subscriber("3", "test3", "test3@example.com", "Premium", null, null, "ACTIVE");

		subscriberRepository.save(subscriber);

		Document document = subscriberCollection.find(new Document("id", "3")).first();

		assertThat(document).isNotNull();
		assertThat(document.getString("id")).isEqualTo("3");
		assertThat(document.getString("name")).isEqualTo("test3");
		assertThat(document.getString("email")).isEqualTo("test3@example.com");
		assertThat(document.getString("subscriptionType")).isEqualTo("Premium");
		assertThat(document.getString("status")).isEqualTo("ACTIVE");
	}

	@Test
	public void testUpdateSubscriber() {
		addTestSubscriberToDatabase("1", "test1");

		Subscriber subscriber = new Subscriber("1", "updatedName", "updated@example.com", "Premium", null, null,
				"ACTIVE");

		subscriberRepository.update(subscriber);

		Document document = subscriberCollection.find(new Document("id", "1")).first();

		assertThat(document).isNotNull();
		assertThat(document.getString("id")).isEqualTo("1");
		assertThat(document.getString("name")).isEqualTo("updatedName");
		assertThat(document.getString("email")).isEqualTo("updated@example.com");
		assertThat(document.getString("subscriptionType")).isEqualTo("Premium");
		assertThat(document.getString("status")).isEqualTo("ACTIVE");
	}

	@Test
	public void testDelete() {
		addTestSubscriberToDatabase("1", "test1");

		subscriberRepository.delete("1");

		assertThat(readAllSubscribersFromDatabase()).isEmpty();
	}

	private List<Subscriber> readAllSubscribersFromDatabase() {
		return StreamSupport.stream(subscriberCollection.find().spliterator(), false)
				.map(d -> new Subscriber("" + d.get("id"), "" + d.get("name"), null, null, null, null, null))
				.collect(Collectors.toList());
	}

	@Test
	public void testFindByIdWhenBothDatesArePresent() {
		LocalDate startDate = LocalDate.of(2026, 1, 1);
		LocalDate endDate = LocalDate.of(2026, 12, 31);

		Date start = Date.from(startDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
		Date end = Date.from(endDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

		subscriberCollection.insertOne(new Document().append("id", "1").append("name", "test1")
				.append("startDate", start).append("endDate", end));

		Subscriber subscriber = subscriberRepository.findById("1");

		assertThat(subscriber).isNotNull();
		assertThat(subscriber.getStartDate()).isEqualTo(startDate);
		assertThat(subscriber.getEndDate()).isEqualTo(endDate);
	}

	@Test
	public void testFindByIdWhenEndDateIsNull() {
		LocalDate startDate = LocalDate.of(2026, 1, 1);

		Date start = Date.from(startDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

		subscriberCollection
				.insertOne(new Document().append("id", "1").append("name", "test1").append("startDate", start));

		Subscriber subscriber = subscriberRepository.findById("1");

		assertThat(subscriber).isNotNull();
		assertThat(subscriber.getStartDate()).isEqualTo(startDate);
		assertThat(subscriber.getEndDate()).isNull();
	}

	@Test
	public void testFindByIdWhenStartDateIsNull() {
		LocalDate endDate = LocalDate.of(2026, 12, 31);

		Date end = Date.from(endDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

		subscriberCollection.insertOne(new Document().append("id", "1").append("name", "test1").append("endDate", end));

		Subscriber subscriber = subscriberRepository.findById("1");

		assertThat(subscriber).isNotNull();
		assertThat(subscriber.getStartDate()).isNull();
		assertThat(subscriber.getEndDate()).isEqualTo(endDate);
	}

	@Test
	public void testUpdateSubscriberWhenSubscriberDoesNotExist() {
		Subscriber subscriber = new Subscriber("1", "test1", "test1@example.com", "Premium", null, null, "ACTIVE");

		subscriberRepository.update(subscriber);

		assertThat(subscriberCollection.countDocuments()).isZero();
	}

	@Test
	public void testDeleteSubscriberWhenSubscriberDoesNotExist() {
		subscriberRepository.delete("1");

		assertThat(subscriberCollection.countDocuments()).isZero();
	}
}
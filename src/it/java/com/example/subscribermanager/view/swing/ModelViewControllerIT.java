package com.example.subscribermanager.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.MongoDBContainer;

import com.example.subscribermanager.controller.SubscriberController;
import com.example.subscribermanager.model.Subscriber;
import com.example.subscribermanager.repository.mongo.SubscriberMongoRepository;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

@RunWith(GUITestRunner.class)
public class ModelViewControllerIT extends AssertJSwingJUnitTestCase {
	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.3");

	private MongoClient mongoClient;

	private FrameFixture window;
	private SubscriberController subscriberController;
	private SubscriberMongoRepository subscriberRepository;

	@Override
	protected void onSetUp() {
		mongoClient = new MongoClient(new ServerAddress(mongo.getHost(), mongo.getFirstMappedPort()));
		subscriberRepository = new SubscriberMongoRepository(mongoClient, SubscriberMongoRepository.DATABASE_NAME,
				SubscriberMongoRepository.COLLECTION_NAME);
		for (Subscriber subscriber : subscriberRepository.findAll()) {
			subscriberRepository.delete(subscriber.getId());
		}
		window = new FrameFixture(robot(), GuiActionRunner.execute(() -> {
			SubscriberSwingView subscriberSwingView = new SubscriberSwingView();
			subscriberController = new SubscriberController(subscriberSwingView, subscriberRepository);
			subscriberSwingView.setSubscriberController(subscriberController);
			return subscriberSwingView;
		}));
		window.show();
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test
	public void testAddSubscriber() {

		window.textBox("idTextBox").setText("1");
		window.textBox("nameTextBox").setText("test");
		window.textBox("emailTextBox").setText("test@example.com");
		window.textBox("subscriptionTypeTextBox").setText("monthly");
		window.textBox("startDateTextBox").setText("2026-12-15");
		window.textBox("endDateTextBox").setText("2027-12-15");
		window.textBox("statusTextBox").setText("active");
		window.button(JButtonMatcher.withText("Add")).click();
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(subscriberRepository.findById("1"))
						.isEqualTo(new Subscriber("1", "test", "test@example.com", "monthly",
								LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active")));
	}

	@Test
	public void testDeleteSubscriber() {

		subscriberRepository.save(new Subscriber("99", "existing", "existing@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active"));
		GuiActionRunner.execute(() -> subscriberController.allSubscribers());
		window.list().selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(subscriberRepository.findById("99")).isNull());
	}
}
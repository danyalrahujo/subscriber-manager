package com.example.subscribermanager.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.swing.timing.Pause.pause;
import static org.assertj.swing.timing.Timeout.timeout;
import static org.awaitility.Awaitility.await;

import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.assertj.swing.timing.Condition;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.example.subscribermanager.controller.SubscriberController;
import com.example.subscribermanager.model.Subscriber;
import com.example.subscribermanager.repository.mongo.SubscriberMongoRepository;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

@RunWith(GUITestRunner.class)
public class SubscriberSwingViewIT extends AssertJSwingJUnitTestCase {
	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient mongoClient;

	private FrameFixture window;
	private SubscriberSwingView subscriberSwingView;
	private SubscriberController subscriberController;
	private SubscriberMongoRepository subscriberRepository;

	@BeforeClass
	public static void setupServer() {
		server = new MongoServer(new MemoryBackend());

		serverAddress = server.bind();
	}

	@AfterClass
	public static void shutdownServer() {
		server.shutdown();
	}

	@Override
	protected void onSetUp() {
		mongoClient = new MongoClient(new ServerAddress(serverAddress));
		subscriberRepository = new SubscriberMongoRepository(mongoClient, SubscriberMongoRepository.DATABASE_NAME,
				SubscriberMongoRepository.COLLECTION_NAME);

		for (Subscriber subscriber : subscriberRepository.findAll()) {
			subscriberRepository.delete(subscriber.getId());
		}
		GuiActionRunner.execute(() -> {
			subscriberSwingView = new SubscriberSwingView();
			subscriberController = new SubscriberController(subscriberSwingView, subscriberRepository);
			subscriberSwingView.setSubscriberController(subscriberController);
			return subscriberSwingView;
		});
		window = new FrameFixture(robot(), subscriberSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test
	@GUITest
	public void testAllSubscribers() {

		Subscriber subscriber1 = new Subscriber("1", "test1", "test1@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		Subscriber subscriber2 = new Subscriber("2", "test2", "test2@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		subscriberRepository.save(subscriber1);
		subscriberRepository.save(subscriber2);

		GuiActionRunner.execute(() -> subscriberController.allSubscribers());

		assertThat(window.list().contents()).containsExactly(subscriber1.toString(), subscriber2.toString());
	}

	@Test
	@GUITest
	public void testAddButtonSuccess() {
		window.textBox("idTextBox").setText("1");
		window.textBox("nameTextBox").setText("test");
		window.textBox("emailTextBox").setText("test@example.com");
		window.textBox("subscriptionTypeTextBox").setText("monthly");
		window.textBox("startDateTextBox").setText("2026-12-15");
		window.textBox("endDateTextBox").setText("2027-12-15");
		window.textBox("statusTextBox").setText("active");
		window.button(JButtonMatcher.withText("Add")).click();
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list().contents())
						.containsExactly(new Subscriber("1", "test", "test@example.com", "monthly",
								LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active").toString()));
	}

	@Test
	@GUITest
	public void testAddButtonError() {
		Subscriber existingSubscriber = new Subscriber("1", "existing", "existing@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		subscriberRepository.save(existingSubscriber);
		window.textBox("idTextBox").setText("1");
		window.textBox("nameTextBox").setText("test");
		window.textBox("emailTextBox").setText("test@example.com");
		window.textBox("subscriptionTypeTextBox").setText("monthly");
		window.textBox("startDateTextBox").setText("2026-12-15");
		window.textBox("endDateTextBox").setText("2027-12-15");
		window.textBox("statusTextBox").setText("active");
		window.button(JButtonMatcher.withText("Add")).click();
		pause(new Condition("Error label to contain text") {
			@Override
			public boolean test() {
				return ("Already existing subscriber with id 1: " + existingSubscriber)
						.equals(window.label("errorMessageLabel").target().getText());
			}
		}, timeout(5000));
		assertThat(window.list().contents()).isEmpty();
		window.label("errorMessageLabel").requireText("Already existing subscriber with id 1: " + existingSubscriber);
	}

	@Test
	@GUITest
	public void testUpdateButtonSuccess() {

		GuiActionRunner.execute(() -> subscriberController.newSubscriber(new Subscriber("1", "test", "test@example.com",
				"monthly", LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active")));

		window.list().selectItem(0);
		window.textBox("nameTextBox").setText("updated");
		window.textBox("emailTextBox").setText("updated@example.com");
		window.textBox("subscriptionTypeTextBox").setText("yearly");
		window.textBox("statusTextBox").setText("inactive");
		window.button(JButtonMatcher.withText("Update Selected")).click();
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list().contents())
						.containsExactly(new Subscriber("1", "updated", "updated@example.com", "yearly",
								LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "inactive").toString()));
	}

	@Test
	@GUITest
	public void testDeleteButtonSuccess() {

		GuiActionRunner.execute(
				() -> subscriberController.newSubscriber(new Subscriber("1", "toremove", "toremove@example.com",
						"monthly", LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active")));

		window.list().selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.list().contents()).isEmpty());
	}

	@Test
	@GUITest
	public void testDeleteButtonError() {
		Subscriber subscriber = new Subscriber("1", "non existent", "nonexistent@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		GuiActionRunner.execute(() -> subscriberSwingView.getListSubscribersModel().addElement(subscriber));
		window.list().selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		pause(new Condition("Error label to contain text") {
			@Override
			public boolean test() {
				return ("No existing subscriber with id 1: " + subscriber)
						.equals(window.label("errorMessageLabel").target().getText());
			}
		}, timeout(5000));
		assertThat(window.list().contents()).containsExactly(subscriber.toString());
		window.label("errorMessageLabel").requireText("No existing subscriber with id 1: " + subscriber);
	}
}
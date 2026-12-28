package com.example.subscribermanager.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.swing.launcher.ApplicationLauncher.application;
import static org.awaitility.Awaitility.await;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import javax.swing.JFrame;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.finder.WindowFinder;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.bson.Document;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.MongoDBContainer;
import com.mongodb.client.model.Filters;
import com.mongodb.MongoClient;

@RunWith(GUITestRunner.class)
public class SubscriberSwingAppE2E extends AssertJSwingJUnitTestCase {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.3");

	private static final String DB_NAME = "test-db";
	private static final String COLLECTION_NAME = "test-collection";
	private static final String SUBSCRIBER_FIXTURE_1_ID = "1";
	private static final String SUBSCRIBER_FIXTURE_1_NAME = "first subscriber";
	private static final String SUBSCRIBER_FIXTURE_2_ID = "2";
	private static final String SUBSCRIBER_FIXTURE_2_NAME = "second subscriber";

	private MongoClient mongoClient;
	private FrameFixture window;

	@Override
	protected void onSetUp() {
		String containerIpAddress = mongo.getHost();
		Integer mappedPort = mongo.getFirstMappedPort();
		mongoClient = new MongoClient(containerIpAddress, mappedPort);
		mongoClient.getDatabase(DB_NAME).drop();
		addTestSubscriberToDatabase(SUBSCRIBER_FIXTURE_1_ID, SUBSCRIBER_FIXTURE_1_NAME);
		addTestSubscriberToDatabase(SUBSCRIBER_FIXTURE_2_ID, SUBSCRIBER_FIXTURE_2_NAME);
		application("com.example.subscribermanager.app.swing.SubscriberSwingApp")
				.withArgs("--mongo-host=" + containerIpAddress, "--mongo-port=" + mappedPort.toString(),
						"--db-name=" + DB_NAME, "--db-collection=" + COLLECTION_NAME)
				.start();
		window = WindowFinder.findFrame(new GenericTypeMatcher<JFrame>(JFrame.class) {
			@Override
			protected boolean isMatching(JFrame frame) {
				return "Subscriber View".equals(frame.getTitle()) && frame.isShowing();
			}
		}).using(robot());
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test
	@GUITest
	public void testOnStartAllDatabaseElementsAreShown() {
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list().contents())
						.anySatisfy(e -> assertThat(e).contains(SUBSCRIBER_FIXTURE_1_ID, SUBSCRIBER_FIXTURE_1_NAME))
						.anySatisfy(e -> assertThat(e).contains(SUBSCRIBER_FIXTURE_2_ID, SUBSCRIBER_FIXTURE_2_NAME)));
	}

	private void addTestSubscriberToDatabase(String id, String name) {
		mongoClient.getDatabase(DB_NAME).getCollection(COLLECTION_NAME)
				.insertOne(new Document().append("id", id).append("name", name)
						.append("email", name.replace(" ", ".") + "@example.com").append("subscriptionType", "monthly")
						.append("startDate", toDate(LocalDate.of(2026, 12, 25)))
						.append("endDate", toDate(LocalDate.of(2027, 12, 25))).append("status", "active"));
	}

	private void removeTestSubscriberFromDatabase(String id) {
		mongoClient.getDatabase(DB_NAME).getCollection(COLLECTION_NAME).deleteOne(Filters.eq("id", id));
	}

	private Date toDate(LocalDate localDate) {
		return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
	}

	@Test
	@GUITest
	public void testAddButtonSuccess() {
		window.textBox("idTextBox").setText("10");
		window.textBox("nameTextBox").setText("new subscriber");
		window.textBox("emailTextBox").setText("new.subscriber@example.com");
		window.textBox("subscriptionTypeTextBox").setText("monthly");
		window.textBox("startDateTextBox").setText("2026-12-25");
		window.textBox("endDateTextBox").setText("2027-12-25");
		window.textBox("statusTextBox").setText("active");
		window.button(JButtonMatcher.withText("Add")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.list().contents())
				.anySatisfy(e -> assertThat(e).contains("10", "new subscriber")));
	}

	@Test
	@GUITest
	public void testAddButtonError() {
		window.textBox("idTextBox").setText(SUBSCRIBER_FIXTURE_1_ID);
		window.textBox("nameTextBox").setText("new one");
		window.textBox("emailTextBox").setText("new.one@example.com");
		window.textBox("subscriptionTypeTextBox").setText("monthly");
		window.textBox("startDateTextBox").setText("2026-12-25");
		window.textBox("endDateTextBox").setText("2027-12-25");
		window.textBox("statusTextBox").setText("active");
		window.button(JButtonMatcher.withText("Add")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.label("errorMessageLabel").text())
				.contains(SUBSCRIBER_FIXTURE_1_ID, SUBSCRIBER_FIXTURE_1_NAME));
	}

	@Test
	@GUITest
	public void testDeleteButtonSuccess() {
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.list().contents())
				.anySatisfy(e -> assertThat(e).contains(SUBSCRIBER_FIXTURE_1_NAME)));
		window.list().selectItem(Pattern.compile(".*" + SUBSCRIBER_FIXTURE_1_NAME + ".*"));
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(
				() -> assertThat(window.list().contents()).noneMatch(e -> e.contains(SUBSCRIBER_FIXTURE_1_NAME)));
	}

	@Test
	@GUITest
	public void testDeleteButtonError() {
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.list().contents())
				.anySatisfy(e -> assertThat(e).contains(SUBSCRIBER_FIXTURE_1_NAME)));
		window.list().selectItem(Pattern.compile(".*" + SUBSCRIBER_FIXTURE_1_NAME + ".*"));
		removeTestSubscriberFromDatabase(SUBSCRIBER_FIXTURE_1_ID);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.label("errorMessageLabel").text())
				.contains(SUBSCRIBER_FIXTURE_1_ID, SUBSCRIBER_FIXTURE_1_NAME));
	}

	@Test
	@GUITest
	public void testUpdateButtonSuccess() {
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.list().contents())
				.anySatisfy(e -> assertThat(e).contains(SUBSCRIBER_FIXTURE_1_NAME)));
		window.list().selectItem(Pattern.compile(".*" + SUBSCRIBER_FIXTURE_1_NAME + ".*"));
		window.textBox("nameTextBox").setText("updated subscriber");
		window.textBox("emailTextBox").setText("updated.subscriber@example.com");
		window.button(JButtonMatcher.withText("Update Selected")).click();
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list().contents())
						.anySatisfy(e -> assertThat(e).contains(SUBSCRIBER_FIXTURE_1_ID, "updated subscriber"))
						.noneMatch(e -> e.contains(SUBSCRIBER_FIXTURE_1_NAME)));
	}
}
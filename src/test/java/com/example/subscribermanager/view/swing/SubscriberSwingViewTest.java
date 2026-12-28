package com.example.subscribermanager.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.timeout;

import java.time.LocalDate;
import java.util.Arrays;

import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.fixture.JButtonFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.subscribermanager.controller.SubscriberController;
import com.example.subscribermanager.model.Subscriber;
import javax.swing.JTextField;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;

@RunWith(GUITestRunner.class)
public class SubscriberSwingViewTest extends AssertJSwingJUnitTestCase {
	private static final int TIMEOUT = 5000;

	private FrameFixture window;

	private SubscriberSwingView subscriberSwingView;

	@Mock
	private SubscriberController subscriberController;

	private AutoCloseable closeable;

	@Override
	protected void onSetUp() {
		closeable = MockitoAnnotations.openMocks(this);
		GuiActionRunner.execute(() -> {
			subscriberSwingView = new SubscriberSwingView();
			return subscriberSwingView;

		});
		GuiActionRunner.execute(() -> subscriberSwingView.setSubscriberController(subscriberController));

		window = new FrameFixture(robot(), subscriberSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() throws Exception {
		closeable.close();
	}

	@Test
	public void test() {
		// just to check the setup works
	}

	@Test
	public void testControlsInitialStates() {
		window.label(JLabelMatcher.withText("id"));
		window.textBox("idTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("name"));
		window.textBox("nameTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("email"));
		window.textBox("emailTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("subscriptionType"));
		window.textBox("subscriptionTypeTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("startDate"));
		window.textBox("startDateTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("endDate"));
		window.textBox("endDateTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("status"));
		window.textBox("statusTextBox").requireEnabled();

		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.button(JButtonMatcher.withText("Cancel")).requireDisabled();
		window.list("subscriberList");
		window.button(JButtonMatcher.withText("Update Selected")).requireDisabled();
		window.button(JButtonMatcher.withText("Delete Selected")).requireDisabled();
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	public void testWhenAllFieldsAreNonEmptyThenAddButtonShouldBeEnabled() {
		window.textBox("idTextBox").setText("1");
		window.textBox("nameTextBox").setText("test");
		window.textBox("emailTextBox").setText("test@example.com");
		window.textBox("subscriptionTypeTextBox").setText("monthly");
		window.textBox("startDateTextBox").setText("2026-12-15");
		window.textBox("endDateTextBox").setText("2027-12-15");
		window.textBox("statusTextBox").setText("active");
		window.button(JButtonMatcher.withText("Add")).requireEnabled();
	}

	@Test
	public void testChangedUpdateShouldEnableAddButtonWhenAllFieldsAreNonEmpty() {
		window.textBox("idTextBox").setText("1");
		window.textBox("nameTextBox").setText("test");
		window.textBox("emailTextBox").setText("test@example.com");
		window.textBox("subscriptionTypeTextBox").setText("monthly");
		window.textBox("startDateTextBox").setText("2026-12-15");
		window.textBox("endDateTextBox").setText("2027-12-15");
		window.textBox("statusTextBox").setText("active");
		JButtonFixture addButton = window.button(JButtonMatcher.withText("Add"));
		GuiActionRunner.execute(() -> addButton.target().setEnabled(false));
		addButton.requireDisabled();
		GuiActionRunner.execute(() -> {
			JTextField idTextField = (JTextField) window.textBox("idTextBox").target();
			AbstractDocument document = (AbstractDocument) idTextField.getDocument();
			for (DocumentListener listener : document.getDocumentListeners()) {
				if (listener.getClass().getName().startsWith(SubscriberSwingView.class.getName())) {
					listener.changedUpdate(null);
				}
			}
		});
		addButton.requireEnabled();
	}

	@Test
	public void testWhenAnyFieldIsBlankThenAddButtonShouldBeDisabled() {
		window.textBox("idTextBox").setText("1");
		window.textBox("nameTextBox").setText("test");
		window.textBox("emailTextBox").setText("test@example.com");
		window.textBox("subscriptionTypeTextBox").setText("monthly");
		window.textBox("startDateTextBox").setText("2026-12-15");
		window.textBox("endDateTextBox").setText("2027-12-15");
		window.textBox("statusTextBox").setText(" ");
		window.button(JButtonMatcher.withText("Add")).requireDisabled();

		window.textBox("idTextBox").setText(" ");
		window.textBox("nameTextBox").setText("test");
		window.textBox("emailTextBox").setText("test@example.com");
		window.textBox("subscriptionTypeTextBox").setText("monthly");
		window.textBox("startDateTextBox").setText("2026-12-15");
		window.textBox("endDateTextBox").setText("2027-12-15");
		window.textBox("statusTextBox").setText("active");
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
	}

	@Test
	public void testDeleteUpdateAndCancelButtonsShouldBeEnabledOnlyWhenASubscriberIsSelected() {
		GuiActionRunner.execute(() -> subscriberSwingView.getListSubscribersModel()
				.addElement(new Subscriber("1", "test", "test@example.com", "monthly", LocalDate.parse("2026-12-15"),
						LocalDate.parse("2027-12-15"), "active")));

		window.list("subscriberList").selectItem(0);

		JButtonFixture deleteButton = window.button(JButtonMatcher.withText("Delete Selected"));
		JButtonFixture updateButton = window.button(JButtonMatcher.withText("Update Selected"));
		JButtonFixture cancelButton = window.button(JButtonMatcher.withText("Cancel"));

		deleteButton.requireEnabled();
		updateButton.requireEnabled();
		cancelButton.requireEnabled();

		window.list("subscriberList").clearSelection();

		deleteButton.requireDisabled();
		updateButton.requireDisabled();
		cancelButton.requireDisabled();
	}

	@Test
	public void testSelectingSubscriberShouldPopulateFieldsAndDisableIdAndAddButton() {
		GuiActionRunner.execute(() -> subscriberSwingView.getListSubscribersModel()
				.addElement(new Subscriber("1", "test", "test@example.com", "monthly", LocalDate.parse("2026-12-15"),
						LocalDate.parse("2027-12-15"), "active")));

		window.list("subscriberList").selectItem(0);

		window.textBox("idTextBox").requireText("1");
		window.textBox("nameTextBox").requireText("test");
		window.textBox("emailTextBox").requireText("test@example.com");
		window.textBox("subscriptionTypeTextBox").requireText("monthly");
		window.textBox("startDateTextBox").requireText("2026-12-15");
		window.textBox("endDateTextBox").requireText("2027-12-15");
		window.textBox("statusTextBox").requireText("active");

		window.textBox("idTextBox").requireDisabled();
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.button(JButtonMatcher.withText("Update Selected")).requireEnabled();
		window.button(JButtonMatcher.withText("Delete Selected")).requireEnabled();
		window.button(JButtonMatcher.withText("Cancel")).requireEnabled();
	}

	@Test
	public void testCancelButtonShouldClearFieldsAndSelection() {
		GuiActionRunner.execute(() -> subscriberSwingView.getListSubscribersModel()
				.addElement(new Subscriber("1", "test", "test@example.com", "monthly", LocalDate.parse("2026-12-15"),
						LocalDate.parse("2027-12-15"), "active")));

		window.list("subscriberList").selectItem(0);
		window.button(JButtonMatcher.withText("Cancel")).click();

		window.textBox("idTextBox").requireText("");
		window.textBox("nameTextBox").requireText("");
		window.textBox("emailTextBox").requireText("");
		window.textBox("subscriptionTypeTextBox").requireText("");
		window.textBox("startDateTextBox").requireText("");
		window.textBox("endDateTextBox").requireText("");
		window.textBox("statusTextBox").requireText("");

		window.textBox("idTextBox").requireEnabled();
		window.list("subscriberList").requireNoSelection();
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.button(JButtonMatcher.withText("Update Selected")).requireDisabled();
		window.button(JButtonMatcher.withText("Delete Selected")).requireDisabled();
		window.button(JButtonMatcher.withText("Cancel")).requireDisabled();
	}

	@Test
	public void testShowAllSubscribersShouldAddSubscriberDescriptionsToTheList() {
		Subscriber subscriber1 = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		Subscriber subscriber2 = new Subscriber("2", "test2", "test2@example.com", "yearly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "inactive");

		subscriberSwingView.showAllSubscribers(Arrays.asList(subscriber1, subscriber2));
		assertThat(window.list("subscriberList").contents()).containsExactly(subscriber1.toString(),
				subscriber2.toString());
	}

	@Test
	public void testShowErrorShouldShowTheMessageInTheErrorLabel() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");

		subscriberSwingView.showError("error message", subscriber);

		window.label("errorMessageLabel").requireText("error message: " + subscriber);
	}

	@Test
	public void testSubscriberAddedShouldAddSubscriberToTheListAndResetErrorLabel() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");

		GuiActionRunner.execute(() -> subscriberSwingView.showError("error message", subscriber));
		subscriberSwingView.subscriberAdded(subscriber);

		assertThat(window.list("subscriberList").contents()).containsExactly(subscriber.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	public void testSubscriberRemovedShouldRemoveSubscriberFromTheListAndResetErrorLabel() {
		Subscriber subscriber1 = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		Subscriber subscriber2 = new Subscriber("2", "test2", "test2@example.com", "yearly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "inactive");

		GuiActionRunner.execute(() -> {
			subscriberSwingView.getListSubscribersModel().addElement(subscriber1);
			subscriberSwingView.getListSubscribersModel().addElement(subscriber2);
		});
		subscriberSwingView.showError("error message", subscriber1);
		subscriberSwingView.subscriberRemoved(new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active"));

		assertThat(window.list("subscriberList").contents()).containsExactly(subscriber2.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	public void testSubscriberUpdatedShouldReplaceSubscriberWithSameIdAndResetErrorLabel() {
		Subscriber subscriber1 = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		Subscriber subscriber2 = new Subscriber("2", "test2", "test2@example.com", "yearly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "inactive");
		Subscriber updatedSubscriber = new Subscriber("1", "updated", "updated@example.com", "yearly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "inactive");

		GuiActionRunner.execute(() -> {
			subscriberSwingView.getListSubscribersModel().addElement(subscriber1);
			subscriberSwingView.getListSubscribersModel().addElement(subscriber2);
		});
		subscriberSwingView.showError("error message", subscriber1);
		subscriberSwingView.subscriberUpdated(updatedSubscriber);

		assertThat(window.list("subscriberList").contents()).containsExactly(updatedSubscriber.toString(),
				subscriber2.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	public void testAddButtonShouldDelegateToSubscriberControllerNewSubscriber() {
		window.textBox("idTextBox").setText("1");
		window.textBox("nameTextBox").setText("test");
		window.textBox("emailTextBox").setText("test@example.com");
		window.textBox("subscriptionTypeTextBox").setText("monthly");
		window.textBox("startDateTextBox").setText("2026-12-15");
		window.textBox("endDateTextBox").setText("2027-12-15");
		window.textBox("statusTextBox").setText("active");

		window.button(JButtonMatcher.withText("Add")).click();

		verify(subscriberController, timeout(TIMEOUT)).newSubscriber(new Subscriber("1", "test", "test@example.com",
				"monthly", LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active"));
	}

	@Test
	public void testDeleteButtonShouldDelegateToSubscriberControllerDeleteSubscriber() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");

		GuiActionRunner.execute(() -> subscriberSwingView.getListSubscribersModel().addElement(subscriber));

		window.list("subscriberList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).click();

		verify(subscriberController, timeout(TIMEOUT)).deleteSubscriber(subscriber);
	}

	@Test
	public void testUpdateButtonShouldDelegateToSubscriberControllerUpdateSubscriber() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");

		GuiActionRunner.execute(() -> subscriberSwingView.getListSubscribersModel().addElement(subscriber));

		window.list("subscriberList").selectItem(0);

		window.textBox("nameTextBox").setText("updated");
		window.textBox("emailTextBox").setText("updated@example.com");
		window.textBox("subscriptionTypeTextBox").setText("yearly");
		window.textBox("statusTextBox").setText("inactive");

		window.button(JButtonMatcher.withText("Update Selected")).click();

		verify(subscriberController, timeout(TIMEOUT))
				.updateSubscriber(new Subscriber("1", "updated", "updated@example.com", "yearly",
						LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "inactive"));
	}

	@Test
	public void testWhenSubscriberIsSelectedAddShouldStayDisabledAndUpdateShouldRequireNonBlankFields() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");

		GuiActionRunner.execute(() -> subscriberSwingView.getListSubscribersModel().addElement(subscriber));

		window.list("subscriberList").selectItem(0);
		window.textBox("nameTextBox").setText("updated");

		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.button(JButtonMatcher.withText("Update Selected")).requireEnabled();

		window.textBox("nameTextBox").setText(" ");

		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.button(JButtonMatcher.withText("Update Selected")).requireDisabled();

		window.textBox("nameTextBox").setText("updated");

		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.button(JButtonMatcher.withText("Update Selected")).requireEnabled();
	}

	@Test
	public void testWhenEachFieldIsBlankThenAddButtonShouldBeDisabled() {
		String[] fieldNames = { "idTextBox", "nameTextBox", "emailTextBox", "subscriptionTypeTextBox",
				"startDateTextBox", "endDateTextBox", "statusTextBox" };
		String[] values = { "1", "test", "test@example.com", "monthly", "2026-12-15", "2027-12-15", "active" };

		for (int i = 0; i < fieldNames.length; i++) {
			for (int j = 0; j < fieldNames.length; j++) {
				window.textBox(fieldNames[j]).setText(values[j]);
			}

			window.textBox(fieldNames[i]).setText(" ");
			window.button(JButtonMatcher.withText("Add")).requireDisabled();
		}
	}

	@Test
	public void testSubscriberUpdatedWhenSubscriberNotFoundShouldLeaveListUnchangedAndResetErrorLabel() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		Subscriber nonExistentSubscriber = new Subscriber("2", "updated", "updated@example.com", "yearly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "inactive");

		GuiActionRunner.execute(() -> subscriberSwingView.getListSubscribersModel().addElement(subscriber));
		subscriberSwingView.showError("error message", subscriber);
		subscriberSwingView.subscriberUpdated(nonExistentSubscriber);

		assertThat(window.list("subscriberList").contents()).containsExactly(subscriber.toString());
		window.label("errorMessageLabel").requireText(" ");
	}
}
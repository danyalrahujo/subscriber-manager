package com.example.subscribermanager.controller;

import static java.util.Arrays.asList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.subscribermanager.model.Subscriber;
import com.example.subscribermanager.repository.SubscriberRepository;
import com.example.subscribermanager.view.SubscriberView;

public class SubscriberControllerTest {

	@Mock
	private SubscriberRepository subscriberRepository;

	@Mock
	private SubscriberView subscriberView;

	@InjectMocks
	private SubscriberController subscriberController;

	private AutoCloseable closeable;

	@Before
	public void setup() {
		closeable = MockitoAnnotations.openMocks(this);
	}

	@After
	public void releaseMocks() throws Exception {
		closeable.close();
	}

	@Test
	public void testAllSubscribers() {
		List<Subscriber> subscribers = asList(new Subscriber());

		when(subscriberRepository.findAll()).thenReturn(subscribers);

		subscriberController.allSubscribers();

		verify(subscriberView).showAllSubscribers(subscribers);
	}

	@Test
	public void testNewSubscriberWhenSubscriberDoesNotAlreadyExist() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "Premium", null, null, "ACTIVE");

		when(subscriberRepository.findById("1")).thenReturn(null);

		subscriberController.newSubscriber(subscriber);

		verify(subscriberRepository).save(subscriber);
		verify(subscriberView).subscriberAdded(subscriber);
	}

	@Test
	public void testNewSubscriberWhenSubscriberAlreadyExists() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "Premium", null, null, "ACTIVE");

		when(subscriberRepository.findById("1")).thenReturn(subscriber);

		subscriberController.newSubscriber(subscriber);

		verify(subscriberView).showError("Already existing subscriber with id 1", subscriber);
	}

	@Test
	public void testDeleteSubscriberWhenSubscriberExists() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "Premium", null, null, "ACTIVE");

		when(subscriberRepository.findById("1")).thenReturn(subscriber);

		subscriberController.deleteSubscriber(subscriber);

		verify(subscriberRepository).delete("1");
		verify(subscriberView).subscriberRemoved(subscriber);
	}

	@Test
	public void testUpdateSubscriberWhenSubscriberExists() {
		Subscriber subscriber = new Subscriber("1", "updatedName", "updated@example.com", "Premium", null, null,
				"ACTIVE");

		when(subscriberRepository.findById("1")).thenReturn(subscriber);

		subscriberController.updateSubscriber(subscriber);

		verify(subscriberRepository).update(subscriber);
		verify(subscriberView).subscriberUpdated(subscriber);
	}

	@Test
	public void testDeleteSubscriberWhenSubscriberDoesNotExist() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "Premium", null, null, "ACTIVE");

		when(subscriberRepository.findById("1")).thenReturn(null);

		subscriberController.deleteSubscriber(subscriber);

		verify(subscriberView).showError("No existing subscriber with id 1", subscriber);
	}

	@Test
	public void testUpdateSubscriberWhenSubscriberDoesNotExist() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "Premium", null, null, "ACTIVE");

		when(subscriberRepository.findById("1")).thenReturn(null);

		subscriberController.updateSubscriber(subscriber);

		verify(subscriberView).showError("No existing subscriber with id 1", subscriber);

		verify(subscriberRepository, never()).update(subscriber);
	}
}
package com.example.subscribermanager.controller.racecondition;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.subscribermanager.controller.SubscriberController;
import com.example.subscribermanager.model.Subscriber;
import com.example.subscribermanager.repository.SubscriberRepository;
import com.example.subscribermanager.view.SubscriberView;

public class SubscriberControllerRaceConditionTest {

	@Mock
	private SubscriberView subscriberView;

	@Mock
	private SubscriberRepository subscriberRepository;

	@InjectMocks
	private SubscriberController subscriberController;

	private AutoCloseable closeable;

	@Before
	public void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
	}

	@After
	public void tearDown() throws Exception {
		closeable.close();
	}

	@Test
	public void testConcurrentNewSubscriberWithSameIdShouldSaveOnlyOneSubscriber() {
		List<Subscriber> subscribers = new ArrayList<>();
		when(subscriberRepository.findById("1"))
				.thenAnswer(invocation -> subscribers.isEmpty() ? null : subscribers.get(0));
		doAnswer(invocation -> {
			subscribers.add(invocation.getArgument(0));
			return null;
		}).when(subscriberRepository).save(any(Subscriber.class));

		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");

		List<Thread> threads = new ArrayList<>();
		for (int i = 0; i < 10; i++) {
			Thread thread = new Thread(() -> subscriberController.newSubscriber(subscriber));
			threads.add(thread);
			thread.start();
		}

		await().atMost(5, TimeUnit.SECONDS).until(() -> threads.stream().noneMatch(Thread::isAlive));

		assertThat(subscribers).containsExactly(subscriber);
	}

	@Test
	public void testConcurrentDeleteSubscriberWithSameIdShouldDeleteOnlyOnce() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		List<Subscriber> subscribers = new ArrayList<>();
		subscribers.add(subscriber);

		when(subscriberRepository.findById("1"))
				.thenAnswer(invocation -> subscribers.isEmpty() ? null : subscribers.get(0));
		doAnswer(invocation -> {
			subscribers.removeIf(s -> s.getId().equals(invocation.getArgument(0)));
			return null;
		}).when(subscriberRepository).delete("1");

		List<Thread> threads = new ArrayList<>();
		for (int i = 0; i < 10; i++) {
			Thread thread = new Thread(() -> subscriberController.deleteSubscriber(subscriber));
			threads.add(thread);
			thread.start();
		}

		await().atMost(5, TimeUnit.SECONDS).until(() -> threads.stream().noneMatch(Thread::isAlive));

		assertThat(subscribers).isEmpty();
		verify(subscriberView, times(1)).subscriberRemoved(subscriber);
		verify(subscriberView, times(9)).showError("No existing subscriber with id 1", subscriber);
	}

	@Test
	public void testConcurrentUpdateSubscriberWithSameIdShouldLeaveOneUpdatedSubscriber() {
		Subscriber subscriber = new Subscriber("1", "test", "test@example.com", "monthly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "active");
		Subscriber updatedSubscriber = new Subscriber("1", "updated", "updated@example.com", "yearly",
				LocalDate.parse("2026-12-15"), LocalDate.parse("2027-12-15"), "inactive");
		List<Subscriber> subscribers = new ArrayList<>();
		subscribers.add(subscriber);

		when(subscriberRepository.findById("1"))
				.thenAnswer(invocation -> subscribers.isEmpty() ? null : subscribers.get(0));
		doAnswer(invocation -> {
			Subscriber toUpdate = invocation.getArgument(0);
			for (int i = 0; i < subscribers.size(); i++) {
				if (subscribers.get(i).getId().equals(toUpdate.getId())) {
					subscribers.set(i, toUpdate);
				}
			}
			return null;
		}).when(subscriberRepository).update(any(Subscriber.class));

		List<Thread> threads = new ArrayList<>();
		for (int i = 0; i < 10; i++) {
			Thread thread = new Thread(() -> subscriberController.updateSubscriber(updatedSubscriber));
			threads.add(thread);
			thread.start();
		}

		await().atMost(5, TimeUnit.SECONDS).until(() -> threads.stream().noneMatch(Thread::isAlive));

		assertThat(subscribers).containsExactly(updatedSubscriber);
		verify(subscriberView, times(10)).subscriberUpdated(updatedSubscriber);
	}
}
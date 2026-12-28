package com.example.subscribermanager.app.swing;

import java.awt.EventQueue;
import java.util.concurrent.Callable;

import com.example.subscribermanager.controller.SubscriberController;
import com.example.subscribermanager.repository.mongo.SubscriberMongoRepository;
import com.example.subscribermanager.view.swing.SubscriberSwingView;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(mixinStandardHelpOptions = true)
public class SubscriberSwingApp implements Callable<Void> {

	@Option(names = { "--mongo-host" }, description = "MongoDB host address")
	private String mongoHost = "localhost";

	@Option(names = { "--mongo-port" }, description = "MongoDB host port")
	private int mongoPort = 27017;

	@Option(names = { "--db-name" }, description = "Database name")
	private String databaseName = "subscriber_manager";

	@Option(names = { "--db-collection" }, description = "Collection name")
	private String collectionName = "subscriber";

	public static void main(String[] args) {
		new CommandLine(new SubscriberSwingApp()).execute(args);
	}

	@Override
	public Void call() throws Exception {
		EventQueue.invokeLater(() -> {
			try {
				SubscriberMongoRepository subscriberRepository = new SubscriberMongoRepository(
						new MongoClient(new ServerAddress(mongoHost, mongoPort)), databaseName, collectionName);
				SubscriberSwingView subscriberView = new SubscriberSwingView();
				SubscriberController subscriberController = new SubscriberController(subscriberView,
						subscriberRepository);
				subscriberView.setSubscriberController(subscriberController);
				subscriberView.setVisible(true);
				subscriberController.allSubscribers();
			} catch (Exception e) {
				throw new IllegalStateException("Failed to start Subscriber Manager", e);
			}
		});
		return null;
	}
}
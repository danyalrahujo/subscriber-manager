package com.example.subscribermanager.app.swing;

import java.awt.EventQueue;

import com.example.subscribermanager.controller.SubscriberController;
import com.example.subscribermanager.repository.mongo.SubscriberMongoRepository;
import com.example.subscribermanager.view.swing.SubscriberSwingView;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

public class SubscriberSwingApp {

	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				String mongoHost = "localhost";
				int mongoPort = 27017;
				if (args.length > 0)
					mongoHost = args[0];
				if (args.length > 1)
					mongoPort = Integer.parseInt(args[1]);
				SubscriberMongoRepository subscriberRepository = new SubscriberMongoRepository(
						new MongoClient(new ServerAddress(mongoHost, mongoPort)), "subscriber_manager", "subscriber");
				SubscriberSwingView subscriberView = new SubscriberSwingView();
				SubscriberController subscriberController = new SubscriberController(subscriberView,
						subscriberRepository);
				subscriberView.setSubscriberController(subscriberController);
				subscriberView.setVisible(true);
				subscriberController.allSubscribers();
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}
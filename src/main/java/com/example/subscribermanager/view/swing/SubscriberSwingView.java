package com.example.subscribermanager.view.swing;

import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.example.subscribermanager.controller.SubscriberController;
import com.example.subscribermanager.model.Subscriber;
import com.example.subscribermanager.view.SubscriberView;

public class SubscriberSwingView extends JFrame implements SubscriberView {

	private static final long serialVersionUID = 1L;

	private JTextField txtId;
	private JTextField txtName;
	private JTextField txtEmail;
	private JTextField txtSubscriptionType;
	private JTextField txtStartDate;
	private JTextField txtEndDate;
	private JTextField txtStatus;

	private JButton btnAdd;
	private JButton btnCancel;
	private JButton btnUpdateSelected;
	private JButton btnDeleteSelected;

	private JLabel lblErrorMessage;

	private JList<Subscriber> listSubscribers;
	private DefaultListModel<Subscriber> listSubscribersModel;
	private transient SubscriberController subscriberController;

	DefaultListModel<Subscriber> getListSubscribersModel() {
		return listSubscribersModel;
	}

	public void setSubscriberController(SubscriberController subscriberController) {
		this.subscriberController = subscriberController;
	}

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					SubscriberSwingView frame = new SubscriberSwingView();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public SubscriberSwingView() {
		setTitle("Subscriber View");
		setMinimumSize(new Dimension(900, 650));
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 900, 650);

		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[] { 45, 0, 770, 0 };
		gridBagLayout.rowHeights = new int[] { 0, 0, 0, 0, 0, 0, 0, 0, 173, 0, 23, 0 };
		gridBagLayout.columnWeights = new double[] { 0.0, 0.0, 1.0, Double.MIN_VALUE };
		gridBagLayout.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0,
				Double.MIN_VALUE };
		getContentPane().setLayout(gridBagLayout);

		JLabel lblId = new JLabel("id");
		GridBagConstraints gbcLblId = new GridBagConstraints();
		gbcLblId.anchor = GridBagConstraints.EAST;
		gbcLblId.insets = new Insets(0, 0, 5, 5);
		gbcLblId.gridx = 1;
		gbcLblId.gridy = 0;
		getContentPane().add(lblId, gbcLblId);

		txtId = new JTextField();
		txtId.setName("idTextBox");
		GridBagConstraints gbcTxtId = new GridBagConstraints();
		gbcTxtId.insets = new Insets(0, 0, 5, 5);
		gbcTxtId.fill = GridBagConstraints.HORIZONTAL;
		gbcTxtId.gridx = 2;
		gbcTxtId.gridy = 0;
		getContentPane().add(txtId, gbcTxtId);
		txtId.setColumns(10);

		JLabel lblName = new JLabel("name");
		GridBagConstraints gbcLblName = new GridBagConstraints();
		gbcLblName.anchor = GridBagConstraints.EAST;
		gbcLblName.insets = new Insets(0, 0, 5, 5);
		gbcLblName.gridx = 1;
		gbcLblName.gridy = 1;
		getContentPane().add(lblName, gbcLblName);

		txtName = new JTextField();
		txtName.setName("nameTextBox");
		GridBagConstraints gbcTxtName = new GridBagConstraints();
		gbcTxtName.insets = new Insets(0, 0, 5, 5);
		gbcTxtName.fill = GridBagConstraints.HORIZONTAL;
		gbcTxtName.gridx = 2;
		gbcTxtName.gridy = 1;
		getContentPane().add(txtName, gbcTxtName);
		txtName.setColumns(10);

		JLabel lblEmail = new JLabel("email");
		GridBagConstraints gbcLblEmail = new GridBagConstraints();
		gbcLblEmail.anchor = GridBagConstraints.EAST;
		gbcLblEmail.insets = new Insets(0, 0, 5, 5);
		gbcLblEmail.gridx = 1;
		gbcLblEmail.gridy = 2;
		getContentPane().add(lblEmail, gbcLblEmail);

		txtEmail = new JTextField();
		txtEmail.setName("emailTextBox");
		GridBagConstraints gbcTxtEmail = new GridBagConstraints();
		gbcTxtEmail.insets = new Insets(0, 0, 5, 5);
		gbcTxtEmail.fill = GridBagConstraints.HORIZONTAL;
		gbcTxtEmail.gridx = 2;
		gbcTxtEmail.gridy = 2;
		getContentPane().add(txtEmail, gbcTxtEmail);
		txtEmail.setColumns(10);

		JLabel lblSubscriptionType = new JLabel("subscriptionType");
		GridBagConstraints gbcLblSubscriptionType = new GridBagConstraints();
		gbcLblSubscriptionType.anchor = GridBagConstraints.EAST;
		gbcLblSubscriptionType.insets = new Insets(0, 0, 5, 5);
		gbcLblSubscriptionType.gridx = 1;
		gbcLblSubscriptionType.gridy = 3;
		getContentPane().add(lblSubscriptionType, gbcLblSubscriptionType);

		txtSubscriptionType = new JTextField();
		txtSubscriptionType.setName("subscriptionTypeTextBox");
		GridBagConstraints gbcTxtSubscriptionType = new GridBagConstraints();
		gbcTxtSubscriptionType.insets = new Insets(0, 0, 5, 5);
		gbcTxtSubscriptionType.fill = GridBagConstraints.HORIZONTAL;
		gbcTxtSubscriptionType.gridx = 2;
		gbcTxtSubscriptionType.gridy = 3;
		getContentPane().add(txtSubscriptionType, gbcTxtSubscriptionType);
		txtSubscriptionType.setColumns(10);

		JLabel lblStartDate = new JLabel("startDate");
		GridBagConstraints gbcLblStartDate = new GridBagConstraints();
		gbcLblStartDate.anchor = GridBagConstraints.EAST;
		gbcLblStartDate.insets = new Insets(0, 0, 5, 5);
		gbcLblStartDate.gridx = 1;
		gbcLblStartDate.gridy = 4;
		getContentPane().add(lblStartDate, gbcLblStartDate);

		txtStartDate = new JTextField();
		txtStartDate.setName("startDateTextBox");
		GridBagConstraints gbcTxtStartDate = new GridBagConstraints();
		gbcTxtStartDate.insets = new Insets(0, 0, 5, 5);
		gbcTxtStartDate.fill = GridBagConstraints.HORIZONTAL;
		gbcTxtStartDate.gridx = 2;
		gbcTxtStartDate.gridy = 4;
		getContentPane().add(txtStartDate, gbcTxtStartDate);
		txtStartDate.setColumns(10);

		JLabel lblEndDate = new JLabel("endDate");
		GridBagConstraints gbcLblEndDate = new GridBagConstraints();
		gbcLblEndDate.anchor = GridBagConstraints.EAST;
		gbcLblEndDate.insets = new Insets(0, 0, 5, 5);
		gbcLblEndDate.gridx = 1;
		gbcLblEndDate.gridy = 5;
		getContentPane().add(lblEndDate, gbcLblEndDate);

		txtEndDate = new JTextField();
		txtEndDate.setName("endDateTextBox");
		GridBagConstraints gbcTxtEndDate = new GridBagConstraints();
		gbcTxtEndDate.insets = new Insets(0, 0, 5, 5);
		gbcTxtEndDate.fill = GridBagConstraints.HORIZONTAL;
		gbcTxtEndDate.gridx = 2;
		gbcTxtEndDate.gridy = 5;
		getContentPane().add(txtEndDate, gbcTxtEndDate);
		txtEndDate.setColumns(10);

		JLabel lblStatus = new JLabel("status");
		GridBagConstraints gbcLblStatus = new GridBagConstraints();
		gbcLblStatus.anchor = GridBagConstraints.EAST;
		gbcLblStatus.insets = new Insets(0, 0, 5, 5);
		gbcLblStatus.gridx = 1;
		gbcLblStatus.gridy = 6;
		getContentPane().add(lblStatus, gbcLblStatus);

		txtStatus = new JTextField();
		txtStatus.setName("statusTextBox");
		GridBagConstraints gbcTxtStatus = new GridBagConstraints();
		gbcTxtStatus.insets = new Insets(0, 0, 5, 5);
		gbcTxtStatus.fill = GridBagConstraints.HORIZONTAL;
		gbcTxtStatus.gridx = 2;
		gbcTxtStatus.gridy = 6;
		getContentPane().add(txtStatus, gbcTxtStatus);
		txtStatus.setColumns(10);

		btnCancel = new JButton("Cancel");
		btnCancel.setEnabled(false);
		btnCancel.setName("btnCancel");
		GridBagConstraints gbcBtnCancel = new GridBagConstraints();
		gbcBtnCancel.insets = new Insets(0, 0, 5, 5);
		gbcBtnCancel.gridx = 1;
		gbcBtnCancel.gridy = 7;
		getContentPane().add(btnCancel, gbcBtnCancel);

		btnAdd = new JButton("Add");
		btnAdd.setEnabled(false);
		btnAdd.setName("btnAdd");
		GridBagConstraints gbcBtnAdd = new GridBagConstraints();
		gbcBtnAdd.insets = new Insets(0, 0, 5, 5);
		gbcBtnAdd.gridx = 2;
		gbcBtnAdd.gridy = 7;
		getContentPane().add(btnAdd, gbcBtnAdd);

		JScrollPane scrollPane = new JScrollPane();
		GridBagConstraints gbcScrollPane = new GridBagConstraints();
		gbcScrollPane.insets = new Insets(0, 0, 5, 5);
		gbcScrollPane.fill = GridBagConstraints.BOTH;
		gbcScrollPane.gridwidth = 3;
		gbcScrollPane.gridx = 0;
		gbcScrollPane.gridy = 8;
		getContentPane().add(scrollPane, gbcScrollPane);

		listSubscribersModel = new DefaultListModel<>();
		listSubscribers = new JList<>(listSubscribersModel);
		listSubscribers.setName("subscriberList");
		listSubscribers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		scrollPane.setViewportView(listSubscribers);

		btnUpdateSelected = new JButton("Update Selected");
		btnUpdateSelected.setName("btnUpdateSelected");
		btnUpdateSelected.setEnabled(false);
		GridBagConstraints gbcBtnUpdateSelected = new GridBagConstraints();
		gbcBtnUpdateSelected.insets = new Insets(0, 0, 5, 5);
		gbcBtnUpdateSelected.gridx = 1;
		gbcBtnUpdateSelected.gridy = 9;
		getContentPane().add(btnUpdateSelected, gbcBtnUpdateSelected);

		btnDeleteSelected = new JButton("Delete Selected");
		btnDeleteSelected.setName("btnDeleteSelected");
		btnDeleteSelected.setEnabled(false);
		GridBagConstraints gbcBtnDeleteSelected = new GridBagConstraints();
		gbcBtnDeleteSelected.insets = new Insets(0, 0, 5, 5);
		gbcBtnDeleteSelected.gridx = 2;
		gbcBtnDeleteSelected.gridy = 9;
		getContentPane().add(btnDeleteSelected, gbcBtnDeleteSelected);

		lblErrorMessage = new JLabel(" ");
		lblErrorMessage.setName("errorMessageLabel");
		GridBagConstraints gbcLblErrorMessage = new GridBagConstraints();
		gbcLblErrorMessage.gridwidth = 3;
		gbcLblErrorMessage.insets = new Insets(0, 0, 0, 5);
		gbcLblErrorMessage.gridx = 0;
		gbcLblErrorMessage.gridy = 10;
		getContentPane().add(lblErrorMessage, gbcLblErrorMessage);

		DocumentListener btnAddEnabler = new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				updateButtons();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				updateButtons();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				updateButtons();
			}

			private void updateButtons() {
				boolean allFieldsNonBlank = !txtId.getText().trim().isEmpty() && !txtName.getText().trim().isEmpty()
						&& !txtEmail.getText().trim().isEmpty() && !txtSubscriptionType.getText().trim().isEmpty()
						&& !txtStartDate.getText().trim().isEmpty() && !txtEndDate.getText().trim().isEmpty()
						&& !txtStatus.getText().trim().isEmpty();

				boolean isSubscriberSelected = listSubscribers.getSelectedIndex() != -1;

				btnAdd.setEnabled(allFieldsNonBlank && !isSubscriberSelected);
				btnUpdateSelected.setEnabled(allFieldsNonBlank && isSubscriberSelected);
			}
		};

		txtId.getDocument().addDocumentListener(btnAddEnabler);
		txtName.getDocument().addDocumentListener(btnAddEnabler);
		txtEmail.getDocument().addDocumentListener(btnAddEnabler);
		txtSubscriptionType.getDocument().addDocumentListener(btnAddEnabler);
		txtStartDate.getDocument().addDocumentListener(btnAddEnabler);
		txtEndDate.getDocument().addDocumentListener(btnAddEnabler);
		txtStatus.getDocument().addDocumentListener(btnAddEnabler);

		txtStatus.getDocument().addDocumentListener(btnAddEnabler);

		listSubscribers.addListSelectionListener(e -> {
			boolean isSubscriberSelected = listSubscribers.getSelectedIndex() != -1;
			btnDeleteSelected.setEnabled(isSubscriberSelected);
			btnUpdateSelected.setEnabled(isSubscriberSelected);
			btnCancel.setEnabled(isSubscriberSelected);

			if (isSubscriberSelected) {
				Subscriber selectedSubscriber = listSubscribers.getSelectedValue();
				txtId.setText(selectedSubscriber.getId());
				txtName.setText(selectedSubscriber.getName());
				txtEmail.setText(selectedSubscriber.getEmail());
				txtSubscriptionType.setText(selectedSubscriber.getSubscriptionType());
				txtStartDate.setText(selectedSubscriber.getStartDate().toString());
				txtEndDate.setText(selectedSubscriber.getEndDate().toString());
				txtStatus.setText(selectedSubscriber.getStatus());

				txtId.setEnabled(false);
				btnAdd.setEnabled(false);
			} else {
				txtId.setEnabled(true);
			}
		});

		btnCancel.addActionListener(e -> {
			txtId.setText("");
			txtName.setText("");
			txtEmail.setText("");
			txtSubscriptionType.setText("");
			txtStartDate.setText("");
			txtEndDate.setText("");
			txtStatus.setText("");

			listSubscribers.clearSelection();

			txtId.setEnabled(true);
			btnAdd.setEnabled(false);
			btnUpdateSelected.setEnabled(false);
			btnDeleteSelected.setEnabled(false);
			btnCancel.setEnabled(false);
		});

		btnAdd.addActionListener(e -> {
			Subscriber subscriber = new Subscriber(txtId.getText(), txtName.getText(), txtEmail.getText(),
					txtSubscriptionType.getText(), LocalDate.parse(txtStartDate.getText()),
					LocalDate.parse(txtEndDate.getText()), txtStatus.getText());
			new Thread(() -> subscriberController.newSubscriber(subscriber)).start();
		});

		btnDeleteSelected.addActionListener(e -> {
			Subscriber selectedSubscriber = listSubscribers.getSelectedValue();
			new Thread(() -> subscriberController.deleteSubscriber(selectedSubscriber)).start();
		});

		btnUpdateSelected.addActionListener(e -> {
			Subscriber subscriber = new Subscriber(txtId.getText(), txtName.getText(), txtEmail.getText(),
					txtSubscriptionType.getText(), LocalDate.parse(txtStartDate.getText()),
					LocalDate.parse(txtEndDate.getText()), txtStatus.getText());
			new Thread(() -> subscriberController.updateSubscriber(subscriber)).start();
		});
	}

	@Override
	public void showAllSubscribers(List<Subscriber> subscribers) {
		SwingUtilities.invokeLater(() -> subscribers.forEach(listSubscribersModel::addElement));
	}

	@Override
	public void showError(String message, Subscriber subscriber) {
		SwingUtilities.invokeLater(() -> lblErrorMessage.setText(message + ": " + subscriber));
	}

	@Override
	public void subscriberAdded(Subscriber subscriber) {
		SwingUtilities.invokeLater(() -> {
			listSubscribersModel.addElement(subscriber);
			lblErrorMessage.setText(" ");
		});
	}

	@Override
	public void subscriberRemoved(Subscriber subscriber) {
		SwingUtilities.invokeLater(() -> {
			listSubscribersModel.removeElement(subscriber);
			lblErrorMessage.setText(" ");
		});
	}

	@Override
	public void subscriberUpdated(Subscriber subscriber) {
		SwingUtilities.invokeLater(() -> {
			for (int i = 0; i < listSubscribersModel.size(); i++) {
				if (listSubscribersModel.getElementAt(i).getId().equals(subscriber.getId())) {
					listSubscribersModel.setElementAt(subscriber, i);
					break;
				}
			}
			lblErrorMessage.setText(" ");
		});
	}
}
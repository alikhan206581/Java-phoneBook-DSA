package javaapplication22;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PhoneBook extends JFrame {

    private JTextField nameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField addressField;
    private JTextField searchField;

    private JTable contactTable;
    private DefaultTableModel tableModel;

    private final ArrayList<Contact> contacts = new ArrayList<>();
    private static final int MAX_CONTACTS = 1000;

    public PhoneBook() {

        setTitle("Phone Book Management System");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        createHeadingPanel();
        createInputPanel();
        createTablePanel();

        setVisible(true);
    }

    private void createHeadingPanel() {

        JPanel headingPanel = new JPanel(new BorderLayout());
        headingPanel.setBackground(new Color(45, 62, 80));
        headingPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel heading = new JLabel("PHONE BOOK MANAGEMENT SYSTEM");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setHorizontalAlignment(SwingConstants.CENTER);

        headingPanel.add(heading, BorderLayout.CENTER);
        add(headingPanel, BorderLayout.NORTH);
    }

    private void createInputPanel() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Contact Information"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(20);
        phoneField = new JTextField(20);
        emailField = new JTextField(20);
        addressField = new JTextField(20);

        addFormField(formPanel, gbc, "Name:", nameField, 0);
        addFormField(formPanel, gbc, "Phone Number:", phoneField, 1);
        addFormField(formPanel, gbc, "Email:", emailField, 2);
        addFormField(formPanel, gbc, "Address:", addressField, 3);

        JPanel buttonPanel = new JPanel(new GridLayout(5, 1, 8, 8));

        JButton addButton = createButton("Add Contact");
        JButton deleteButton = createButton("Delete Contact");
        JButton clearButton = createButton("Clear Fields");
        JButton viewButton = createButton("View All");
        JButton exitButton = createButton("Exit");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(exitButton);

        addButton.addActionListener(e -> addContact());
        deleteButton.addActionListener(e -> deleteContact());
        clearButton.addActionListener(e -> clearFields());
        viewButton.addActionListener(e -> displayAllContacts());
        exitButton.addActionListener(e -> System.exit(0));

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.EAST);

        add(mainPanel, BorderLayout.WEST);
    }

    private void addFormField(
            JPanel panel,
            GridBagConstraints gbc,
            String labelText,
            JTextField field,
            int row) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 14));

        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        panel.add(field, gbc);
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void createTablePanel() {

        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 15));

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));

        searchField = new JTextField();

        JButton searchButton = createButton("Search");
        JButton resetButton = createButton("Reset");

        JPanel searchButtons = new JPanel(new GridLayout(1, 2, 5, 5));
        searchButtons.add(searchButton);
        searchButtons.add(resetButton);

        searchPanel.add(new JLabel("Search Name or Phone:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        String[] columns = {
            "No.",
            "Name",
            "Phone Number",
            "Email",
            "Address"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        contactTable = new JTable(tableModel);
        contactTable.setRowHeight(25);
        contactTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        contactTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(contactTable);

        JLabel capacityLabel = new JLabel(
                "Maximum capacity: 1000 contacts"
        );

        searchButton.addActionListener(e -> searchContact());
        resetButton.addActionListener(e -> {
            searchField.setText("");
            displayAllContacts();
        });

        searchField.addActionListener(e -> searchContact());

        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        tablePanel.add(capacityLabel, BorderLayout.SOUTH);

        add(tablePanel, BorderLayout.CENTER);
    }

    private void addContact() {

        if (contacts.size() >= MAX_CONTACTS) {
            showError("Phone Book is full. Maximum 1000 contacts are allowed.");
            return;
        }

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();

        if (!isValidName(name)) {
            showError(
                    "Name requirements:\n"
                    + "- Maximum 30 characters\n"
                    + "- Letters and spaces are allowed\n"
                    + "- Maximum 3 digits are allowed"
            );
            return;
        }

        if (!isValidPhone(phone)) {
            showError(
                    "Phone number must contain 2 to 13 digits.\n"
                    + "The + sign is allowed only at the beginning."
            );
            return;
        }

        if (phoneAlreadyExists(phone)) {
            showError("This phone number already exists.");
            return;
        }

        if (!isValidEmail(email)) {
            showError(
                    "Email must be valid and contain maximum 25 characters."
            );
            return;
        }

        if (!isValidAddress(address)) {
            showError(
                    "Address cannot be empty and must contain maximum 60 characters."
            );
            return;
        }

        Contact contact = new Contact(
                name,
                phone,
                email,
                address
        );

        contacts.add(contact);

        displayAllContacts();
        clearFields();

        JOptionPane.showMessageDialog(
                this,
                "Contact added successfully.\n"
                + "Total contacts: " + contacts.size(),
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void deleteContact() {

        int selectedRow = contactTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Select a contact from the table first.");
            return;
        }

        String selectedPhone = tableModel
                .getValueAt(selectedRow, 2)
                .toString();

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this contact?",
                "Delete Contact",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            contacts.removeIf(
                    contact -> contact.getPhone().equals(selectedPhone)
            );

            displayAllContacts();

            JOptionPane.showMessageDialog(
                    this,
                    "Contact deleted successfully.",
                    "Deleted",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void searchContact() {

        String searchText = searchField
                .getText()
                .trim()
                .toLowerCase();

        if (searchText.isEmpty()) {
            showError("Enter a name or phone number to search.");
            return;
        }

        tableModel.setRowCount(0);

        int number = 1;

        for (Contact contact : contacts) {

            boolean nameMatches = contact
                    .getName()
                    .toLowerCase()
                    .contains(searchText);

            boolean phoneMatches = contact
                    .getPhone()
                    .contains(searchText);

            if (nameMatches || phoneMatches) {

                tableModel.addRow(new Object[]{
                    number,
                    contact.getName(),
                    contact.getPhone(),
                    contact.getEmail(),
                    contact.getAddress()
                });

                number++;
            }
        }

        if (tableModel.getRowCount() == 0) {
            showError("No contact found.");
        }
    }

    private void displayAllContacts() {

        tableModel.setRowCount(0);

        for (int i = 0; i < contacts.size(); i++) {

            Contact contact = contacts.get(i);

            tableModel.addRow(new Object[]{
                i + 1,
                contact.getName(),
                contact.getPhone(),
                contact.getEmail(),
                contact.getAddress()
            });
        }
    }

    private boolean isValidName(String name) {

        if (name.isEmpty() || name.length() > 30) {
            return false;
        }

        int digitCount = 0;

        for (int i = 0; i < name.length(); i++) {

            char character = name.charAt(i);

            if (Character.isDigit(character)) {
                digitCount++;
            } else if (!Character.isLetter(character)
                    && !Character.isWhitespace(character)) {
                return false;
            }
        }

        return digitCount <= 3;
    }

    private boolean isValidPhone(String phone) {
        return phone.matches("^\\+?\\d{2,13}$");
    }

    private boolean isValidEmail(String email) {

        if (email.isEmpty() || email.length() > 25) {
            return false;
        }

        return email.matches(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        );
    }

    private boolean isValidAddress(String address) {
        return !address.isEmpty() && address.length() <= 60;
    }

    private boolean phoneAlreadyExists(String phone) {

        for (Contact contact : contacts) {

            if (contact.getPhone().equals(phone)) {
                return true;
            }
        }

        return false;
    }

    private void clearFields() {

        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");

        nameField.requestFocus();
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Input Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new PhoneBook());
    }
}

class Contact {

    private final String name;
    private final String phone;
    private final String email;
    private final String address;

    public Contact(
            String name,
            String phone,
            String email,
            String address) {

        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }
}
package pawpal;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Enumeration;

/**
 * The graphical user interface of PawPal (Java Swing).
 *
 * User-centred choices:
 *   - three tabs that follow the real tasks: Owners & Pets, Sessions, Bookings
 *   - large, readable font and plain labels next to every field
 *   - every refused action shows the reason in plain words in the status bar
 *   - availability is written in words ("Full", "Available (2 of 3 free)"), not shown by colour alone
 *   - drop-down lists instead of typed IDs, so users cannot pick something that does not exist
 *
 * The GUI never changes the data directly: it only calls the BookingService FACADE.
 */
public class PawPalApp extends JFrame {

    private final BookingService service = new BookingService();
    private final PawPalCenter center = PawPalCenter.instance();   // SINGLETON

    // Owners & Pets tab
    private final JTextField ownerNameField = new JTextField(14);
    private final JTextField ownerPhoneField = new JTextField(10);
    private final JComboBox<Owner> petOwnerBox = new JComboBox<>();
    private final JTextField petNameField = new JTextField(10);
    private final JComboBox<String> speciesBox = new JComboBox<>(new String[]{"Dog", "Cat"});
    private final DefaultListModel<String> petListModel = new DefaultListModel<>();
    private final JComboBox<Pet> vaccPetBox = new JComboBox<>();
    private final JTextField vaccDateField = new JTextField(LocalDate.now().plusYears(1).toString(), 10);

    // Sessions tab
    private final JTextField sessionDateField = new JTextField(LocalDate.now().plusDays(2).toString(), 10);
    private final JComboBox<String> periodBox = new JComboBox<>(new String[]{"Morning", "Afternoon"});
    private final JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
    private final DefaultListModel<String> sessionListModel = new DefaultListModel<>();

    // Bookings tab
    private final JComboBox<Owner> bookOwnerBox = new JComboBox<>();
    private final JComboBox<Pet> bookPetBox = new JComboBox<>();
    private final JComboBox<DaycareSession> bookSessionBox = new JComboBox<>();
    private final JLabel availabilityLabel = new JLabel(" ");
    private final DefaultListModel<Booking> bookingListModel = new DefaultListModel<>();
    private final JList<Booking> bookingList = new JList<>(bookingListModel);
    private final DefaultListModel<String> notificationModel = new DefaultListModel<>();

    private final JLabel statusBar = new JLabel(" Welcome to PawPal.");

    public PawPalApp() {
        super(PawPalCenter.instance().getName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Owners & Pets", ownersTab());
        tabs.addTab("Sessions", sessionsTab());
        tabs.addTab("Bookings", bookingsTab());
        tabs.addChangeListener(e -> refreshAll());

        statusBar.setBorder(new EmptyBorder(8, 10, 8, 10));
        statusBar.setOpaque(true);

        add(tabs, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        petOwnerBox.addActionListener(e -> refreshPets());
        bookOwnerBox.addActionListener(e -> refreshBookingTab());
        bookSessionBox.addActionListener(e -> refreshAvailability());
        refreshAll();
    }

    // ------------------------------------------------------------ tabs

    private JPanel ownersTab() {
        JPanel register = row("1. Register a new owner",
                new JLabel("Name:"), ownerNameField, new JLabel("Phone:"), ownerPhoneField,
                button("Register owner", () -> {
                    Owner o = service.registerOwner(ownerNameField.getText(), ownerPhoneField.getText());
                    ownerNameField.setText(""); ownerPhoneField.setText("");
                    refreshAll();
                    petOwnerBox.setSelectedItem(o);
                    ok("Registered " + o + ".");
                }));

        JPanel addPet = row("2. Add a pet to an owner",
                new JLabel("Owner:"), petOwnerBox, new JLabel("Pet name:"), petNameField,
                new JLabel("Species:"), speciesBox,
                button("Add pet", () -> {
                    Pet p = service.addPet((Owner) petOwnerBox.getSelectedItem(), petNameField.getText(),
                            (String) speciesBox.getSelectedItem());
                    petNameField.setText("");
                    refreshAll();
                    ok("Added " + p + ". Grooming offered: " + service.groomingFor(p).getDescription() + ".");
                }));

        JPanel vacc = row("3. Record a vaccination (staff)",
                new JLabel("Pet:"), vaccPetBox, new JLabel("Valid until (YYYY-MM-DD):"), vaccDateField,
                button("Save vaccination", () -> {
                    Pet p = (Pet) vaccPetBox.getSelectedItem();
                    service.recordVaccination(p, parseDate(vaccDateField.getText()));
                    refreshAll();
                    ok("Vaccination for " + p.getName() + " valid until " + p.getVaccinationExpiry() + ".");
                }));

        JList<String> petList = new JList<>(petListModel);
        JScrollPane pets = new JScrollPane(petList);
        pets.setBorder(new TitledBorder("Pets of the selected owner"));

        JPanel top = new JPanel(new GridLayout(3, 1, 0, 6));
        top.add(register); top.add(addPet); top.add(vacc);
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(top, BorderLayout.NORTH);
        panel.add(pets, BorderLayout.CENTER);
        return panel;
    }

    private JPanel sessionsTab() {
        JPanel create = row("Create a daycare session (staff)",
                new JLabel("Date (YYYY-MM-DD):"), sessionDateField, new JLabel("Period:"), periodBox,
                new JLabel("Places:"), capacitySpinner,
                button("Create session", () -> {
                    DaycareSession s = service.createSession(parseDate(sessionDateField.getText()),
                            (String) periodBox.getSelectedItem(), (Integer) capacitySpinner.getValue());
                    refreshAll();
                    ok("Created " + s + " with " + s.getCapacity() + " places.");
                }));

        JScrollPane list = new JScrollPane(new JList<>(sessionListModel));
        list.setBorder(new TitledBorder("All sessions and their availability"));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(create, BorderLayout.NORTH);
        panel.add(list, BorderLayout.CENTER);
        return panel;
    }

    private JPanel bookingsTab() {
        JPanel choose = row("Book a daycare place",
                new JLabel("Owner:"), bookOwnerBox, new JLabel("Pet:"), bookPetBox,
                new JLabel("Session:"), bookSessionBox);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(availabilityLabel);
        actions.add(button("Book", () -> {
            Booking b = service.bookSession((Owner) bookOwnerBox.getSelectedItem(),
                    (Pet) bookPetBox.getSelectedItem(), (DaycareSession) bookSessionBox.getSelectedItem());
            refreshAll();
            ok("Booked: " + b + ".");
        }));
        actions.add(button("Notify me when a place is free", () -> {
            DaycareSession s = (DaycareSession) bookSessionBox.getSelectedItem();
            service.watchSession((Owner) bookOwnerBox.getSelectedItem(), s);
            ok("You will be notified when a place is free in " + s + ".");
        }));
        actions.add(button("Cancel selected booking", () -> {
            Booking b = bookingList.getSelectedValue();
            if (b == null) throw new IllegalArgumentException("Please select a booking in the list first.");
            int answer = JOptionPane.showConfirmDialog(this, "Cancel " + b + "?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return;
            service.cancelBooking((Owner) bookOwnerBox.getSelectedItem(), b);
            refreshAll();
            ok("Cancelled. The place is now free and watching owners were notified.");
        }));

        JScrollPane bookings = new JScrollPane(bookingList);
        bookings.setBorder(new TitledBorder("This owner's bookings"));
        JScrollPane notes = new JScrollPane(new JList<>(notificationModel));
        notes.setBorder(new TitledBorder("This owner's notifications"));

        JPanel lists = new JPanel(new GridLayout(1, 2, 8, 0));
        lists.add(bookings); lists.add(notes);
        JPanel top = new JPanel(new BorderLayout());
        top.add(choose, BorderLayout.NORTH);
        top.add(actions, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(top, BorderLayout.NORTH);
        panel.add(lists, BorderLayout.CENTER);
        return panel;
    }

    // ------------------------------------------------------------ refresh (uses the ITERATOR methods)

    private void refreshAll() {
        fillOwners(petOwnerBox);
        fillOwners(bookOwnerBox);
        Object selSession = bookSessionBox.getSelectedItem();
        bookSessionBox.removeAllItems();
        sessionListModel.clear();
        Enumeration<DaycareSession> e = center.sessions();          // ITERATOR
        while (e.hasMoreElements()) {
            DaycareSession s = e.nextElement();
            bookSessionBox.addItem(s);
            sessionListModel.addElement(s + "   |   " + s.availability());
        }
        if (selSession != null) bookSessionBox.setSelectedItem(selSession);
        refreshPets();
        refreshBookingTab();
    }

    private void fillOwners(JComboBox<Owner> box) {
        Object selected = box.getSelectedItem();
        box.removeAllItems();
        Enumeration<Owner> e = center.owners();                     // ITERATOR
        while (e.hasMoreElements()) box.addItem(e.nextElement());
        if (selected != null) box.setSelectedItem(selected);
    }

    private void refreshPets() {
        petListModel.clear();
        Object selVacc = vaccPetBox.getSelectedItem();
        vaccPetBox.removeAllItems();
        Owner o = (Owner) petOwnerBox.getSelectedItem();
        if (o == null) return;
        Enumeration<Pet> e = o.pets();                              // ITERATOR
        while (e.hasMoreElements()) {
            Pet p = e.nextElement();
            vaccPetBox.addItem(p);
            String vacc = p.getVaccinationExpiry() == null ? "no vaccination recorded"
                    : "vaccinated until " + p.getVaccinationExpiry();
            petListModel.addElement(p + "  -  " + vacc);
        }
        if (selVacc != null) vaccPetBox.setSelectedItem(selVacc);
    }

    private void refreshBookingTab() {
        bookPetBox.removeAllItems();
        bookingListModel.clear();
        notificationModel.clear();
        Owner o = (Owner) bookOwnerBox.getSelectedItem();
        if (o != null) {
            Enumeration<Pet> pets = o.pets();                       // ITERATOR
            while (pets.hasMoreElements()) bookPetBox.addItem(pets.nextElement());
            Enumeration<DaycareSession> sessions = center.sessions();
            while (sessions.hasMoreElements()) {
                Enumeration<Booking> bs = sessions.nextElement().bookings();
                while (bs.hasMoreElements()) {
                    Booking b = bs.nextElement();
                    if (b.isActive() && o.owns(b.getPet())) bookingListModel.addElement(b);
                }
            }
            Enumeration<String> notes = o.notifications();
            while (notes.hasMoreElements()) notificationModel.addElement(notes.nextElement());
        }
        refreshAvailability();
    }

    private void refreshAvailability() {
        DaycareSession s = (DaycareSession) bookSessionBox.getSelectedItem();
        availabilityLabel.setText(s == null ? " " : "Availability: " + s.availability() + "   ");
    }

    // ------------------------------------------------------------ helpers

    private interface Action { void run(); }

    /** A button whose action reports any refused operation in the status bar. */
    private JButton button(String text, Action action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> {
            try {
                action.run();
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        });
        return b;
    }

    private JPanel row(String title, JComponent... parts) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setBorder(new TitledBorder(title));
        for (JComponent c : parts) p.add(c);
        return p;
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Please write the date as YYYY-MM-DD, for example 2026-12-20.");
        }
    }

    private void ok(String msg) {
        statusBar.setForeground(new Color(0, 100, 0));
        statusBar.setText(" Done: " + msg);
    }

    private void error(String msg) {
        statusBar.setForeground(new Color(170, 0, 0));
        statusBar.setText(" Not allowed: " + msg);
    }

    /** Sample data so the system can be tried at once. */
    private static void loadSampleData(BookingService service) {
        Owner sara = service.registerOwner("Sara Ali", "0100 111 2222");
        Owner omar = service.registerOwner("Omar Hassan", "0122 333 4444");
        Pet max = service.addPet(sara, "Max", "Dog");
        service.addPet(sara, "Luna", "Cat");                       // no vaccination: booking will be refused
        Pet rocky = service.addPet(omar, "Rocky", "Dog");
        service.recordVaccination(max, LocalDate.now().plusMonths(6));
        service.recordVaccination(rocky, LocalDate.now().plusMonths(6));
        service.createSession(LocalDate.now().plusDays(1), "Morning", 3);
        DaycareSession afternoon = service.createSession(LocalDate.now().plusDays(1), "Afternoon", 1);
        service.bookSession(omar, rocky, afternoon);               // the afternoon session is now full
    }

    public static void main(String[] args) {
        // Larger default font for readability.
        javax.swing.plaf.FontUIResource font = new javax.swing.plaf.FontUIResource("SansSerif", Font.PLAIN, 15);
        for (Object key : UIManager.getLookAndFeelDefaults().keySet().toArray()) {
            if (key != null && key.toString().endsWith(".font")) UIManager.put(key, font);
        }
        loadSampleData(new BookingService());
        SwingUtilities.invokeLater(() -> new PawPalApp().setVisible(true));
    }
}

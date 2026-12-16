package user;

import user.ui.*;
import user.ui.Theme;   // (named on purpose, so an old user/Theme file can never be used by mistake)

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

// ===============================
// LOGIN SCREEN (Part 3 - GUI)
// Run THIS file to start the whole app.
// Left: colourful brand panel. Right: the login card.
// ===============================
public class LoginScreen extends JFrame {

    // Teammate's classes (Part 1): Teacher and Student both extend User
    private static Teacher teacher = new Teacher("teacher", "123");
    private static Student student = new Student("student", "123");

    private ChoiceChip studentButton, teacherButton;
    private InputField usernameField;
    private PasswordInput passwordField;

    public LoginScreen() {
        setTitle("Smart Quiz & Study Tutor - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Theme.fitWindow(this, 1000, 640, 520, 560);

        // ---------- RIGHT: the login card ----------
        Card card = Card.column(34).radius(22);

        JLabel title = Theme.label("Welcome back", Theme.H1, Theme.INK);
        WrapText subtitle = new WrapText("Log in to start a quiz or manage your questions.",
                Theme.BODY, Theme.MUTED);

        // Student / Teacher: two chips, only one can be chosen
        studentButton = new ChoiceChip("Student", Icons.CAP);
        teacherButton = new ChoiceChip("Teacher", Icons.BOARD);
        ButtonGroup roles = new ButtonGroup();
        roles.add(studentButton);
        roles.add(teacherButton);
        studentButton.setSelected(true);
        JPanel roleRow = Theme.clear(new GridLayout(1, 2, 12, 0));
        roleRow.add(studentButton);
        roleRow.add(teacherButton);
        roleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        usernameField = new InputField("Enter your username", Icons.get(Icons.USER, 18, Theme.SUBTLE));
        passwordField = new PasswordInput("Enter your password", Icons.get(Icons.LOCK, 18, Theme.SUBTLE));

        RoundButton loginButton = new RoundButton("Log in", RoundButton.PRIMARY)
                .icons(null, Icons.get(Icons.ARROW_RIGHT, 18, Color.WHITE));

        JLabel demo = Theme.label("Demo accounts:  student / 123   \u00B7   teacher / 123",
                Theme.SMALL, Theme.SUBTLE);

        Theme.stack(card, title, 4);
        Theme.stack(card, subtitle, 24);
        Theme.stack(card, Theme.label("I am a", Theme.SMALL_MED, Theme.MUTED), 8);
        Theme.stack(card, roleRow, 20);
        Theme.stack(card, Theme.label("Username", Theme.SMALL_MED, Theme.MUTED), 6);
        Theme.stack(card, usernameField, 14);
        Theme.stack(card, Theme.label("Password", Theme.SMALL_MED, Theme.MUTED), 6);
        Theme.stack(card, passwordField, 24);
        Theme.stack(card, loginButton, 16);
        Theme.stack(card, demo, 0);

        card.setPreferredSize(new Dimension(430, card.getPreferredSize().height));
        JPanel right = Theme.clear(new GridBagLayout());     // keeps the card in the centre
        right.add(card);

        // ---------- LEFT: brand panel (hidden when the window is narrow) ----------
        BrandPanel brand = new BrandPanel();
        brand.setPreferredSize(new Dimension(430, 600));

        GradientBackground page = new GradientBackground(new BorderLayout());
        page.add(brand, BorderLayout.WEST);
        page.add(right, BorderLayout.CENTER);
        setContentPane(page);

        // Responsive: on a narrow window only the login card is shown
        addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                brand.setVisible(getWidth() >= 900);
            }
        });

        loginButton.addActionListener(e -> handleLogin());
        getRootPane().setDefaultButton(loginButton); // pressing Enter = Log in
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please fill in your username and password.");
            return;
        }

        try {
            if (teacherButton.isSelected()) {
                checkLogin(teacher, username, password);
                new TeacherScreen().setVisible(true);
                dispose(); // close the login window
            } else {
                checkLogin(student, username, password);
                if (QuestionBank.count == 0) {
                    showError("No questions yet. Ask the teacher to add some.");
                    return;
                }
                new QuizScreen(username).setVisible(true);
                dispose();
            }
        } catch (UserNotFoundException ex) {
            // The custom exception from Part 2 is caught here
            showError(ex.getMessage());
        }
    }

    // Polymorphism: "user" can be a Teacher or a Student (both are a User).
    // Uses teammate's login() method; throws UserNotFoundException if it fails.
    private void checkLogin(User user, String username, String password)
            throws UserNotFoundException {
        if (!user.login(username, password)) {
            throw new UserNotFoundException("Wrong username or password.");
        }
    }

    private void showError(String message) {
        Dialogs.show(this, Dialogs.ERROR, "Can't log in", message);
    }

    public static void main(String[] args) {
        // smoother text on Mac/Linux (Windows already does this)
        if (!System.getProperty("os.name", "").toLowerCase().contains("win")) {
            System.setProperty("awt.useSystemAAFontSettings", "on");
        }
        QuestionBank.loadFromFile(); // load saved questions from questions.txt
        SwingUtilities.invokeLater(() -> new LoginScreen().setVisible(true));
    }
}

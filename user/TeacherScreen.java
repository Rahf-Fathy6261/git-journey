package user;

import user.ui.*;
import user.ui.Theme;   // (named on purpose, so an old user/Theme file can never be used by mistake)

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

// ===============================
// TEACHER SCREEN (Part 3 - GUI)
// Left: form to add a question. Right: the question bank (all saved questions).
// ===============================
public class TeacherScreen extends JFrame {

    private static final String[] LETTERS = {"A", "B", "C", "D"};

    private InputField questionField, optionAField, optionBField, optionCField, optionDField;
    private InputField explanationField;
    private ChoiceChip[] correctButtons = new ChoiceChip[4]; // A, B, C, D
    private ButtonGroup correctGroup = new ButtonGroup();
    private Pill countPill;
    private ScrollColumn bankList;
    private JLabel bankCount;

    public TeacherScreen() {
        setTitle("Smart Quiz - Teacher");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Theme.fitWindow(this, 1060, 720, 640, 600);

        GradientBackground page = new GradientBackground(new BorderLayout(0, 18));
        page.setBorder(BorderFactory.createEmptyBorder(20, 26, 22, 26));

        // ---------- TOP BAR: logo, title, question counter, logout ----------
        JPanel top = Theme.clear(new BorderLayout());
        JPanel titleRow = Theme.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleRow.add(new LogoMark(44, false));
        titleRow.add(Box.createHorizontalStrut(14));
        JPanel titles = Theme.column();
        titles.add(Theme.label("Teacher Dashboard", Theme.H2, Theme.INK));
        titles.add(Theme.label("Create questions for your students", Theme.SMALL, Theme.MUTED));
        titleRow.add(titles);

        countPill = new Pill("", Theme.INDIGO_SOFT, Theme.INDIGO, Icons.LIST);
        RoundButton logoutButton = new RoundButton("Logout", RoundButton.SECONDARY)
                .icons(Icons.get(Icons.LOGOUT, 16, Theme.INDIGO), null);
        JPanel topRight = Theme.clear(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        topRight.add(countPill);
        topRight.add(logoutButton);
        JPanel topRightHolder = Theme.clear(new GridBagLayout());
        topRightHolder.add(topRight);
        top.add(titleRow, BorderLayout.WEST);
        top.add(topRightHolder, BorderLayout.EAST);

        // ---------- LEFT: the form ----------
        Card form = Card.column(26).radius(20).fitHeight();

        JPanel formHead = Theme.clear(new BorderLayout(12, 0));
        formHead.add(iconBadge(Icons.PLUS), BorderLayout.WEST);
        JPanel formTitles = Theme.column();
        formTitles.add(Theme.label("Create a new question", Theme.H3, Theme.INK));
        formTitles.add(Theme.label("Fill in every field, pick the correct answer and explain why.",
                Theme.SMALL, Theme.MUTED));
        formHead.add(formTitles, BorderLayout.CENTER);
        formHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        questionField = new InputField("e.g. Which keyword creates a new object in Java?",
                Icons.get(Icons.BULB, 18, Theme.SUBTLE));
        optionAField = new InputField("Option A", "A");
        optionBField = new InputField("Option B", "B");
        optionCField = new InputField("Option C", "C");
        optionDField = new InputField("Option D", "D");

        // 4 options in a 2 x 2 grid
        JPanel options = Theme.clear(new GridLayout(2, 2, 12, 12));
        options.add(optionAField);
        options.add(optionBField);
        options.add(optionCField);
        options.add(optionDField);
        options.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));

        // Correct answer: 4 chips, only one can be chosen
        JPanel correctRow = Theme.clear(new GridLayout(1, 4, 12, 0));
        for (int i = 0; i < 4; i++) {
            correctButtons[i] = new ChoiceChip(LETTERS[i], -1);
            correctGroup.add(correctButtons[i]);
            correctRow.add(correctButtons[i]);
        }
        correctRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        explanationField = new InputField("Why is this the correct answer?",
                Icons.get(Icons.SPARKLE, 18, Theme.SUBTLE));

        RoundButton viewButton = new RoundButton("View All Questions", RoundButton.SECONDARY)
                .icons(Icons.get(Icons.LIST, 16, Theme.INDIGO), null);
        RoundButton addButton = new RoundButton("Add Question", RoundButton.PRIMARY)
                .icons(Icons.get(Icons.PLUS, 16, Color.WHITE), null);
        JPanel buttons = Theme.clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.add(viewButton);
        buttons.add(addButton);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        Theme.stack(form, formHead, 22);
        Theme.stack(form, fieldLabel("Question"), 7);
        Theme.stack(form, questionField, 18);
        Theme.stack(form, fieldLabel("Answer options"), 7);
        Theme.stack(form, options, 18);
        Theme.stack(form, fieldLabel("Correct answer"), 7);
        Theme.stack(form, correctRow, 18);
        Theme.stack(form, fieldLabel("Explanation (why is this the correct answer?)"), 7);
        Theme.stack(form, explanationField, 24);
        Theme.stack(form, buttons, 0);

        // ---------- RIGHT: question bank ----------
        Card bank = new Card(new BorderLayout(0, 12), 20).radius(20);
        JPanel bankHead = Theme.clear(new BorderLayout());
        bankHead.add(Theme.label("Question bank", Theme.H3, Theme.INK), BorderLayout.WEST);
        bankCount = Theme.label("", Theme.SMALL_MED, Theme.MUTED);
        bankHead.add(bankCount, BorderLayout.EAST);
        bankList = new ScrollColumn();
        bank.add(bankHead, BorderLayout.NORTH);
        bank.add(bankList.inScrollPane(), BorderLayout.CENTER);
        bank.setPreferredSize(new Dimension(330, 400));

        // the form sits in a scroll area, so nothing is cut off on a small screen
        ScrollColumn formColumn = new ScrollColumn();
        Theme.stack(formColumn, form, 0);
        formColumn.add(Box.createVerticalGlue());

        JPanel center = Theme.clear(new BorderLayout(18, 0));
        center.add(formColumn.inScrollPane(), BorderLayout.CENTER);
        center.add(bank, BorderLayout.EAST);

        page.add(top, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        setContentPane(page);

        // Responsive: hide the bank on a narrow window ("View All Questions" still works)
        addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                bank.setVisible(getWidth() >= 940);
            }
        });

        updateCount();
        addButton.addActionListener(e -> addQuestion());
        viewButton.addActionListener(e -> viewQuestions());
        logoutButton.addActionListener(e -> {
            new LoginScreen().setVisible(true);
            dispose();
        });
    }

    private JLabel fieldLabel(String text) {
        return Theme.label(text, Theme.SMALL_MED, Theme.MUTED);
    }

    // Round soft icon used in headers
    private JComponent iconBadge(int kind) {
        JComponent c = new JComponent() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setPaint(Theme.brand(0, 0, 44, 44));
                g2.fillRoundRect(0, 0, 44, 44, 16, 16);
                Icons.get(kind, 20, Color.WHITE).paintIcon(this, g2, 12, 12);
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(44, 44));
        return c;
    }

    // Updates the counter and redraws the question bank list
    private void updateCount() {
        int n = QuestionBank.count;
        countPill.setText(n + (n == 1 ? " question" : " questions"));
        bankCount.setText(n + " saved");

        bankList.removeAll();
        if (n == 0) {
            JPanel empty = Theme.column();
            Theme.stack(empty, Theme.label("No questions yet", Theme.BODY_SEMI, Theme.TEXT), 4);
            Theme.stack(empty, new WrapText("Questions you add will appear here.", Theme.SMALL, Theme.MUTED), 0);
            empty.setBorder(BorderFactory.createEmptyBorder(20, 4, 0, 4));
            Theme.stack(bankList, empty, 0);
        }
        for (int i = 0; i < n; i++) {
            Theme.stack(bankList, bankItem(i + 1, QuestionBank.questions[i]), 8);
        }
        bankList.revalidate();
        bankList.repaint();
    }

    // One row in the question bank: number + question + correct answer
    private JComponent bankItem(int number, Quiz q) {
        Card item = new Card(new BorderLayout(12, 0), 12).radius(12).shadow(false)
                .fill(new Color(0xF8F9FE)).fitHeight();
        JLabel num = Theme.label(String.valueOf(number), Theme.SMALL_MED.deriveFont(Font.BOLD), Color.WHITE);
        num.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel numHolder = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setPaint(Theme.brand(0, 0, 28, 28));
                g2.fillOval(0, 0, 28, 28);
                g2.dispose();
            }
        };
        numHolder.setOpaque(false);
        numHolder.setPreferredSize(new Dimension(28, 28));
        numHolder.add(num);
        JPanel numTop = Theme.clear(new BorderLayout());
        numTop.add(numHolder, BorderLayout.NORTH);

        JPanel text = Theme.column();
        Theme.stack(text, new WrapText(q.question, Theme.SMALL_MED, Theme.TEXT), 6);
        Theme.stack(text, new Pill("Answer " + q.correctAnswer, Theme.SUCCESS_SOFT, Theme.SUCCESS, Icons.CHECK), 0);
        item.add(numTop, BorderLayout.WEST);
        item.add(text, BorderLayout.CENTER);
        return item;
    }

    private void addQuestion() {
        String q = questionField.getText().trim();
        String a = optionAField.getText().trim();
        String b = optionBField.getText().trim();
        String c = optionCField.getText().trim();
        String d = optionDField.getText().trim();
        String explanation = explanationField.getText().trim();

        // Which correct-answer chip is selected?
        String correct = "";
        for (int i = 0; i < 4; i++) {
            if (correctButtons[i].isSelected()) {
                correct = LETTERS[i];
            }
        }

        if (q.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            showError("Please fill in the question and all 4 options.");
            return;
        }
        if (correct.isEmpty()) {
            showError("Please choose the correct answer (A, B, C or D).");
            return;
        }
        if (explanation.isEmpty()) {
            showError("Please write a short explanation, so students learn why the answer is correct.");
            return;
        }

        // "|" separates the parts of a line in questions.txt, so it is not allowed
        String all = q + a + b + c + d + explanation;
        if (all.contains("|")) {
            showError("Please don't use the | character.");
            return;
        }

        try {
            // Make a Quiz object (teammate's class), put it in the array and save it
            QuestionBank.addQuestion(new Quiz(q, a, b, c, d, correct, explanation));

            Dialogs.show(this, Dialogs.SUCCESS, "Question saved", "Question added and saved!");
            questionField.setText("");
            optionAField.setText("");
            optionBField.setText("");
            optionCField.setText("");
            optionDField.setText("");
            explanationField.setText("");
            correctGroup.clearSelection();
            updateCount();
            questionField.requestFocus();
        } catch (QuestionFullException ex) {
            // The custom exception from Part 2 is caught here
            showError(ex.getMessage());
        }
    }

    // Pop-up with every question, its options, answer and explanation
    private void viewQuestions() {
        if (QuestionBank.count == 0) {
            Dialogs.show(this, Dialogs.INFO, "No questions yet", "Add your first question with the form.");
            return;
        }
        ScrollColumn list = new ScrollColumn();
        for (int i = 0; i < QuestionBank.count; i++) {
            Quiz q = QuestionBank.questions[i];
            Card card = Card.column(16).radius(14).fitHeight();
            Theme.stack(card, new Pill("QUESTION " + (i + 1), Theme.INDIGO_SOFT, Theme.INDIGO, -1), 8);
            Theme.stack(card, new WrapText(q.question, Theme.BODY_SEMI, Theme.INK), 8);
            String[] texts = {q.optionA, q.optionB, q.optionC, q.optionD};
            for (int k = 0; k < 4; k++) {
                boolean right = LETTERS[k].equals(q.correctAnswer);
                WrapText opt = new WrapText(LETTERS[k] + ".  " + texts[k] + (right ? "   (correct)" : ""),
                        right ? Theme.BODY_SEMI : Theme.BODY, right ? Theme.SUCCESS : Theme.TEXT);
                Theme.stack(card, opt, 2);
            }
            Theme.stack(card, new WrapText("Explanation: " + q.explanation, Theme.SMALL, Theme.MUTED), 0);
            Theme.stack(list, card, 6);
        }
        Dialogs.showContent(this, "All questions (" + QuestionBank.count + ")", list.inScrollPane(), 640, 600);
    }

    private void showError(String message) {
        Dialogs.show(this, Dialogs.ERROR, "Please check the form", message);
    }
}

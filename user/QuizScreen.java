package user;

import user.ui.*;
import user.ui.Theme;   // (named on purpose, so an old user/Theme file can never be used by mistake)

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

// ===============================
// QUIZ SCREEN (Part 3 - GUI)
// Shows one question at a time. The student picks A, B, C or D.
// Top: question numbers + progress bar. Middle: question card. Bottom: Back / Next.
// Shortcut: press A, B, C, D (or 1-4) to choose an answer, Enter = Next.
// ===============================
public class QuizScreen extends JFrame {

    private static final String[] LETTERS = {"A", "B", "C", "D"};

    private String username;                 // who is taking the quiz
    private int current = 0;                 // which question we are on
    private String[] studentAnswers;         // the student's answers ("" = skipped)

    private JLabel numberLabel, progressLabel;
    private ProgressTrack progress;
    private QuestionDot[] dots;
    private JScrollPane dotScroll;
    private Pill questionPill;
    private WrapText questionText;
    private AnswerOption[] choices = new AnswerOption[4];
    private ButtonGroup group = new ButtonGroup();
    private JPanel choicePanel;
    private JLabel hintLabel;
    private RoundButton backButton, nextButton;

    public QuizScreen(String username) {
        this.username = username;
        setTitle("Smart Quiz - Student");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Theme.fitWindow(this, 980, 700, 600, 580);

        // Start with every answer empty ("" means skipped)
        studentAnswers = new String[QuestionBank.count];
        for (int i = 0; i < studentAnswers.length; i++) {
            studentAnswers[i] = "";
        }

        GradientBackground page = new GradientBackground(new BorderLayout(0, 14));
        page.setBorder(BorderFactory.createEmptyBorder(20, 30, 22, 30));

        // ---------- TOP: logo + student name, then progress ----------
        JPanel topBar = Theme.clear(new BorderLayout());
        topBar.add(LogoMark.withName(40, false, "Quiz in progress"), BorderLayout.WEST);
        JPanel userHolder = Theme.clear(new GridBagLayout());
        userHolder.add(new Pill(username, Color.WHITE, Theme.INDIGO, Icons.USER));
        topBar.add(userHolder, BorderLayout.EAST);

        numberLabel = Theme.label("", Theme.H3, Theme.INK);
        progressLabel = Theme.label("", Theme.SMALL_MED, Theme.MUTED);
        JPanel progressRow = Theme.clear(new BorderLayout());
        progressRow.add(numberLabel, BorderLayout.WEST);
        progressRow.add(progressLabel, BorderLayout.EAST);
        progress = new ProgressTrack();

        // one numbered dot per question (click a dot to jump to that question)
        JPanel dotRow = Theme.clear(new FlowLayout(FlowLayout.LEFT, 4, 0));
        dots = new QuestionDot[QuestionBank.count];
        for (int i = 0; i < dots.length; i++) {
            final int index = i;
            dots[i] = new QuestionDot(i + 1);
            dots[i].setToolTipText("Go to question " + (i + 1));
            dots[i].addActionListener(e -> goTo(index));
            dotRow.add(dots[i]);
        }
        dotScroll = new JScrollPane(dotRow, JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        Theme.styleScroll(dotScroll);

        JPanel top = Theme.column();
        Theme.stack(top, topBar, 14);
        Theme.stack(top, progressRow, 8);
        Theme.stack(top, progress, 12);
        Theme.stack(top, dotScroll, 0);
        dotScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        dotScroll.setPreferredSize(new Dimension(400, 46));

        // ---------- MIDDLE: the question card ----------
        Card card = new Card(new BorderLayout(0, 18), 26).radius(22).fitHeight();
        questionPill = new Pill("", Theme.INDIGO_SOFT, Theme.INDIGO, Icons.TARGET);
        questionText = new WrapText("", Theme.QUESTION, Theme.INK);
        JPanel head = Theme.column();
        Theme.stack(head, questionPill, 12);
        Theme.stack(head, questionText, 0);

        choicePanel = Theme.clear(new GridLayout(2, 2, 14, 14));
        for (int i = 0; i < 4; i++) {
            choices[i] = new AnswerOption(LETTERS[i], "");
            group.add(choices[i]);
            choicePanel.add(choices[i]);
            choices[i].addActionListener(e -> updateHint());
        }

        // small tip at the bottom of the card
        JLabel tip = Theme.label("Tip: press A, B, C or D on your keyboard to choose, and Enter to continue",
                Theme.SMALL, Theme.SUBTLE);
        tip.setIcon(Icons.get(Icons.BULB, 15, Theme.SUBTLE));
        tip.setIconTextGap(8);

        card.add(head, BorderLayout.NORTH);
        card.add(choicePanel, BorderLayout.CENTER);
        card.add(tip, BorderLayout.SOUTH);

        // Responsive: answers in 1 column when the window is narrow
        card.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                int cols = card.getWidth() < 640 ? 1 : 2;
                GridLayout gl = (GridLayout) choicePanel.getLayout();
                if (gl.getColumns() != cols) {
                    choicePanel.setLayout(new GridLayout(cols == 1 ? 4 : 2, cols, 14, 12));
                    choicePanel.revalidate();
                }
            }
        });

        // ---------- BOTTOM: Back | hint | Next ----------
        backButton = new RoundButton("Back", RoundButton.SECONDARY)
                .icons(Icons.get(Icons.ARROW_LEFT, 16, Theme.INDIGO), null);
        nextButton = new RoundButton("Next", RoundButton.PRIMARY);
        hintLabel = Theme.label("", Theme.SMALL_MED, Theme.MUTED);
        hintLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel bottom = Theme.clear(new BorderLayout(12, 0));
        bottom.add(backButton, BorderLayout.WEST);
        bottom.add(hintLabel, BorderLayout.CENTER);
        bottom.add(nextButton, BorderLayout.EAST);

        // the card sits in a scroll area: very long questions can scroll instead of being cut off
        ScrollColumn middle = new ScrollColumn();
        Theme.stack(middle, card, 0);
        middle.add(Box.createVerticalGlue());

        page.add(top, BorderLayout.NORTH);
        page.add(middle.inScrollPane(), BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);
        setContentPane(page);

        backButton.addActionListener(e -> goBack());
        nextButton.addActionListener(e -> goNext());
        getRootPane().setDefaultButton(nextButton);   // Enter = Next
        addShortcuts();

        showQuestion();
    }

    // Keyboard: A/B/C/D or 1/2/3/4 chooses an answer
    private void addShortcuts() {
        JRootPane root = getRootPane();
        for (int i = 0; i < 4; i++) {
            final int index = i;
            Action pick = new AbstractAction() {
                public void actionPerformed(ActionEvent e) {
                    choices[index].setSelected(true);
                    updateHint();
                }
            };
            String name = "pick" + i;
            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(LETTERS[i].charAt(0)), name);
            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(LETTERS[i].toLowerCase().charAt(0)), name);
            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke((char) ('1' + i)), name);
            root.getActionMap().put(name, pick);
        }
    }

    // Puts question number "current" on the screen
    private void showQuestion() {
        Quiz q = QuestionBank.questions[current];
        String[] optionTexts = {q.optionA, q.optionB, q.optionC, q.optionD};
        int total = QuestionBank.count;

        numberLabel.setText("Question " + (current + 1) + " of " + total);
        questionPill.setText("QUESTION " + (current + 1));
        questionText.setText(q.question);

        // Rebuild the 4 answer cards with this question's options,
        // and re-select the answer if the student already chose one
        group.clearSelection();
        choicePanel.removeAll();
        for (int i = 0; i < 4; i++) {
            group.remove(choices[i]);
            choices[i] = new AnswerOption(LETTERS[i], optionTexts[i]);
            choices[i].addActionListener(e -> updateHint());
            group.add(choices[i]);
            choicePanel.add(choices[i]);
            if (studentAnswers[current].equals(LETTERS[i])) {
                choices[i].setSelected(true);
            }
        }
        choicePanel.revalidate();
        choicePanel.repaint();

        backButton.setEnabled(current > 0);           // no Back on question 1
        if (current == total - 1) {
            nextButton.setText("Finish");
            nextButton.icons(null, Icons.get(Icons.FLAG, 16, Color.WHITE));
        } else {
            nextButton.setText("Next");
            nextButton.icons(null, Icons.get(Icons.ARROW_RIGHT, 16, Color.WHITE));
        }
        updateHint();
        updateDots();
        dots[current].scrollRectToVisible(new Rectangle(0, 0, 36, 36));
    }

    // Colours the question dots and moves the progress bar
    private void updateDots() {
        int answered = 0;
        for (int i = 0; i < dots.length; i++) {
            boolean done = !studentAnswers[i].isEmpty() || (i == current && !getSelectedLetter().isEmpty());
            if (done) answered++;
            if (i == current) {
                dots[i].setStatus(QuestionDot.CURRENT);
            } else {
                dots[i].setStatus(done ? QuestionDot.ANSWERED : QuestionDot.EMPTY);
            }
        }
        progress.setValue(answered / (float) dots.length);
        progressLabel.setText(answered + " of " + dots.length + " answered");
    }

    // Small text between the buttons so the student knows what happens
    private void updateHint() {
        if (getSelectedLetter().isEmpty()) {
            hintLabel.setText("No answer chosen - this question will be skipped");
            hintLabel.setForeground(Theme.SUBTLE);
        } else {
            hintLabel.setText("You chose " + getSelectedLetter() + "   \u00B7   press Enter to continue");
            hintLabel.setForeground(Theme.INDIGO);
        }
        if (dots != null) updateDots();
    }

    // Returns "A", "B", "C", "D", or "" if nothing is chosen
    private String getSelectedLetter() {
        for (int i = 0; i < 4; i++) {
            if (choices[i].isSelected()) {
                return LETTERS[i];
            }
        }
        return "";
    }

    private void goBack() {
        studentAnswers[current] = getSelectedLetter();  // remember this answer
        current--;
        showQuestion();
    }

    private void goNext() {
        studentAnswers[current] = getSelectedLetter();  // remember this answer
        current++;
        if (current < QuestionBank.count) {
            showQuestion();
        } else {
            finishQuiz();
        }
    }

    // Jump straight to a question by clicking its number
    private void goTo(int index) {
        studentAnswers[current] = getSelectedLetter();
        current = index;
        showQuestion();
    }

    private void finishQuiz() {
        // Collect the correct answers into an array for QuizScorer (Part 4)
        String[] correctAnswers = new String[QuestionBank.count];
        for (int i = 0; i < QuestionBank.count; i++) {
            correctAnswers[i] = QuestionBank.questions[i].correctAnswer;
        }
        new ResultScreen(username, studentAnswers, correctAnswers, QuestionBank.count).setVisible(true);
        dispose();
    }
}

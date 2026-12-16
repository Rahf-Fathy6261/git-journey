package user;

import user.ui.*;
import user.ui.Theme;   // (named on purpose, so an old user/Theme file can never be used by mistake)

import javax.swing.*;
import java.awt.*;

// ===============================
// RESULT SCREEN (Part 3 - GUI)
// 1. Big score ring + percentage at the top, and a short message
// 2. Three numbers: correct / wrong / skipped
// 3. Every question that was WRONG or SKIPPED, with all 4 options marked
//    (green = correct answer, red = the student's answer), the teacher's
//    explanation, and an "Explain with AI" button (AI feature, uses AITutor).
// The scoring itself is done by QuizScorer (Part 4).
// ===============================
public class ResultScreen extends JFrame {

    private static final String[] LETTERS = {"A", "B", "C", "D"};
    private ScrollColumn content;

    public ResultScreen(String username, String[] studentAnswers, String[] correctAnswers, int count) {
        setTitle("Smart Quiz - Your Result");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Theme.fitWindow(this, 980, 740, 600, 560);

        // ---------- 1. Ask QuizScorer (teammate's code) for the score ----------
        int score = QuizScorer.countCorrect(studentAnswers, correctAnswers, count);
        double percent = QuizScorer.percentage(score, count);

        // Count wrong and skipped answers
        int skipped = 0;
        for (int i = 0; i < count; i++) {
            if (studentAnswers[i].isEmpty()) {
                skipped++;
            }
        }
        int wrong = count - score - skipped;

        // Part 2 (FileManager): read the last score from score.txt, then save the new one
        String lastScore = FileManager.loadScore(username);
        FileManager.saveScore(username, score, count);

        GradientBackground page = new GradientBackground(new BorderLayout(0, 16));
        page.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // ---------- TOP BAR ----------
        JPanel topBar = Theme.clear(new BorderLayout());
        topBar.add(LogoMark.withName(40, false, "Quiz results"), BorderLayout.WEST);
        JPanel userHolder = Theme.clear(new GridBagLayout());
        userHolder.add(new Pill(username, Color.WHITE, Theme.INDIGO, Icons.USER));
        topBar.add(userHolder, BorderLayout.EAST);

        content = new ScrollColumn();
        content.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));

        // ---------- 2. HERO: score ring + message (on the brand gradient) ----------
        Card hero = new Card(new BorderLayout(28, 0), 26).radius(24)
                .gradient(Theme.INDIGO, Theme.CYAN).stroke(null).fitHeight();
        JPanel ringHolder = Theme.clear(new GridBagLayout());
        ringHolder.add(new ScoreRing((int) Math.round(percent)));
        hero.add(ringHolder, BorderLayout.WEST);

        JPanel heroText = Theme.column();
        Theme.stack(heroText, new Pill("QUIZ COMPLETE", new Color(255, 255, 255, 50), Color.WHITE, Icons.TROPHY), 10);
        Theme.stack(heroText, Theme.label(message(percent), Theme.H1, Color.WHITE), 2);
        Theme.stack(heroText, new WrapText("You got " + score + " out of " + count + " correct.",
                Theme.BODY_MED.deriveFont(15f), new Color(255, 255, 255, 230)), 10);
        if (lastScore != null) {
            Theme.stack(heroText, new Pill("Previous score: " + lastScore,
                    new Color(255, 255, 255, 45), Color.WHITE, Icons.STAR), 12);
        }

        // one dot per question: green = correct, red = wrong, orange = skipped
        Card glance = new Card(new FlowLayout(FlowLayout.LEFT, 4, 0), 8).radius(14)
                .fill(new Color(255, 255, 255, 235)).shadow(false).stroke(null);
        Card[] reviewCards = new Card[count];
        QuestionDot[] dots = new QuestionDot[count];
        for (int i = 0; i < count; i++) {
            dots[i] = new QuestionDot(i + 1);
            boolean right = QuizScorer.isCorrect(studentAnswers[i], correctAnswers[i]);
            int status = right ? QuestionDot.CORRECT
                    : studentAnswers[i].isEmpty() ? QuestionDot.SKIPPED : QuestionDot.WRONG;
            dots[i].setStatus(status);
            dots[i].setToolTipText("Question " + (i + 1) + ": "
                    + (right ? "correct" : studentAnswers[i].isEmpty() ? "skipped" : "wrong"));
            glance.add(dots[i]);
        }
        JScrollPane glanceScroll = new JScrollPane(glance, JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        Theme.styleScroll(glanceScroll);
        int stripW = glance.getPreferredSize().width + 4;
        glanceScroll.setPreferredSize(new Dimension(Math.min(stripW, 520), 62));
        glanceScroll.setMaximumSize(new Dimension(stripW, 62));
        Theme.stack(heroText, new WrapText("YOUR ANSWERS   \u00B7   green = correct   \u00B7   red = wrong   \u00B7   orange = skipped",
                Theme.CAPTION, new Color(255, 255, 255, 215)), 6);
        Theme.stack(heroText, glanceScroll, 0);

        hero.add(heroText, BorderLayout.CENTER);
        Theme.stack(content, hero, 16);

        // ---------- 3. Three stat tiles ----------
        JPanel stats = Theme.clear(new GridLayout(1, 3, 14, 0));
        stats.add(new StatTile(Icons.CHECK, Theme.SUCCESS, Theme.SUCCESS_SOFT, score, "Correct"));
        stats.add(new StatTile(Icons.CROSS, Theme.DANGER, Theme.DANGER_SOFT, wrong, "Wrong"));
        stats.add(new StatTile(Icons.DASH, Theme.WARNING, Theme.WARNING_SOFT, skipped, "Skipped"));
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, stats.getPreferredSize().height));
        Theme.stack(content, stats, 22);

        // ---------- 4. Review list ----------
        if (score == count) {
            Theme.stack(content, perfectCard(), 0);
        } else {
            Theme.stack(content, Theme.label("Review your answers", Theme.H2, Theme.INK), 2);
            Theme.stack(content, new WrapText("Questions you got wrong or skipped. Still not sure? "
                    + "Click \"Explain with AI\" for help from the AI tutor.", Theme.BODY, Theme.MUTED), 14);
            for (int i = 0; i < count; i++) {
                // Use QuizScorer to check each answer
                if (!QuizScorer.isCorrect(studentAnswers[i], correctAnswers[i])) {
                    reviewCards[i] = makeReviewCard(i, studentAnswers[i], correctAnswers[i]);
                    Theme.stack(content, reviewCards[i], 14);
                }
            }
        }
        content.add(Box.createVerticalGlue());

        // clicking a red/orange dot scrolls down to that question's card
        for (int i = 0; i < count; i++) {
            final Card target = reviewCards[i];
            if (target != null) {
                dots[i].addActionListener(e -> target.scrollRectToVisible(
                        new Rectangle(0, 0, target.getWidth(), target.getHeight())));
            } else {
                dots[i].setCursor(Cursor.getDefaultCursor());
            }
        }

        // ---------- BOTTOM ----------
        RoundButton backButton = new RoundButton("Back to Login", RoundButton.PRIMARY)
                .icons(Icons.get(Icons.LOGOUT, 16, Color.WHITE), null);
        backButton.addActionListener(e -> {
            new LoginScreen().setVisible(true);
            dispose();
        });
        JLabel saved = Theme.label("Your score has been saved.", Theme.SMALL_MED, Theme.MUTED);
        saved.setIcon(Icons.get(Icons.CHECK, 16, Theme.SUCCESS));
        saved.setIconTextGap(8);
        JPanel bottom = Theme.clear(new BorderLayout());
        bottom.add(saved, BorderLayout.WEST);
        bottom.add(backButton, BorderLayout.EAST);

        JScrollPane scroll = content.inScrollPane();
        page.add(topBar, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);
        setContentPane(page);

        // always open at the top, so the score is the first thing the student sees
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    // A short message that matches the score
    private String message(double percent) {
        if (percent >= 100) return "Perfect score!";
        if (percent >= 80)  return "Excellent work!";
        if (percent >= 50)  return "Good effort!";
        return "Keep practicing!";
    }

    // Shown instead of the review list when everything is correct
    private Card perfectCard() {
        Card c = new Card(new BorderLayout(18, 0), 24).radius(20).fitHeight();
        c.add(roundIcon(Icons.TROPHY, Theme.GOLD, new Color(0xFFF6DB), 56), BorderLayout.WEST);
        JPanel t = Theme.column();
        Theme.stack(t, Theme.label("All correct! Well done!", Theme.H2, Theme.INK), 4);
        Theme.stack(t, new WrapText("You answered every question correctly. Nothing to review - great job!",
                Theme.BODY, Theme.MUTED), 0);
        c.add(t, BorderLayout.CENTER);
        return c;
    }

    // One card for one wrong or skipped question
    private Card makeReviewCard(int index, String studentAnswer, String correctAnswer) {
        Quiz q = QuestionBank.questions[index];
        boolean isSkipped = studentAnswer.isEmpty();

        // Status: text label AND colour, so it is clear even without colour
        Color color = isSkipped ? Theme.WARNING : Theme.DANGER;
        Color soft = isSkipped ? Theme.WARNING_SOFT : Theme.DANGER_SOFT;

        Card card = Card.column(22).radius(18).fitHeight();
        card.accent(color, 22);

        JPanel head = Theme.clear(new BorderLayout());
        head.add(Theme.label("Question " + (index + 1), Theme.SMALL_MED, Theme.MUTED), BorderLayout.WEST);
        head.add(new Pill(isSkipped ? "SKIPPED" : "WRONG", soft, color,
                isSkipped ? Icons.DASH : Icons.CROSS), BorderLayout.EAST);
        head.setMaximumSize(new Dimension(Integer.MAX_VALUE, head.getPreferredSize().height));
        Theme.stack(card, head, 8);
        Theme.stack(card, new WrapText(q.question, Theme.H3, Theme.INK), 14);

        // all 4 options: correct one green, the student's wrong one red, the others faded
        String[] texts = {q.optionA, q.optionB, q.optionC, q.optionD};
        for (int k = 0; k < 4; k++) {
            int mode = AnswerOption.NEUTRAL;
            if (LETTERS[k].equalsIgnoreCase(correctAnswer)) {
                mode = AnswerOption.CORRECT;
            } else if (LETTERS[k].equalsIgnoreCase(studentAnswer)) {
                mode = AnswerOption.WRONG;
            }
            Theme.stack(card, new AnswerOption(LETTERS[k], texts[k]).showResult(mode), 6);
        }
        if (isSkipped) {
            Theme.stack(card, new Pill("You did not answer this question", soft, color, Icons.DASH), 0);
        }
        card.add(Box.createVerticalStrut(10));

        // The teacher's explanation (Part 1 added it to the Quiz class)
        if (q.explanation != null && !q.explanation.isEmpty()) {
            Theme.stack(card, infoBox(Icons.BULB, "EXPLANATION", q.explanation,
                    Theme.INDIGO_SOFT, null, Theme.INDIGO), 12);
        }

        // AI feature: button that asks the AI tutor to explain this question
        RoundButton aiButton = new RoundButton("Explain with AI", RoundButton.SECONDARY)
                .icons(Icons.get(Icons.SPARKLE, 16, Theme.INDIGO), null);
        JPanel aiRow = Theme.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        aiRow.add(aiButton);
        aiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        aiButton.addActionListener(e -> explainWithAI(q, studentAnswer, card, aiButton));
        Theme.stack(card, aiRow, 0);
        return card;
    }

    // AI FEATURE: ask AITutor in the background, so the window does not freeze
    // while we wait for the answer from the internet.
    private void explainWithAI(Quiz q, String studentAnswer, Card card, RoundButton aiButton) {
        aiButton.setEnabled(false);
        aiButton.setText("AI is thinking...");

        new SwingWorker<String, Void>() {
            boolean fromAI = true;
            String problem = "";

            // Runs in the background
            protected String doInBackground() {
                try {
                    return AITutor.askAI(q, studentAnswer);
                } catch (AIServiceException ex) {
                    // Our custom exception: the AI is not available, so use a basic tip
                    fromAI = false;
                    problem = ex.getMessage();
                    return AITutor.basicTip(q, studentAnswer);
                }
            }

            // Runs when the background work is finished: show the answer
            protected void done() {
                String text;
                try {
                    text = get();
                } catch (Exception ex) {
                    fromAI = false;
                    problem = "something went wrong";
                    text = AITutor.basicTip(q, studentAnswer);
                }
                aiButton.getParent().setVisible(false); // hide the button row
                showExplanation(card, fromAI, problem, text);
            }
        }.execute();
    }

    // Adds a box with the AI explanation (or the basic tip) at the bottom of the card
    private void showExplanation(Card card, boolean fromAI, String problem, String text) {
        Card box;
        if (fromAI) {
            box = infoBox(Icons.SPARKLE, "AI TUTOR", text, null, Theme.CYAN, Theme.INDIGO);
            box.gradient(Theme.CYAN_SOFT, Theme.INDIGO_SOFT);
        } else {
            box = infoBox(Icons.BULB, "BASIC TIP  (AI not available: " + problem + ")", text,
                    new Color(0xF4F5FA), null, Theme.MUTED);
        }
        Theme.stack(card, box, 0);
        card.revalidate();
        content.revalidate();
        content.repaint();
        SwingUtilities.invokeLater(() -> card.scrollRectToVisible(
                new Rectangle(0, 0, card.getWidth(), card.getHeight())));
    }

    // A soft rounded box: round icon + small title + wrapped text
    private Card infoBox(int iconKind, String title, String text, Color fill, Color strokeColor, Color accentColor) {
        Card box = new Card(new BorderLayout(12, 0), 14).radius(14).shadow(false).fitHeight();
        if (fill != null) box.fill(fill);
        box.stroke(strokeColor == null ? null : Theme.alpha(strokeColor, 90));
        box.add(roundIcon(iconKind, accentColor, Color.WHITE, 34), BorderLayout.WEST);
        JPanel t = Theme.column();
        Theme.stack(t, Theme.label(title, Theme.CAPTION, accentColor), 4);
        Theme.stack(t, new WrapText(text, Theme.BODY, Theme.TEXT), 0);
        box.add(t, BorderLayout.CENTER);
        return box;
    }

    // A round icon (top-aligned) used inside the boxes
    private JComponent roundIcon(int kind, Color color, Color bg, int d) {
        JComponent c = new JComponent() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(bg);
                g2.fillOval(0, 0, d, d);
                int s = Math.round(d * 0.55f);
                Icons.get(kind, s, color).paintIcon(this, g2, (d - s) / 2, (d - s) / 2);
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(d, d));
        JPanel holder = Theme.clear(new BorderLayout());
        holder.add(c, BorderLayout.NORTH);
        return holder;
    }
}

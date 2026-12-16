package user;

// QuizScorer - Task 4: scoring and error analysis.
//
// It receives the student's answers and the correct answers.
// It works out the score, the percentage and which questions are wrong.
// It uses plain arrays with a counter (no ArrayList).
//
// How another class uses it:
//     int score = QuizScorer.countCorrect(studentAnswers, correctAnswers, count);
public class QuizScorer {

    // A small example that shows the methods working.
    public static void main(String[] args) {
        String[] correctAnswers = {"C", "D", "A"};
        String[] studentAnswers = {"C", "B", "A"};
        int count = 3;

        int score = countCorrect(studentAnswers, correctAnswers, count);
        double percent = percentage(score, count);

        System.out.println("Your score is " + score + " out of " + count + " which is " + Math.round(percent) + "%");
        System.out.print(errorAnalysis(studentAnswers, correctAnswers, count));
    }

    // Gets answer number i from an array in a safe way.
    // If the answer is missing, it returns "" (empty text), so the program does not crash.
    private static String getAnswer(String[] answers, int i) {
        if (answers == null || i >= answers.length || answers[i] == null) {
            return "";
        }
        return answers[i].trim();
    }

    // Checks one answer. Capital and small letters count as the same, so "c" matches "C".
    public static boolean isCorrect(String studentAnswer, String correctAnswer) {
        if (studentAnswer == null || correctAnswer == null) {
            return false;
        }
        if (studentAnswer.trim().isEmpty()) {
            return false;
        }
        return studentAnswer.trim().equalsIgnoreCase(correctAnswer.trim());
    }

    // Scoring: counts how many of the first "count" answers are correct.
    public static int countCorrect(String[] studentAnswers, String[] correctAnswers, int count) {
        int score = 0;
        for (int i = 0; i < count; i++) {
            String student = getAnswer(studentAnswers, i);
            String correct = getAnswer(correctAnswers, i);
            if (isCorrect(student, correct)) {
                score++;
            }
        }
        return score;
    }

    // Changes the score into a percentage. Example: 2 out of 3 gives 66.67.
    public static double percentage(int score, int total) {
        if (total <= 0) {
            return 0;
        }
        return score * 100.0 / total;
    }

    // Error analysis: builds one line of text for every question that is not correct.
    public static String errorAnalysis(String[] studentAnswers, String[] correctAnswers, int count) {
        String report = "";
        for (int i = 0; i < count; i++) {
            String student = getAnswer(studentAnswers, i);
            String correct = getAnswer(correctAnswers, i);
            if (!isCorrect(student, correct)) {
                if (student.isEmpty()) {
                    report = report + "Question " + (i + 1) + " is not answered "
                            + "and the correct answer is " + correct + "\n";
                } else {
                    report = report + "Question " + (i + 1) + " is wrong because "
                            + "you chose " + student + " and the correct answer is " + correct + "\n";
                }
            }
        }
        return report;
    }
}

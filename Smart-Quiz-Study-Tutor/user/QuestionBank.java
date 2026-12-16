package user;

// ===============================
// QUESTION BANK
// Keeps all the questions in a plain array with a counter (no ArrayList).
// All screens use this same place to add and read questions.
// Uses FileManager (Part 2) so questions are saved in questions.txt
// and are still there after the program restarts.
// ===============================
public class QuestionBank {

    public static Quiz[] questions = new Quiz[100];
    public static int count = 0;

    // Called once when the app starts: load questions from questions.txt
    public static void loadFromFile() {
        count = FileManager.loadQuestions(questions);
    }

    // Adds one question and saves the file.
    // Throws QuestionFullException (Part 2) if the array is full.
    public static void addQuestion(Quiz q) throws QuestionFullException {
        if (count >= questions.length) {
            throw new QuestionFullException("Question storage is full ("
                    + questions.length + " questions). Cannot add more.");
        }
        questions[count] = q;
        count++;
        FileManager.saveQuestions(questions, count);
    }
}

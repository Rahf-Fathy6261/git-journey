package user;
public class Quiz {

    String question;
    String optionA;
    String optionB;
    String optionC;
    String optionD;
    String correctAnswer;
    String explanation;   // why the correct answer is right (typed by the teacher)

    public Quiz(String question,
                        String optionA,
                        String optionB,
                        String optionC,
                        String optionD,
                        String correctAnswer,
                        String explanation) {

        this.question = question;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
    }

    public void displayQuestion() {

        System.out.println(question);
        System.out.println("A. " + optionA);
        System.out.println("B. " + optionB);
        System.out.println("C. " + optionC);
        System.out.println("D. " + optionD);
    }
}

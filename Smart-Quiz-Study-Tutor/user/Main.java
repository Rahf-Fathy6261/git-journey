/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package user;


import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        Teacher teacher = new Teacher("teacher", "123");
        Student student = new Student("student", "123");

        Quiz[] questions = new Quiz[100];

        int questionCount = 0;
        int choice;
        int lastScore = -1;
        int lastTotal = 0;

        do {

            System.out.println("\n===== QUIZ APPLICATION =====");
            System.out.println("1. Teacher Login");
            System.out.println("2. Student Login");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            if (sc.hasNextInt()) {
                choice = sc.nextInt();
                sc.nextLine();
            } else {
                System.out.println("Please enter a number.");
                sc.nextLine();
                choice = 0;
            }

            if (choice == 1) {

                System.out.print("Username: ");
                String username = sc.nextLine();

                System.out.print("Password: ");
                String password = sc.nextLine();

                if (teacher.login(username, password)) {

                    System.out.println("Login Successful!");

                    int option;

                    do {

                        teacher.showMenu();

                        System.out.print("Enter choice: ");

                        if (sc.hasNextInt()) {
                            option = sc.nextInt();
                            sc.nextLine();
                        } else {
                            System.out.println("Please enter a number.");
                            sc.nextLine();
                            option = 0;
                        }

                        if (option == 1) {

                            if (questionCount < questions.length) {

                                System.out.print("Enter question: ");
                                String q = sc.nextLine();

                                System.out.print("Option A: ");
                                String a = sc.nextLine();

                                System.out.print("Option B: ");
                                String b = sc.nextLine();

                                System.out.print("Option C: ");
                                String c = sc.nextLine();

                                System.out.print("Option D: ");
                                String d = sc.nextLine();

                                System.out.print("Correct answer (A/B/C/D): ");
                                String answer = sc.nextLine().trim();

                                if (answer.equalsIgnoreCase("A")
                                        || answer.equalsIgnoreCase("B")
                                        || answer.equalsIgnoreCase("C")
                                        || answer.equalsIgnoreCase("D")) {

                                    System.out.print("Enter explanation: ");
                                    String explanation = sc.nextLine();

                                    questions[questionCount] = new Quiz(
                                            q, a, b, c, d,
                                            answer.toUpperCase(),
                                            explanation);

                                    questionCount++;

                                    System.out.println("Question added!");

                                } else {

                                    System.out.println("Invalid answer!");

                                }

                            } else {

                                System.out.println("Question storage is full.");

                            }

                        } else if (option == 2) {

                            if (questionCount == 0) {

                                System.out.println("No questions available.");

                            } else {

                                int i = 0;

                                while (i < questionCount) {

                                    System.out.println("\nQuestion " + (i + 1));
                                    questions[i].displayQuestion();

                                    i++;
                                }
                            }

                        } else if (option == 3) {

                            System.out.println("Logging out...");

                        } else {

                            System.out.println("Invalid choice!");

                        }

                    } while (option != 3);

                } else {

                    System.out.println("Invalid username or password!");

                }

            } else if (choice == 2) {

                System.out.print("Username: ");
                String username = sc.nextLine();

                System.out.print("Password: ");
                String password = sc.nextLine();

                if (student.login(username, password)) {

                    System.out.println("Login Successful!");

                    int studentOption;

                    do {

                        student.showMenu();

                        System.out.print("Enter choice: ");

                        if (sc.hasNextInt()) {
                            studentOption = sc.nextInt();
                            sc.nextLine();
                        } else {
                            System.out.println("Please enter a number.");
                            sc.nextLine();
                            studentOption = 0;
                        }

                        if (studentOption == 1) {

                            if (questionCount == 0) {

                                System.out.println("No questions available.");

                            } else {

                                int score = 0;
                                int i = 0;

                                while (i < questionCount) {

                                    System.out.println("\nQuestion " + (i + 1));
                                    questions[i].displayQuestion();

                                    System.out.print("Your answer (A/B/C/D): ");
                                    String answer = sc.nextLine().trim();

                                    if (!answer.equalsIgnoreCase("A")
                                            && !answer.equalsIgnoreCase("B")
                                            && !answer.equalsIgnoreCase("C")
                                            && !answer.equalsIgnoreCase("D")) {

                                        System.out.println(
                                                "Invalid answer! Please enter A, B, C or D.");

                                        continue;
                                    }

                                    if (answer.equalsIgnoreCase(
                                            questions[i].correctAnswer)) {

                                        System.out.println("Correct!");
                                        score++;

                                    } else {

                                        System.out.println("Wrong answer!");

                                        System.out.println("Correct answer: "
                                                + questions[i].correctAnswer);

                                        System.out.println("Explanation: "
                                                + questions[i].explanation);
                                    }

                                    i++;
                                }

                                lastScore = score;
                                lastTotal = questionCount;

                                System.out.println("\n===== QUIZ RESULT =====");
                                System.out.println("Your score: "
                                        + score + "/" + questionCount);

                            }

                        } else if (studentOption == 2) {

                            if (lastScore == -1) {

                                System.out.println(
                                        "You have not completed a quiz yet.");

                            } else {

                                System.out.println("===== YOUR SCORE =====");

                                System.out.println("Your latest score: "
                                        + lastScore + "/" + lastTotal);

                            }

                        } else if (studentOption == 3) {

                            System.out.println("Logging out...");

                        } else {

                            System.out.println("Invalid choice!");

                        }

                    } while (studentOption != 3);

                } else {

                    System.out.println("Invalid username or password!");

                }

            } else if (choice == 3) {

                System.out.println("Exiting program...");

            } else {

                System.out.println("Invalid choice!");

            }

        } while (choice != 3);

        sc.close();
    }
}
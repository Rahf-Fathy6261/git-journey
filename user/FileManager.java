package user;

import java.io.*;

// ===============================
// FILE MANAGER (Part 2)
// Saves questions and scores to .txt files and loads them back.
//
// CHANGED from the first version: loadQuestions() no longer uses ArrayList,
// because the project rules say "no Java Collections, plain arrays only".
// It now fills a plain Quiz[] array and returns how many it loaded.
// ===============================
public class FileManager {

    // questions.txt, one question per line:
    // question|optionA|optionB|optionC|optionD|correctAnswer|explanation
    public static void saveQuestions(Quiz[] questions, int questionCount) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("questions.txt"))) {
            for (int i = 0; i < questionCount; i++) {
                Quiz q = questions[i];
                pw.println(q.question + "|" + q.optionA + "|" + q.optionB
                        + "|" + q.optionC + "|" + q.optionD
                        + "|" + q.correctAnswer + "|" + q.explanation);
            }
        } catch (IOException e) {
            System.out.println("Save questions failed: " + e.getMessage());
        }
    }

    // Reads questions.txt into the array and returns how many were loaded.
    public static int loadQuestions(Quiz[] questions) {
        int count = 0;
        File f = new File("questions.txt");
        if (!f.exists()) return 0;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null && count < questions.length) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                if (p.length < 6) continue;
                // Old lines have no explanation (only 6 parts), so use "" for them
                String explanation = "";
                if (p.length >= 7) {
                    explanation = p[6];
                }
                questions[count] = new Quiz(p[0], p[1], p[2], p[3], p[4], p[5], explanation);
                count++;
            }
        } catch (IOException e) {
            System.out.println("Load questions failed: " + e.getMessage());
        }
        return count;
    }

    // score.txt, one line per finished quiz: username,score,total
    public static void saveScore(String username, int score, int total) {
        try (FileWriter fw = new FileWriter("score.txt", true)) {
            fw.write(username + "," + score + "," + total + "\n");
        } catch (IOException e) {
            System.out.println("Save score failed: " + e.getMessage());
        }
    }

    // Returns the latest score of this user, e.g. "2/3", or null if none.
    public static String loadScore(String username) {
        File f = new File("score.txt");
        if (!f.exists()) return null;
        String result = null;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length >= 3 && p[0].equals(username)) {
                    result = p[1] + "/" + p[2];
                }
            }
        } catch (IOException e) {
            return null;
        }
        return result;
    }
}

package user;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

// ===============================
// AI TUTOR (AI feature - Track 1: "Explain incorrect answers")
//
// When a student gets a question wrong (or skips it), this class sends the
// question, the options, the student's answer and the correct answer to
// Google's Gemini AI, and gets back a short explanation for the student.
//
// How it works:
//   1. Read the API key from ai_key.txt
//   2. Build a "prompt" (the message we send to the AI)
//   3. Send it to Gemini over the internet (HTTP POST, JSON text)
//   4. Take the AI's answer out of the JSON reply
// If anything goes wrong, it throws AIServiceException (our custom exception).
// ===============================
public class AITutor {

    // The Gemini model and web address we send the question to (free tier model)
    static String apiUrl =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.7-flash:generateContent";

    // The file that holds the API key (in the same folder as questions.txt)
    static String keyFile = "ai_key.txt";

    // ---------- MAIN METHOD: ask the AI to explain one question ----------
    public static String askAI(Quiz q, String studentAnswer) throws AIServiceException {
        String key = loadApiKey();
        String prompt = buildPrompt(q, studentAnswer);
        String requestJson = "{\"contents\":[{\"parts\":[{\"text\":\"" + toJson(prompt) + "\"}]}]}";

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .timeout(Duration.ofSeconds(40))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", key)
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            checkStatus(response.statusCode());
            return readAnswer(response.body());

        } catch (java.net.http.HttpTimeoutException e) {
            throw new AIServiceException("the AI took too long to answer - try again");
        } catch (IOException e) {
            throw new AIServiceException("could not connect - check your internet");
        } catch (InterruptedException e) {
            throw new AIServiceException("the request was stopped");
        } catch (IllegalArgumentException e) {
            throw new AIServiceException("the API key or web address is not valid");
        }
    }

    // ---------- STEP 1: read the key from ai_key.txt ----------
    private static String loadApiKey() throws AIServiceException {
        File f = new File(keyFile);
        if (!f.exists()) {
            throw new AIServiceException("no API key - put your key in ai_key.txt");
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String key = br.readLine();
            if (key == null || key.trim().isEmpty() || key.contains("PASTE")) {
                throw new AIServiceException("no API key - put your key in ai_key.txt");
            }
            return key.trim();
        } catch (IOException e) {
            throw new AIServiceException("could not read ai_key.txt");
        }
    }

    // ---------- STEP 2: the message we send to the AI ----------
    private static String buildPrompt(Quiz q, String studentAnswer) {
        String prompt = "You are a friendly tutor helping a beginner student.\n"
                + "Question: " + q.question + "\n"
                + "A. " + q.optionA + "\n"
                + "B. " + q.optionB + "\n"
                + "C. " + q.optionC + "\n"
                + "D. " + q.optionD + "\n";

        if (studentAnswer.isEmpty()) {
            prompt = prompt + "The student did not answer this question.\n";
        } else {
            prompt = prompt + "The student chose: " + studentAnswer + ". "
                    + optionText(q, studentAnswer) + "\n";
        }
        prompt = prompt + "The correct answer is: " + q.correctAnswer + ". "
                + optionText(q, q.correctAnswer) + "\n";
        if (q.explanation != null && !q.explanation.isEmpty()) {
            prompt = prompt + "The teacher's explanation: " + q.explanation + "\n"
                    + "The student has already read it, so explain it in a different way"
                    + " (for example with a small example).\n";
        }
        prompt = prompt + "In 2 or 3 short, simple sentences, explain why the correct answer is right";
        if (!studentAnswer.isEmpty()) {
            prompt = prompt + " and why the student's choice is wrong";
        }
        prompt = prompt + ". Use plain text only: no markdown, no bullet points.";
        return prompt;
    }

    // ---------- STEP 3: turn the web reply code into a clear error ----------
    private static void checkStatus(int status) throws AIServiceException {
        if (status == 200) return; // 200 = OK
        if (status == 400 || status == 401 || status == 403) {
            throw new AIServiceException("the API key is not valid");
        }
        if (status == 404) {
            throw new AIServiceException("AI model not found - check the model name in AITutor.java");
        }
        if (status == 429) {
            throw new AIServiceException("too many requests - wait a minute and try again");
        }
        throw new AIServiceException("the AI service had a problem (code " + status + ")");
    }

    // ---------- STEP 4: take the AI's text out of the JSON reply ----------
    // The reply looks like: {"candidates":[{"content":{"parts":[{"text":"...answer..."}]}}]}
    private static String readAnswer(String json) throws AIServiceException {
        int candidates = json.indexOf("\"candidates\"");
        int textKey = json.indexOf("\"text\"", Math.max(candidates, 0));
        if (candidates == -1 || textKey == -1) {
            throw new AIServiceException("the AI did not give an answer");
        }
        int colon = json.indexOf(':', textKey);
        int start = json.indexOf('"', colon + 1) + 1; // first letter of the answer

        StringBuilder answer = new StringBuilder();
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"') {
                break;                         // closing quote = end of the answer
            }
            if (c == '\\' && i + 1 < json.length()) {
                i++;                           // a special character like \n or \"
                char next = json.charAt(i);
                if (next == 'n') {
                    answer.append('\n');
                } else if (next == 't') {
                    answer.append(' ');
                } else if (next == 'u' && i + 4 < json.length()) {
                    answer.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16));
                    i = i + 4;
                } else if (next != 'r') {
                    answer.append(next);       // \" becomes "  and  \\ becomes \
                }
            } else {
                answer.append(c);
            }
        }
        String text = answer.toString().replace("**", "").trim();
        if (text.isEmpty()) {
            throw new AIServiceException("the AI gave an empty answer");
        }
        return text;
    }

    // ---------- BACKUP: a simple tip when the AI is not available ----------
    public static String basicTip(Quiz q, String studentAnswer) {
        String correct = q.correctAnswer + ". " + optionText(q, q.correctAnswer);
        if (studentAnswer.isEmpty()) {
            return "You did not answer this question. The correct answer is " + correct
                    + ". Next time, pick the answer you think is closest - you can use"
                    + " Back to check your answers before you finish.";
        }
        return "You chose " + studentAnswer + ". " + optionText(q, studentAnswer)
                + ", but the correct answer is " + correct
                + ". Read the question again and compare these two options carefully.";
    }

    // ---------- HELPERS ----------

    // Gets the text of option "A", "B", "C" or "D"
    private static String optionText(Quiz q, String letter) {
        if (letter.equalsIgnoreCase("A")) return q.optionA;
        if (letter.equalsIgnoreCase("B")) return q.optionB;
        if (letter.equalsIgnoreCase("C")) return q.optionC;
        if (letter.equalsIgnoreCase("D")) return q.optionD;
        return "";
    }

    // Makes text safe to put inside JSON quotes (e.g. " becomes \")
    private static String toJson(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"') {
                sb.append("\\\"");
            } else if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c == '\r') {
                sb.append("\\r");
            } else if (c == '\t') {
                sb.append("\\t");
            } else if (c < 32) {
                sb.append(String.format("\\u%04x", (int) c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}

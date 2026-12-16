# Smart Quiz & Study Tutor

WIX1002 Fundamentals of Programming hackathon project by the **DP group** (Track 1: Student Learning & Education), Universiti Malaya, December 2026.

A Java Swing quiz app. Teachers add questions; students sign in, take the quiz, get their score with an error analysis, and can ask an AI tutor (Google Gemini) to explain what they got wrong.

## Run it

You need Java JDK 11 or newer (`javac -version`).

- **Windows:** double-click `run.bat`.
- **Any system:**
  ```
  javac -encoding UTF-8 user/*.java user/ui/*.java
  java user.LoginScreen
  ```

Demo accounts: teacher `teacher` / `123`, student `student` / `123`.

## AI tutor (optional)

Put a Gemini API key from https://aistudio.google.com in `ai_key.txt`. Without a key the app still works and shows a basic tip instead.
**Never commit a real key**: put the placeholder text back before you push.

## What is where

| Path | What it holds |
|---|---|
| `user/` | The app: users, quiz, scoring (`QuizScorer`), file saving (`FileManager`), screens, AI tutor, exceptions |
| `user/ui/` | The design: colours, fonts, buttons, cards, icons, pop-ups |
| `questions.txt` | Questions: `question|A|B|C|D|correctAnswer|explanation` |
| `score.txt` | Saved scores: `username,score,total` |
| `fonts/` | Poppins (SIL Open Font License, see `fonts/OFL.txt`) |

See `README.txt` for the original instructions.

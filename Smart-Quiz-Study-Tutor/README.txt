SMART QUIZ & STUDY TUTOR  -  WIX1002 DP Group  (Track 1)
=========================================================

WHAT YOU NEED
  - Java JDK 11 or newer (check: open a terminal and type  javac -version)
  - Nothing else. The fonts are in the "fonts" folder.

HOW TO RUN (Windows)
  1. Open the QuizApp folder.
  2. Double-click  run.bat
  3. The Smart Quiz window opens.

  Or in a terminal (e.g. VS Code: Terminal > New Terminal):
     cd C:\Users\User\Desktop\QuizApp
     javac -encoding UTF-8 user\*.java user\ui\*.java
     java user.LoginScreen

  In VS Code: File > Open Folder > choose the QuizApp folder (the one with run.bat).
  Then open RunApp.java and press the Run (play) button. It compiles everything and starts the app.

DEMO ACCOUNTS
  Teacher:  teacher / 123      Student:  student / 123

AI TUTOR (optional)
  1. Go to aistudio.google.com, sign in, click "Get API key" > "Create API key".
  2. Open ai_key.txt, replace the text with your key, save.
  Without a key the app still works and shows a basic tip instead.
  Keep your key private - remove it from ai_key.txt before you share or submit the project.

DATA FILES (created/updated by the app)
  questions.txt  question|A|B|C|D|correctAnswer|explanation   (5 sample questions included)
  score.txt      username,score,total
  ai_key.txt     your Gemini API key

FOLDERS
  user\      the app: classes, screens, file saving, exceptions, AI tutor
  user\ui\   the design: colours, fonts, buttons, cards, icons, pop-ups
  fonts\     Poppins font (SIL Open Font License, see fonts\OFL.txt)

Dynamic Quiz App + Selenium Automation
-------------------------------------

Files:
- index.html, style.css, script.js : Frontend quiz app (no backend)
- pom.xml, src/main/java/com/example/QuizAutomation.java : Selenium automation (Java + WebDriverManager)

Setup:
1. Serve the frontend:
   python -m http.server 8080
   Open http://localhost:8080/index.html

2. Run Selenium automation:
   mvn compile
   mvn exec:java -Dexec.mainClass="com.example.QuizAutomation"

Artifacts:
- test-artifacts/: contains screenshots and test-log.txt

Notes:
- Edit QuizAutomation.baseUrl if using a different host/port.
- To run headless, uncomment headless option in ChromeOptions.

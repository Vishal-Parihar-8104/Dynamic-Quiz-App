package com.example;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.List;

public class QuizAutomation {

    private WebDriver driver;
    private WebDriverWait wait;
    private PrintWriter logWriter;
    private Path screenshotDir;

    public void setup() throws IOException {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        // options.addArguments("--headless=new"); // uncomment to run headless
        options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        screenshotDir = Paths.get("test-artifacts");
        Files.createDirectories(screenshotDir);
        logWriter = new PrintWriter(Files.newBufferedWriter(screenshotDir.resolve("test-log.txt"), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING));
    }

    public void teardown() {
        if (driver != null) driver.quit();
        if (logWriter != null) logWriter.close();
    }

    private void log(String msg) {
        System.out.println(msg);
        logWriter.println(msg);
        logWriter.flush();
    }

    private void takeScreenshot(String name) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dest = screenshotDir.resolve(name + ".png");
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            log("Saved screenshot: " + dest.toString());
        } catch (Exception e) {
            log("Failed to take screenshot: " + e.getMessage());
        }
    }

    public void runTest(String baseUrl) {
        try {
            // 1. Landing page
            driver.get(baseUrl);
            wait.until((ExpectedCondition<Boolean>) wd -> ((JavascriptExecutor) wd).executeScript("return document.readyState").equals("complete"));
            log("Opened URL: " + driver.getCurrentUrl());
            log("Title: " + driver.getTitle());
            takeScreenshot("landing");

            // 2. Start Quiz: click Start Quiz
            WebElement startBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("startBtn")));
            startBtn.click();
            log("Clicked Start Quiz");
            // Wait until first question is displayed
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("questionText")));
            takeScreenshot("after_start");

            // 3. For each question: select answer
            // We'll read the total number of questions by checking qIndex text or options list length assumptions
            for (int q = 0; ; q++) {
                // wait for question index to be visible
                WebElement qIndex = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("qIndex")));
                String qIndexText = qIndex.getText();
                log("On: " + qIndexText);
                takeScreenshot("question_" + (q+1));

                // list options
                List<WebElement> options = driver.findElements(By.cssSelector("#optionsList li"));
                log("Found options: " + options.size());

                // Example selection policy:
                // If this is question 1, select option index 2 (the "3" example from earlier) if available.
                int chooseIdx = 0;
                if (q == 0 && options.size() >= 3) {
                    chooseIdx = 2; // select the 3rd option (index 2) as per example
                } else {
                    chooseIdx = 1 < options.size() ? 1 : 0; // otherwise pick second option if present
                }

                // click chosen option
                WebElement chosen = options.get(chooseIdx);
                chosen.click();
                log("Selected option index: " + chooseIdx);
                takeScreenshot("selected_q" + (q+1));

                // Move next if Next button exists otherwise Submit
                WebElement nextBtn = driver.findElement(By.id("nextBtn"));
                // If it's last question, nextBtn might still be available — for safety, check qIndex text to know last
                // We derive question count from the qIndex text formatted "Question X / N"
                int total = 0, current = 0;
                try {
                    String[] parts = qIndexText.replace("Question","").trim().split("/");
                    if (parts.length == 2) {
                        current = Integer.parseInt(parts[0].trim());
                        total = Integer.parseInt(parts[1].trim());
                    }
                } catch (Exception ignored) {}
                if (total > 0 && current >= total) {
                    // last question: submit
                    WebElement submitBtn = driver.findElement(By.id("submitBtn"));
                    submitBtn.click();
                    log("Clicked Submit");
                    takeScreenshot("after_submit");
                    break;
                } else {
                    // click Next
                    nextBtn.click();
                    log("Clicked Next");
                    // small wait for next question to render
                    wait.until(ExpectedConditions.stalenessOf(options.get(0)));
                    // continue loop
                }
            }

            // 5. Score calculation - verify result page has elements
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("scorePercent")));
            String scoreText = driver.findElement(By.id("scorePercent")).getText();
            String correctText = driver.findElement(By.id("correctCount")).getText();
            String incorrectText = driver.findElement(By.id("incorrectCount")).getText();
            log("Score: " + scoreText + "%, Correct: " + correctText + ", Incorrect: " + incorrectText);
            takeScreenshot("result_summary");

            // Save a copy of page source as log
            Files.writeString(screenshotDir.resolve("result-page.html"), driver.getPageSource(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        } catch (Exception e) {
            log("Exception during test: " + e.getMessage());
            takeScreenshot("error");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws IOException {
        String baseUrl = "http://localhost:8080/index.html"; // change if needed
        QuizAutomation test = new QuizAutomation();
        try {
            test.setup();
            test.runTest(baseUrl);
        } finally {
            test.teardown();
        }
    }
}

package com.inkedinChatbot.LinkedinChatbot.service;

import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
@RequiredArgsConstructor
public class LinkedInBotService {

    private final EmailService emailService;

    private final String linkedInEmail = "";
    private final String linkedInPassword = "";

    public void runBot(List<String> queries) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-gpu", "--window-size=1920,1080");

        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            log.info("Navigating to LinkedIn login page...");
            driver.get("https://www.linkedin.com/login");

            WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));
            WebElement passwordInput = driver.findElement(By.id("password"));
            WebElement signInBtn = driver.findElement(By.xpath("//button[@type='submit']"));

            emailInput.sendKeys(linkedInEmail);
            passwordInput.sendKeys(linkedInPassword);
//            signInBtn.click();
//            log.info("Successfully logged in!");
//
//            Thread.sleep(3000); // Give time to settle after login

            signInBtn.click();

// wait for a known post‑login element (search box) to appear
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("input[placeholder='Search']")));
            log.info("Login successful, search box is visible.");

// small buffer
            Thread.sleep(1000);


            // Loop through each search query and scrape posts
            for (String query : queries) {
                searchAndScrapePosts(driver, wait, query);
            }

        } catch (Exception e) {
            log.error("An error occurred: {}", e.getMessage(), e);
        } finally {
            log.info("Driver quit and process ended.");
            driver.quit();
        }
    }

//    private void searchAndScrapePosts(WebDriver driver, WebDriverWait wait, String query) {
//        try {
//            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
////            String searchUrl = "https://www.linkedin.com/search/results/content/?keywords=" + encodedQuery + "&sortBy=%22date_posted%22";
////
////            log.info("Searching for jobs with query: {}", query);
////            driver.get(searchUrl);
//
//            String searchUrl =
//                    "https://www.linkedin.com/search/results/all/"
//                            + "?keywords=" + encodedQuery
//                            + "&sortBy=date_posted";
//            log.info("Search URL: {}", searchUrl);
//            driver.get(searchUrl);
//            log.info("Loaded URL now at: {}", driver.getCurrentUrl());
//
//
//            Thread.sleep(5000); // Allow time for the page to load
//
//            // Scroll to load dynamic content
//            for (int i = 0; i < 3; i++) {
//                ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight)");
//                Thread.sleep(3000); // Allow time for content to load
//            }
//
//            // Locate posts
////            List<WebElement> posts = driver.findElements(By.xpath("//div[contains(@class,'update-components-text') or contains(@class,'break-words')]"));
//            List<WebElement> posts = new WebDriverWait(driver, Duration.ofSeconds(15))
//                    .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
//                            By.xpath(
//                                    "//span[contains(@class,'break-words') and contains(@class,'tvm-parent-container')]/span[@dir='ltr']"
//                            )));
//
//            log.info("Scanning through LinkedIn posts for emails...");
//            if (posts.isEmpty()) {
//                log.warn("No posts found for query: {}", query);
//                return;
//            }
//
//            log.info("Number of posts found: {}", posts.size());
//
//            // Loop through each post and extract emails
//            for (int i = 0; i < posts.size(); i++) {
//                String postText = posts.get(i).getText().trim();
//                if (postText.isEmpty()) continue;
//
//                log.info("Post {}: {}", i + 1, postText);
//
//                // Match email addresses in the post text
//                Matcher matcher = Pattern.compile("[a-zA-Z0-9._%+-]+@(?!gmail\\.com)[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}")
//                        .matcher(postText);
//
//                while (matcher.find()) {
//                    String email = matcher.group();
//                    log.info("Found email: {}", email);
//
//                    // Check if the email was already contacted
//                    if (emailService.isAlreadySent(email)) {
//                        log.info("Skipping already contacted email: {}", email);
//                        continue;
//                    }
//
//                    log.info("Sending application to: {}", email);
//                    emailService.sendEmailWithResume(email); // Send the email
//                    emailService.markAsSent(email); // Mark the email as sent
//                }
//            }
//
//        } catch (Exception e) {
//            log.error("An error occurred while scraping posts for query: {}", query, e);
//        }
//    }


//private void searchAndScrapePosts(WebDriver driver, WebDriverWait wait, String query) {
//    try {
//        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
//        String searchUrl = "https://www.linkedin.com/search/results/content/?keywords=" + encodedQuery + "&sortBy=date_posted";
//        log.info("Search URL: {}", searchUrl);
//        driver.get(searchUrl);
//
//        // Wait for posts to load
//        new WebDriverWait(driver, Duration.ofSeconds(15))
//                .until(ExpectedConditions.presenceOfElementLocated(
//                        By.xpath("//div[contains(@class, 'update-components-text')]")
//                ));
//
//        // Scroll to load more posts
//        for (int i = 0; i < 5; i++) {
//            ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight)");
//            Thread.sleep(2000);
//        }
//
//        // Fetch posts
//        List<WebElement> posts = driver.findElements(
//                By.xpath("//div[contains(@class, 'update-components-text')]//span[@dir='ltr']")
//        );
//
//        log.info("Number of posts found: {}", posts.size());
//        for (int i = 0; i < posts.size(); i++) {
//            String postText = posts.get(i).getText().trim();
//            if (postText.isEmpty()) continue;
//
//            log.info("Post {}: {}", i + 1, postText);
//
//            // Match email addresses in the post text
//            Matcher matcher = Pattern.compile("[a-zA-Z0-9._%+-]+@(?!gmail\\.com)[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}")
//                    .matcher(postText);
//
//            while (matcher.find()) {
//                String email = matcher.group();
//                log.info("Found email: {}", email);
//
//                // Check if the email was already contacted
//                if (emailService.isAlreadySent(email)) {
//                    log.info("Skipping already contacted email: {}", email);
//                    continue;
//                }
//
//                log.info("Sending application to: {}", email);
//                emailService.sendEmailWithResume(email); // Send the email
//                emailService.markAsSent(email); // Mark the email as sent
//            }
//        }
//
//    } catch (Exception e) {
//        log.error("Error in searchAndScrapePosts: {}", e.getMessage(), e);
//    }
//}


//private void searchAndScrapePosts(WebDriver driver, WebDriverWait wait, String query) {
//    try {
//        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
//        String searchUrl = "https://www.linkedin.com/search/results/content/?keywords=" + encodedQuery + "&sortBy=date_posted";
//        log.info("Search URL: {}", searchUrl);
//        driver.get(searchUrl);
//
//        // Wait for posts to load
//        new WebDriverWait(driver, Duration.ofSeconds(15))
//                .until(ExpectedConditions.presenceOfElementLocated(
//                        By.xpath("//div[contains(@class, 'feed-shared-update-v2__description')]")
//                ));
//
//        // Scroll to load more posts
//        for (int i = 0; i < 5; i++) {
//            ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight)");
//            Thread.sleep(2000);
//        }
//
//        // Fetch posts AFTER scrolling
//        List<WebElement> posts = driver.findElements(
//                By.xpath("//div[contains(@class, 'feed-shared-update-v2__description')]//span[@dir='ltr']")
//        );
//
//        log.info("Number of posts found: {}", posts.size());
//        for (int i = 0; i < posts.size(); i++) {
//            String postText = posts.get(i).getText().trim();
//            if (postText.isEmpty()) continue;
//
//            log.info("Post {}: {}", i + 1, postText);
//
////            // Match emails (exclude Gmail/Googlemail)
////            Matcher matcher = Pattern.compile(
////                    "[a-zA-Z0-9._%+-]+@(?!(gmail|googlemail)\\.com)[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}",
////                    Pattern.CASE_INSENSITIVE
////            ).matcher(postText);
//
//            // Match emails (exclude ONLY Gmail)
//            Matcher matcher = Pattern.compile(
//                    "[a-zA-Z0-9._%+-]+@(?!gmail\\.com)[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}",
//                    Pattern.CASE_INSENSITIVE
//            ).matcher(postText);
//
//            while (matcher.find()) {
//                String email = matcher.group().toLowerCase();
//                log.info("Found email: {}", email);
//
//                if (emailService.isAlreadySent(email)) {
//                    log.info("Skipping already contacted email: {}", email);
//                    continue;
//                }
//
//                log.info("Sending application to: {}", email);
//                emailService.sendEmailWithResume(email);
//                emailService.markAsSent(email);
//            }
//        }
//
//    } catch (Exception e) {
//        log.error("Error in searchAndScrapePosts: {}", e.getMessage(), e);
//    }
//}


//private void searchAndScrapePosts(WebDriver driver, WebDriverWait wait, String query) {
//    try {
//        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
//        String searchUrl = "https://www.linkedin.com/search/results/content/?keywords=" + encodedQuery
//                + "&sortBy=date_posted"
//                + "&f_TPR=r604800"; // Past week filter
//        log.info("Search URL: {}", searchUrl);
//        driver.get(searchUrl);
//
//        // Wait for posts to load
//        new WebDriverWait(driver, Duration.ofSeconds(15))
//                .until(ExpectedConditions.presenceOfElementLocated(
////                        By.xpath("//div[contains(@class, 'update-components-text')]")
//                        By.xpath("//div[contains(@class, 'feed-shared-update-v2__description')]")
//                ));
//
//        // Scroll and load posts
//        for (int i = 0; i < 5; i++) {
//            ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight)");
//            Thread.sleep(3000);
//        }
//
//        // Fetch posts after scrolling
//        List<WebElement> posts = driver.findElements(
//                By.xpath("//div[contains(@class, 'update-components-text')]//span[@dir='ltr']")
//        );
//
//        log.info("Number of posts found: {}", posts.size());
//        for (int i = 0; i < posts.size(); i++) {
//            String postText = posts.get(i).getText().trim();
//            if (postText.isEmpty()) continue;
//
//            log.info("Post {}: {}", i + 1, postText);
//
//            // Match emails (exclude Gmail)
//            Matcher matcher = Pattern.compile(
//                    "[a-zA-Z0-9._%+-]+@(?!gmail\\.com)[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}",
//                    Pattern.CASE_INSENSITIVE
//            ).matcher(postText);
//
//            boolean found = false;
//            while (matcher.find()) {
//                found = true;
//                String email = matcher.group().toLowerCase();
//                log.info("Found email: {}", email);
//
//                if (emailService.isAlreadySent(email)) {
//                    log.info("Skipping already contacted email: {}", email);
//                    continue;
//                }
//
//                log.info("Sending application to: {}", email);
//                emailService.sendEmailWithResume(email);
//                emailService.markAsSent(email);
//            }
//            if (!found) {
//                log.info("No valid emails found in this post.");
//            }
//        }
//    } catch (Exception e) {
//        log.error("Error in searchAndScrapePosts: {}", e.getMessage(), e);
//    }
//}



//private void searchAndScrapePosts(WebDriver driver, WebDriverWait wait, String query) {
//    try {
//        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
//        String searchUrl = "https://www.linkedin.com/search/results/content/"
//                + "?keywords=" + encodedQuery
//                + "&sortBy=date_posted"                // Sort by: Latest
//                + "&f_TPR=r604800"                     // Date posted: Past week
//                + "&f_TP=16514";                       // Explicit "Past week" filter
//        log.info("Search URL: {}", searchUrl);
//        driver.get(searchUrl);
//
//        // Wait for filters to apply and posts to load
//        new WebDriverWait(driver, Duration.ofSeconds(20))
//                .until(ExpectedConditions.presenceOfElementLocated(
//                        By.xpath("//div[contains(@class, 'feed-shared-update-v2__description')]")
//                ));
//
//        // Scroll to load all posts
//        for (int i = 0; i < 7; i++) {
//            ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight)");
//            Thread.sleep(4000); // Longer wait for dynamic content
//        }
//
//        // Fetch posts after scrolling
//        List<WebElement> posts = driver.findElements(
//                By.xpath("//div[contains(@class, 'feed-shared-update-v2__description')]//span[@dir='ltr']")
//        );
//
//        log.info("Number of posts found: {}", posts.size());
//        if (posts.isEmpty()) {
//            log.warn("No posts found for query: {}", query);
//            return;
//        }
//
//        // Process all posts
//        for (int i = 0; i < posts.size(); i++) {
//            WebElement post = posts.get(i);
//            String postText = post.getText().trim();
//            if (postText.isEmpty()) {
//                log.info("Post {}: Empty text. Skipping.", i + 1);
//                continue;
//            }
//            log.info("Post {}: {}", i + 1, postText);
//
//            // Extract emails (exclude Gmail)
//            Matcher matcher = Pattern.compile(
//                    "[a-zA-Z0-9._%+-]+@(?!gmail\\.com)[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}",
//                    Pattern.CASE_INSENSITIVE
//            ).matcher(postText);
//
//            boolean found = false;
//            while (matcher.find()) {
//                found = true;
//                String email = matcher.group().toLowerCase();
//                log.info("Found email: {}", email);
//
//                if (emailService.isAlreadySent(email)) {
//                    log.info("Skipping already contacted email: {}", email);
//                    continue;
//                }
//
//                log.info("Sending application to: {}", email);
//                emailService.sendEmailWithResume(email);
//                emailService.markAsSent(email);
//            }
//            if (!found) {
//                log.info("No valid emails found in this post.");
//            }
//        }
//    } catch (Exception e) {
//        log.error("Error in searchAndScrapePosts: {}", e.getMessage(), e);
//    }
//}



private void searchAndScrapePosts(WebDriver driver, WebDriverWait wait, String query) {
    try {
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String searchUrl = "https://www.linkedin.com/search/results/content/"
                + "?keywords=" + encodedQuery
                + "&datePosted=%22past-week%22"
                + "&sortBy=%22date_posted%22";
        log.info("Search URL: {}", searchUrl);
        driver.get(searchUrl);

        // Wait for posts to load
        new WebDriverWait(driver, Duration.ofSeconds(20))
                .until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//div[contains(@class, 'feed-shared-update-v2__description')]")
                ));

        // Scroll to load ALL posts (7 times with longer waits)
        for (int i = 0; i < 7; i++) {
            ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight)");
            Thread.sleep(4000); // Increased wait time
        }

        // Fetch posts after scrolling
        List<WebElement> posts = driver.findElements(
                By.xpath("//div[contains(@class, 'feed-shared-update-v2__description')]//span[@dir='ltr']")
        );

        log.info("Number of posts found: {}", posts.size());
        if (posts.isEmpty()) {
            log.warn("No posts found for query: {}", query);
            return;
        }

        // Process ALL posts
        for (int i = 0; i < posts.size(); i++) {
            WebElement post = posts.get(i);
            String postText = post.getText().trim();
            if (postText.isEmpty()) {
                log.info("Post {}: Empty text. Skipping.", i + 1);
                continue;
            }
            log.info("Post {}: {}", i + 1, postText);

            // Extract emails (exclude Gmail)
            Matcher matcher = Pattern.compile(
                    "[a-zA-Z0-9._%+-]+@(?!gmail\\.com)[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}",
                    Pattern.CASE_INSENSITIVE
            ).matcher(postText);

            boolean found = false;
            while (matcher.find()) {
                found = true;
                String email = matcher.group().toLowerCase();
                log.info("Found email: {}", email);

                if (emailService.isAlreadySent(email)) {
                    log.info("Skipping already contacted email: {}", email);
                    continue;
                }

                log.info("Sending application to: {}", email);
                emailService.sendEmailWithResume(email);
                emailService.markAsSent(email);
            }
            if (!found) {
                log.info("No valid emails found in this post.");
            }
        }
    } catch (Exception e) {
        log.error("Error in searchAndScrapePosts: {}", e.getMessage(), e);
    }
}
}

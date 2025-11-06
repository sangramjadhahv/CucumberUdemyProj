package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;

public class TestBase {

    // ThreadLocal to make WebDriver instances thread-safe when tests run in parallel
    private static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    public WebDriver WebDriverManager() throws IOException {
        FileInputStream fis = new FileInputStream(System.getProperty("user.dir") + "//src//test//resources//global.properties");
        Properties prop = new Properties();
        prop.load(fis);
        String url = prop.getProperty("QAUrl");
        String browser_properties = prop.getProperty("browser");
        String browser_maven = System.getProperty("browser");

        String browser = browser_maven != null ? browser_maven : browser_properties;

        if (tlDriver.get() == null) {
            if (browser.equalsIgnoreCase("chrome")) {
                System.setProperty("webdriver.chrome.driver", "src/test/resources/chromedriver.exe");
                ChromeOptions options = new ChromeOptions();
                // Fix: allow remote origins so ChromeDriver/Chromium/CDP connections don't return 403
                options.addArguments("--remote-allow-origins=*");
                tlDriver.set(new ChromeDriver(options));
            } else if (browser.equalsIgnoreCase("firefox")) {
                System.setProperty("webdriver.gecko.driver", "src/test/resources/geckodriver.exe");
                tlDriver.set(new FirefoxDriver());
            } else {
                throw new IllegalStateException("Unsupported browser: " + browser);
            }

            tlDriver.get().manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            tlDriver.get().get(url);
        }

        return tlDriver.get();
    }

    // Convenience method to quit the browser for the current thread
    public void quitDriver() {
//        if (tlDriver.get() != null) {
//            tlDriver.get().quit();
//            tlDriver.remove();
//        }
    }

}

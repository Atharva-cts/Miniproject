package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ResultsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By flightsFound   = By.xpath("//div[contains(@class,'flightNumber')]/span");
    private final By flightRows     = By.xpath("//tbody[contains(@class,'flightListDetiles')]//tr[contains(@class,'main')]");
    private final By airlineName    = By.xpath(".//td[contains(@class,'airline')]//div[contains(@class,'name')]");
    private final By departTime     = By.xpath(".//td[contains(@class,'depart')]//div[contains(@class,'time')]");
    private final By priceAmount    = By.xpath(".//td[contains(@class,'price')]//span[contains(@class,'amount')]");

    public ResultsPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    private void switchToLatestWindow() {
        String current = driver.getWindowHandle();
        Set<String> handles = driver.getWindowHandles();
        if (handles.size() > 1) {
            for (String h : handles) if (!h.equals(current)) { driver.switchTo().window(h); break; }
        }
    }

    private void waitForResultsPage() {
        switchToLatestWindow();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(20))
                    .until(ExpectedConditions.or(
                            ExpectedConditions.presenceOfElementLocated(flightRows),
                            ExpectedConditions.presenceOfElementLocated(flightsFound)
                    ));
        } catch (TimeoutException ignored) { }
    }

    public List<FlightRow> getAllFlights() {
        waitForResultsPage();
        List<WebElement> rows = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(flightRows));
        List<FlightRow> flights = new ArrayList<>();
        for (WebElement row : rows) {
            String airline = row.findElement(airlineName).getText().trim();
            String departure = row.findElement(departTime).getText().trim();
            String price = row.findElement(priceAmount).getText().trim();
            flights.add(new FlightRow(airline, departure, price));
        }
        return flights;
    }

    public static class FlightRow {
        public final String airline;
        public final String departure;
        public final String price;
        public FlightRow(String airline, String departure, String price) {
            this.airline = airline;
            this.departure = departure;
            this.price = price;
        }
    }
}
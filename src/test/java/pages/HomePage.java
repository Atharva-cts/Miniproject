package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import  java.util.*;
import java.time.*;
public class HomePage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Dropdowns
    private final By fromDropdown   = By.xpath("//div[contains(@class,'selection dropdown') and contains(@class,'from-0')]");
    private final By toDropdown     = By.xpath("//div[contains(@class,'selection dropdown') and contains(@class,'to-0')]");

    // Options (data-value): Chennai (MAA)=932, Bengaluru (BLR)=2463
    private final By fromChennaiOption   = By.xpath("//div[contains(@class,'from-0')]//div[contains(@class,'item')][@data-value='932']");
    private final By toBengaluruOption   = By.xpath("//div[contains(@class,'to-0')]//div[contains(@class,'item')][@data-value='2463']");
    // Fallbacks by text
    private final By fromChennaiByText   = By.xpath("//div[contains(@class,'from-0')]//div[contains(@class,'item')][contains(normalize-space(.),'Chennai (MAA)')]");
    private final By toBengaluruByText   = By.xpath("//div[contains(@class,'to-0')]//div[contains(@class,'item')][contains(normalize-space(.),'Bengaluru (BLR)')]");

    // Datepicker
    private final By departDropdown = By.xpath("//div[contains(@class,'selection dropdown') and contains(@class,'datepicker') and contains(@class,'depart-0')]");
    private final By nextMonthArrow = By.cssSelector(".ui.calendar.twomonth .month .right");
    private final By nextMonthDay   = By.xpath("(//div[contains(@class,'twomonth')]//div[contains(@class,'eight wide column')])[2]//a[@class='day' and text()='5']");
    // Button
    // Passengers (Adults, Children spinners: 1st and 2nd spinner blocks)
    private final By adultsInc   = By.xpath("(//div[contains(@class,'spinner') and contains(@class,'input')])[1]//div[contains(@class,'inc')]");
    private final By childrenInc = By.xpath("(//div[contains(@class,'spinner') and contains(@class,'input')])[2]//div[contains(@class,'inc')]");

    // Search button and open menus
    private final By searchButton = By.xpath("//button[contains(@class,'HomeButton')]");
    private final By visibleMenus = By.xpath("//div[contains(@class,'menu') and contains(@class,'visible')]");

    public HomePage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public HomePage open() {
        driver.get("https://www.cheapticket.in/");
        return this;
    }

    public HomePage setFromChennai() {
        openDropdown(fromDropdown);
        clickOptionWithFallback(fromChennaiOption, fromChennaiByText);
        return this;
    }

   public HomePage setToBengaluru() {
        openDropdown(toDropdown);
        clickOptionWithFallback(toBengaluruOption, toBengaluruByText);
        return this;
    }


    public HomePage pickDepartureDay(String dayText, boolean nextMonth) {
        // Close any open menus/spinners that might overlay the calendar
        closeOpenMenus();

        // Open departure calendar
        wait.until(ExpectedConditions.elementToBeClickable(departDropdown)).click();

        // If you need the next month for departure, click the arrow once
        if (nextMonth) {
            WebElement arrow = wait.until(ExpectedConditions.presenceOfElementLocated(nextMonthArrow));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", arrow);
        }

        // Always select from the first (left) month column = departure
        WebElement day = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("(//div[contains(@class,'ui calendar twomonth')]//div[contains(@class,'eight wide column')])[1]//a[@class='day' and normalize-space(text())='" + dayText + "']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", day);

        return this;
    }

    public HomePage setPassengers(int adults, int children) {
        // defaults: adults=1, children=0; increment as needed
        for (int i = 1; i < adults; i++) {
            wait.until(ExpectedConditions.elementToBeClickable(adultsInc)).click();
        }
        for (int i = 0; i < children; i++) {
            wait.until(ExpectedConditions.elementToBeClickable(childrenInc)).click();
        }
        return this;
    }



    public ResultsPage search() {
        closeOpenMenus();
        WebElement btn = wait.until(ExpectedConditions.visibilityOfElementLocated(searchButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(btn)).click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }
        return new ResultsPage(driver, wait);
    }

    // Helpers
    private void openDropdown(By dropdown) {
        WebElement dd = wait.until(ExpectedConditions.elementToBeClickable(dropdown));
        new Actions(driver).moveToElement(dd).click().perform();
        //wait.until(ExpectedConditions.visibilityOfNestedElementsLocatedBy(dd, By.className("menu")));
    }

    private void clickOptionWithFallback(By primary, By fallback) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(primary)).click();
            return;
        } catch (Exception ignored) { }
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(fallback));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    private void closeOpenMenus() {
        try {
            new Actions(driver).sendKeys(Keys.ESCAPE).perform();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(visibleMenus));
        } catch (Exception ignored) { }
    }
}
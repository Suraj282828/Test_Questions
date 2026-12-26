package Selenium_Revision;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.*;

public class EmployeeDirectoryTest {

    WebDriver driver;
    WebDriverWait wait;

    String url = System.getProperty(
        "app.url",
        "https://your-test-application-url"
    );

    @BeforeMethod
    public void setup() {

        driver = new ChromeDriver();

        wait = new WebDriverWait(
            driver, Duration.ofSeconds(10)
        );

        driver.manage().window().maximize();

        driver.get(url);
    }

    // Helper methods

    public WebElement element(String id) {

        return wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='" + id + "']")
            )
        );
    }

    public void selectTeam(String team) {

        Select select = new Select(
            element("team")
        );

        select.selectByValue(team);
    }

    public void applyFilter() {

        element("apply-filters").click();
    }

    public List<String> getNames() {

        wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='result-count']")
            )
        );

        List<WebElement> employees = driver.findElements(
            By.cssSelector("[data-testid='employee-name']")
        );

        List<String> names = new ArrayList<>();

        for (WebElement employee : employees) {
            names.add(employee.getText());
        }

        return names;
    }

    public int getCount() {

        String count = element("result-count").getText();

        return Integer.parseInt(count);
    }

    // TEST CASE 1

    @Test
    public void searchAndTeamFilterTest() {

        element("search").sendKeys(" RAO ");

        selectTeam("qa");

        applyFilter();

        List<String> actualNames = getNames();

        List<String> expectedNames =
            Arrays.asList("Asha Rao");

        Assert.assertEquals(
            actualNames, expectedNames
        );

        Assert.assertEquals(getCount(), 1);
    }

    // TEST CASE 2

    @Test
    public void resetFilterTest() {

        element("search").sendKeys("zzz");

        selectTeam("devops");

        applyFilter();

        Assert.assertEquals(getNames().size(), 0);

        Assert.assertEquals(getCount(), 0);

        Assert.assertEquals(
            element("empty-state").getText(),
            "No employees found"
        );

        // Click Reset

        element("reset-filters").click();

        List<String> expectedNames = Arrays.asList(
            "Asha Rao",
            "Ben Shah",
            "Charu Sen",
            "Deepa Rao",
            "Eshan Patel"
        );

        Assert.assertEquals(
            getNames(), expectedNames
        );

        Assert.assertEquals(getCount(), 5);

        Assert.assertEquals(
            element("search").getAttribute("value"), ""
        );

        Assert.assertEquals(
            new Select(element("team")).getFirstSelectedOption()
                .getAttribute("value"),
            "all"
        );
    }

    @AfterMethod
    public void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}

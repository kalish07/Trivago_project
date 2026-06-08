package org.example;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.List;

public class Trivago_Ng {
    WebDriver driver;
    WebDriverWait wait;
    XSSFSheet sheet;

    @Parameters("browser")
    @BeforeClass
    public void Start(String browser) throws IOException {


        if (browser.equalsIgnoreCase("chrome")) {
            driver = new ChromeDriver();
        } else if (browser.equalsIgnoreCase("edge")) {
            driver = new EdgeDriver();
        } else {
            throw new RuntimeException("Invalid browser: " + browser);
        }


        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        driver.get("https://www.trivago.in/");
        Assert.assertTrue(driver.getTitle().toLowerCase().contains("trivago"),
                "Page did not load properly");


        FileInputStream details = new FileInputStream(System.getProperty("user.dir") + "\\src\\test\\data.xlsx");
        XSSFWorkbook workbook = new XSSFWorkbook(details);
        sheet = workbook.getSheet("sheet1");

        if (browser.equalsIgnoreCase("chrome")) {
            try {
                SearchContext shadow = driver.findElement(By.cssSelector("#usercentrics-cmp-ui"))
                        .getShadowRoot();
                WebElement accept = shadow.findElement(By.cssSelector("button#accept"));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", accept);
            } catch (Exception e) {
                System.out.println("Cookie banner not present");
            }
    }




    }

    @Test
    public void searchHotels() {

        String cityName = sheet.getRow(1).getCell(0).toString();
        String date_in = sheet.getRow(1).getCell(1).toString();
        String[] in_date = date_in.split("-");
        String date_out = sheet.getRow(1).getCell(2).toString();
        String[] out_date = date_out.split("-");
        String date1 = in_date[0];
        String date2 = out_date[0];
        String month = in_date[1];
        String adults = sheet.getRow(1).getCell(3).toString();
        String children = sheet.getRow(1).getCell(4).toString();
        String rooms = sheet.getRow(1).getCell(5).toString();


        WebElement search = driver.findElement(By.id("input-auto-complete"));
        search.click();
        search.sendKeys(cityName);
        search.sendKeys(Keys.ENTER);

        WebElement name = wait.until(ExpectedConditions.visibilityOf(driver.findElement(By.className("QogZbw"))));
        name.click();

        boolean flag = true;
        do {
            String first = wait.until(ExpectedConditions.visibilityOf(driver.findElement(By.cssSelector(".uxgGry")))).getText();
            if (first.contains(month)) {
                break;
            }
            driver.findElement(By.className("bgrhPs")).click();
        } while (flag);



        By dateLocator = By.xpath("//div[@class='uxgGry']//div[contains(@class,'q0nnsl')]//button");

        // select check-in date
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(dateLocator));
        for (int i = 0; i < 2; i++) {  // retry
            try {
                List<WebElement> dates = driver.findElements(dateLocator);
                for (WebElement d : dates) {
                    if (d.getText().equals(date1)) {
                        d.click();
                        break;
                    }
                }
                break;
            } catch (StaleElementReferenceException e) {
                // retry
            }
        }

        // select check-out date
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(dateLocator));
        for (int i = 0; i < 2; i++) {
            try {
                List<WebElement> dates = driver.findElements(dateLocator);
                for (WebElement d : dates) {
                    if (d.getText().equals(date2)) {
                        d.click();
                        break;
                    }
                }
                break;
            } catch (StaleElementReferenceException e) {
                // retry
            }
        }

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".dCN5gD[name='adults']"))).sendKeys(adults);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".dCN5gD[name='children']"))).sendKeys(children);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".dCN5gD[name='rooms']"))).sendKeys(rooms);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("._EtbiB._p1SKr._4ddg9O"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("._3tjlp_[type='button']"))).click();

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".Ioc13d[name='sorting-filter']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".XCZMiv.aebzak[value='3']"))).click();
        driver.findElement(By.cssSelector(".VHolYY.tjDLq2.e4r_YY")).click();

        List<WebElement> Hname = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(".tODn3R.xzjH7Y.MlCf2m")));
        List<WebElement> Hprice = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(".HjOk6Q.oVtsoQ.ZTIfHR")));
        List<WebElement> Hrating = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(".SmLAfp.Dtphjk")));
        Assert.assertTrue(Hname.size() > 0, "No hotels found on results page");

        System.out.println("HOTEL" + "        " + "PRICE" + "       " + "RATING");
        for (int i = 0; i < Hname.size(); i++) {
            System.out.println(Hname.get(i).getText() + "  -  " + Hprice.get(i).getText() + "  -  " + Hrating.get(i).getText());
        }
    }

    @AfterClass
    public void end() {
        if (driver != null) {
            driver.quit();

        }
    }
}

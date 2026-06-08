package org.example;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.Duration;
import java.util.List;

public class Trivago {
    public static void main(String[] args) {

        WebDriver driver = new ChromeDriver();
        String url = "https://www.trivago.in/";
        driver.get(url);

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        XSSFSheet sheet;
        try {
            FileInputStream details = new FileInputStream(System.getProperty("user.dir") + "\\src\\test\\data.xlsx");
            XSSFWorkbook workbook = new XSSFWorkbook(details);
            sheet = workbook.getSheet("sheet1");


        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        String cityName = sheet.getRow(1).getCell(0).toString();
        String date_in = sheet.getRow(1).getCell(1).toString();
        String[] in_date = date_in.split("-");

        String date_out = sheet.getRow(1).getCell(2).toString();
        String[] out_date = date_out.split("-");

        String date1 = in_date[0] ;
        String date2 = out_date[0];
        String month = in_date[1];

        String adults = sheet.getRow(1).getCell(3).toString();
        String chilren = sheet.getRow(1).getCell(4).toString();
        String rooms = sheet.getRow(1).getCell(5).toString();

        WebElement search = driver.findElement(By.id("input-auto-complete"));
        search.click();

        search.sendKeys(cityName);
        search.sendKeys(Keys.ENTER);
        WebElement name = wait.until(ExpectedConditions.visibilityOf(driver.findElement(By.className("QogZbw"))));
        name.click();

        String first;
        String second;
        boolean flag = true;
        do {
            first = wait.until(ExpectedConditions.visibilityOf(driver.findElement(By.cssSelector(".uxgGry")))).getText();
            if (first.contains(month)) {

                break;
            }
            driver.findElement(By.className("bgrhPs")).click();
        } while (flag);

        List<WebElement> dates = driver.findElements(By.xpath("//div[@class='uxgGry']//div[@class='q0nnsl Y8J1zk']//button"));

        for (WebElement d : dates) {
            if (d.getText().equals(date1)) {
                wait.until(ExpectedConditions.visibilityOf(d)).click();
                break;
            }
        }
        dates = driver.findElements(By.xpath("//div[@class='uxgGry']//div[@class='q0nnsl Y8J1zk']//button"));

        for (WebElement d1 : dates) {
            if (d1.getText().equals(date2)) {
                wait.until(ExpectedConditions.visibilityOf(d1)).click();
                break;
            }
        }

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".dCN5gD[name='adults']"))).sendKeys(adults);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".dCN5gD[name='children']"))).sendKeys(chilren);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".dCN5gD[name='rooms']"))).sendKeys(rooms);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("._EtbiB._p1SKr._4ddg9O"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("._3tjlp_[type='button']"))).click();

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".Ioc13d[name='filter']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".XCZMiv.aebzak[value='3']"))).click();
        driver.findElement(By.cssSelector(".VHolYY.tjDLq2.e4r_YY")).click();

        List<WebElement> Hname = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(".tODn3R.xzjH7Y.MlCf2m")));
        List<WebElement> Hprice = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(".HjOk6Q.oVtsoQ.ZTIfHR")));
        List<WebElement> Hrating = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(".SmLAfp.Dtphjk")));


        for (int i = 0; i < Hname.size(); i++) {
            System.out.println(Hname.get(i).getText() + "  -  " + Hprice.get(i).getText() + "  -  " + Hrating.get(i).getText());
        }


    }
}

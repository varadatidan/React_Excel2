package reports;

import java.io.File;
import java.io.IOException;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import com.aventstack.extentreports.MediaEntityBuilder;
import utils.ExcelUtils;

public class Skill_Creation extends Project_Reports {

    String projectUrl = "https://atresiq-demo-augqbvgzbjgjash3.centralindia-01.azurewebsites.net/admin/skill-assignment";

    // --- Locators ---
    By assignButton   = By.xpath("(//button[@data-slot='button'])[2]");
    By popupDialog    = By.xpath("//div[@role='dialog']");
    
    // Dropdown Trigger Buttons
    By resourceButton = By.xpath("(//button[@type='button'])[9]");
    By skillButton    = By.xpath("(//button[@type='button'])[10]");
    By subSkillButton = By.xpath("(//button[@type='button'])[11]");
    
    // Proficiency & Save Locators
    By proficiencyInput = By.xpath("(//input[@data-slot='input'])[2]");
    By saveButton       = By.xpath("(//button[@id='assign-button'])[3]");
    By toastMessage     = By.cssSelector("div.MuiAlert-message");

    @DataProvider(name = "ExcelData")
    public Object[][] getExcelData() {
        try {
            String finalPath = System.getProperty("custom.excel.path");
            if (finalPath == null || finalPath.isEmpty()) {
                finalPath = "C:\\Users\\VaradDesai\\OneDrive - Razor Technology, LLC\\Documents\\CreateProject.xlsx";
            }
            return ExcelUtils.getTestData("Skill_Creation", finalPath);
        } catch (Exception e) {
            throw new RuntimeException("Data Provider Error: " + e.getMessage());
        }
    }

    @Test(priority = 1, dataProvider = "ExcelData")
    public void createSkillFromExcel(String runMode, String resourceName, String skillName, String subSkillName, String proficiency) throws InterruptedException {

        if (runMode == null || runMode.equalsIgnoreCase("No") || runMode.isEmpty() || resourceName == null || resourceName.isEmpty()) {
            throw new SkipException("Skipping invalid row.");
        }

        test = extent.createTest("Skill Creation: " + resourceName);

        try {
            // 1. IMPROVED NAVIGATION LOGIC
            test.info("Navigating to: " + projectUrl);
            driver.navigate().to(projectUrl); // Use navigate().to() for better redirect handling
            Thread.sleep(5000); 

            // Verify if we actually reached the page, if not, try once more
            if(!driver.getCurrentUrl().contains("skill-assignment")) {
                driver.get(projectUrl);
                Thread.sleep(3000);
            }

            wait.until(ExpectedConditions.urlContains("skill-assignment"));
            test.pass("Landed on Skill Assignment page.");

            // 2. Open Popup
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(assignButton));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            wait.until(ExpectedConditions.visibilityOfElementLocated(popupDialog));
            test.info("Popup opened.");

            // --- STEP 1: RESOURCE ---
            interactWithDropdown(resourceButton, resourceName, "Resource");
            
            // --- STEP 2: SKILL ---
            // Manual click as per your requirement before helper
            driver.findElement(By.xpath("(//button[@type='button'])[10]")).click();
            interactWithDropdown(skillButton, skillName, "Skill");
            
            // --- STEP 3: SUB-SKILL ---
            // Manual click as per your requirement before helper
            driver.findElement(By.xpath("(//button[@type='button'])[11]")).click();
            interactWithDropdown(subSkillButton, subSkillName, "Sub-Skill");
            driver.findElement(By.xpath("(//input[@type='text'])[2]")).sendKeys(Keys.TAB,Keys.ENTER);
            // --- STEP 4: PROFICIENCY ---
            test.info("Entering Proficiency Level: " + proficiency);
            WebElement profField = wait.until(ExpectedConditions.elementToBeClickable(proficiencyInput));
            profField.click();
            profField.clear();
            profField.sendKeys(proficiency);
            Thread.sleep(1000);

            // --- STEP 5: SAVE ---
            test.info("Clicking Save Button");
            WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
            saveBtn.click();

            // 6. Validation
            getToast(driver);

            test.pass("Successfully filled and saved for " + resourceName);

        } catch (Exception e) {
            String path = takeScreenshot("Error_" + resourceName);
            test.fail("Execution Failed: " + e.getMessage(), MediaEntityBuilder.createScreenCaptureFromPath(path).build());
            Assert.fail(e.getMessage());
        }
    }

    private void interactWithDropdown(By buttonLocator, String value, String fieldLabel) throws InterruptedException {
        test.info("Entering " + fieldLabel + ": " + value);
        WebElement trigger = wait.until(ExpectedConditions.elementToBeClickable(buttonLocator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", trigger);
        
        Thread.sleep(1500); 
        WebElement input = driver.switchTo().activeElement();
        input.sendKeys(value);
        
        Thread.sleep(2000); 
        Thread.sleep(500);
        input.sendKeys(Keys.ENTER);
        Thread.sleep(1000); 
    }

    public void getToast(WebDriver driver) {
        try {
            WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(toastMessage));
            test.pass("Toast: " + toast.getText());
        } catch (Exception e) {
            test.warning("Save clicked but toast message not found.");
        }
    }
}
package reports;

import java.io.File;
import java.io.IOException;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.ITestResult;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.aventstack.extentreports.MediaEntityBuilder;
import utils.ExcelUtils; 

public class Resource_CountTest extends Project_Reports {

    // ================= LOCATORS =================
    By searchBox = By.xpath("//input[@id='search-button']"); 
    By footerLabel = By.xpath("//p[contains(@class, 'MuiTablePagination-displayedRows')]");
    By gridRows = By.xpath("//div[@role='row' and contains(@class, 'MuiDataGrid-row')]");
    
    String projectUrl = "https://atresiq-demo-augqbvgzbjgjash3.centralindia-01.azurewebsites.net/admin/resources";

    // ================= DATA PROVIDER =================
    @DataProvider(name = "ResourceData")
    public Object[][] getResourceList() {
        String finalPath = "";
        try {
            // 1. Get Path sent from the GUI Launcher
            String guiPath = System.getProperty("custom.excel.path");
            
            if (guiPath != null && !guiPath.isEmpty()) {
                finalPath = guiPath;
            } else {
                // Fallback for Debugging (Update this path to your actual file)
                finalPath = "C:\\Users\\VaradDesai\\OneDrive - Razor Technology, LLC\\Documents\\CreateProject.xlsx";
            }
            
            // 2. Check File Existence
            File file = new File(finalPath);
            if (!file.exists()) {
                throw new IOException("Excel file not found at: " + finalPath);
            }

            // 3. Read data from "Resourcelist" sheet
            return ExcelUtils.getTestData("Resourcelist", finalPath);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Data Provider Error: " + e.getMessage());
        }
    }

    // ================= TEST =================
    @Test(priority = 1, dataProvider = "ResourceData")
    public void countResources(String resourceName) throws InterruptedException {
        test = extent.createTest("Count Resources: " + resourceName);

        // 1. Navigation Logic
        if (!driver.getCurrentUrl().contains("admin/resources")) {
            driver.get(projectUrl);
            Thread.sleep(5000); 
            driver.get(projectUrl); // Refresh to ensure clean state
        }

        try {
            // 2. Clear Search & Enter Resource Name
            WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox));
            
            search.click();
            search.sendKeys(Keys.CONTROL + "a");
            search.sendKeys(Keys.DELETE);
            
            search.sendKeys(resourceName);
            Thread.sleep(500); 
            search.sendKeys(Keys.ENTER);

            // 3. Wait for Grid to Reload
            Thread.sleep(3000); 

            // 4. Extract Count
            int visibleRows = driver.findElements(gridRows).size();
            
            // Create Clean Filename
            String cleanName = resourceName.replaceAll("[^a-zA-Z0-9]", "_");
            String screenshotPath = takeScreenshot("Search_" + cleanName);

            if (visibleRows == 0) {
                test.warning("Resource: <b>" + resourceName + "</b> - No results found.",
                        MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
                return; 
            }

            // 5. Get Total Count from Footer
            String totalCount = String.valueOf(visibleRows); // Default to visible rows
            try {
                WebElement footer = driver.findElement(footerLabel);
                String footerText = footer.getText(); 
                
                if (footerText.contains("of")) {
                    totalCount = footerText.split("of")[1].trim();
                }
            } catch (Exception e) {
                // Footer might be missing if few rows, ignore
            }

            // 6. Log Success
            test.pass("<b>Resource:</b> " + resourceName + " <br><b>Total Count:</b> " + totalCount,
                    MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
            
            System.out.println("Resource: " + resourceName + " | Count: " + totalCount);

        } catch (Exception e) {
            String cleanName = resourceName.replaceAll("[^a-zA-Z0-9]", "_");
            String path = takeScreenshot("Error_" + cleanName);
            
            test.fail("Error processing " + resourceName + ": " + e.getMessage(), 
                    MediaEntityBuilder.createScreenCaptureFromPath(path).build());
        }
    }
    
    // ================= HELPER OVERRIDE =================
    @Override
    public void captureAfterEach(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            try {
                String path = takeScreenshot("FAIL_" + result.getName());
                test.fail(result.getThrowable(), 
                        MediaEntityBuilder.createScreenCaptureFromPath(path).build());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
package reports;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.aventstack.extentreports.MediaEntityBuilder;

public class Skill_Assignment_Grid_Test extends Project_Reports {

    // ================= LOCATORS =================
    By searchBox = By.xpath("//input[@id='search-button']"); 
    By gridRows = By.xpath("//div[@role='row' and contains(@class, 'MuiDataGrid-row')]");
    
    // --- ONLY 1 HEADER LOCATOR ---
    By headerResourceName = By.xpath("//div[@role='columnheader' and @data-field='resourceName']");
    
    By nextPageBtn    = By.xpath("//button[@title='Go to next page']");
    By prevPageBtn    = By.xpath("//button[@title='Go to previous page']");
    By pageInfoLabel  = By.xpath("//p[contains(@class, 'MuiTablePagination-displayedRows')]"); 

    String projectUrl = "https://atresiq-demo-augqbvgzbjgjash3.centralindia-01.azurewebsites.net/admin/skill-assignment";

    @Test(priority = 1)
    public void verifySearchFilter() throws InterruptedException {
        test = extent.createTest("Grid Filter Test", "Verifies searching for Resource Name");
        
        driver.get(projectUrl);
        Thread.sleep(8000); 

        if (!driver.getCurrentUrl().contains("admin/skill-assignment")) {
            driver.get(projectUrl);
            Thread.sleep(8000);
        }
        
        popupDisplay(driver); 
        Thread.sleep(5000);

        String searchText = "Varad Desai"; 
        
        String pathBefore = takeScreenshot("Search_1_Before");
        test.info("Before Search", MediaEntityBuilder.createScreenCaptureFromPath(pathBefore).build());

        WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox));
        search.click();
        search.clear();
        search.sendKeys(searchText, Keys.ENTER);
        
        Thread.sleep(5000); 

        String pathAfter = takeScreenshot("Search_2_Results");
        test.info("Search results for: " + searchText, MediaEntityBuilder.createScreenCaptureFromPath(pathAfter).build());

        List<String> values = getCellDataByField("resourceName");

        if(values.isEmpty()) {
            test.fail("No rows found after searching.");
        } else {
            boolean allMatch = true;
            for (String val : values) {
                if (!val.toLowerCase().contains(searchText.toLowerCase())) {
                    allMatch = false;
                    test.fail("Row mismatch: " + val);
                }
            }
            if (allMatch) {
                test.pass("Verified: All rows contain '" + searchText + "'");
            } else {
                Assert.fail("Search filter verification failed.");
            }
        }
    }

    @Test(priority = 2)
    public void verifySorting() throws InterruptedException {
        test = extent.createTest("Resource Name Sorting", "Verifies A-Z and Z-A sorting");
        
        driver.navigate().refresh();
        wait.until(ExpectedConditions.visibilityOfElementLocated(gridRows));
        Thread.sleep(4500); 

        WebElement header = driver.findElement(headerResourceName);
        
        // --- 1. Test A-Z Sorting ---
        header.click();
        Thread.sleep(3500); 

        String path2 = takeScreenshot("Resource_Sort_2_AZ");
        test.info("Grid After Sorting (A-Z)", MediaEntityBuilder.createScreenCaptureFromPath(path2).build());

        List<String> azListUI = getCellDataByField("resourceName");
        
        // Create a copy and sort it purely using Java to define "Perfect Order"
        List<String> sortedByJava = new ArrayList<>(azListUI);
        sortedByJava.removeIf(String::isEmpty); 
        Collections.sort(sortedByJava, String.CASE_INSENSITIVE_ORDER); 

        if(azListUI.equals(sortedByJava)) {
            test.pass("A-Z Sorting verified. Top item is '" + azListUI.get(0) + "'");
        } else {
            test.warning("A-Z Sorting mismatch. The UI list is not perfectly sorted alphabetically.");
        }

        // --- 2. Test Z-A Sorting ---
        header.click();
        Thread.sleep(3500);

        String path3 = takeScreenshot("Resource_Sort_3_ZA");
        test.info("Grid After Sorting (Z-A)", MediaEntityBuilder.createScreenCaptureFromPath(path3).build());

        List<String> zaListUI = getCellDataByField("resourceName");
        
        // Create a copy and sort it Reverse using Java
        List<String> reverseSortedByJava = new ArrayList<>(zaListUI);
        reverseSortedByJava.removeIf(String::isEmpty);
        Collections.sort(reverseSortedByJava, Collections.reverseOrder(String.CASE_INSENSITIVE_ORDER));

        if(zaListUI.equals(reverseSortedByJava)) {
            test.pass("Z-A Sorting verified. Top item is '" + zaListUI.get(0) + "'");
        } else {
            test.warning("Z-A Sorting mismatch. Expected Top: " + reverseSortedByJava.get(0) + " but found: " + zaListUI.get(0));
        }
    }

    @Test(priority = 3)
    public void verifyHideAllColumns() throws InterruptedException {
        test = extent.createTest("Hide Column Test", "Hides the Resource Name column");
        
        driver.navigate().refresh();
        Thread.sleep(4000);

        // --- ONLY 1 COLUMN TO HIDE ---
        String[][] columns = {
            { "Resource Name", 	"resourceName",     "//button[@aria-label='Resource Name column menu']" }
        };

        for (String[] col : columns) {
            String colName = col[0];
            String dataField = col[1];
            String menuXpath = col[2];

            test.info("<b>Testing Column: " + colName + "</b>");
            
            try {
                wait.until(ExpectedConditions.visibilityOfElementLocated(gridRows));
                
                String pathVisible = takeScreenshot("Hide_" + colName + "_1_Visible");
                test.info("Column Visible: " + colName, MediaEntityBuilder.createScreenCaptureFromPath(pathVisible).build());

                if(driver.findElements(By.xpath("//div[@data-field='" + dataField + "']")).size() == 0) {
                    test.fail("Column already missing.");
                    continue; 
                }

                WebElement menuBtn = driver.findElement(By.xpath(menuXpath));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", menuBtn);
                
                try {
                    WebElement hideOption = wait.until(ExpectedConditions.elementToBeClickable(
                            By.xpath("//li[@role='menuitem' and .//span[text()='Hide column']]")
                    ));
                    hideOption.click();
                    Thread.sleep(3000); 
                } catch (Exception e) {
                    test.warning("Hide option not clickable");
                    continue;
                }

                String pathHidden = takeScreenshot("Hide_" + colName + "_2_Hidden");
                
                int cellsAfter = driver.findElements(By.xpath("//div[@data-field='" + dataField + "']")).size();
                if (cellsAfter == 0) {
                    test.pass("Column '" + colName + "' hidden successfully.", 
                            MediaEntityBuilder.createScreenCaptureFromPath(pathHidden).build());
                } else {
                    test.fail("Column '" + colName + "' is still visible!", 
                            MediaEntityBuilder.createScreenCaptureFromPath(pathHidden).build());
                }

            } catch (Exception e) {
                test.fail("Error hiding " + colName + ": " + e.getMessage());
            } finally {
                driver.navigate().refresh();
                Thread.sleep(4000); 
            }
        }
    }
    
    @Test(priority = 4)
    public void verifyPaginationFullTraversal() throws InterruptedException {
        test = extent.createTest("Pagination Full Traversal", "Navigates to the Last Page and back to First Page");
        
        driver.navigate().refresh();
        Thread.sleep(4000); 

        String pathStart = takeScreenshot("Pagination_1_Start");
        test.info("Starting Pagination (Page 1)", MediaEntityBuilder.createScreenCaptureFromPath(pathStart).build());

        test.info("<b>Starting Forward Navigation...</b>");
        int pageCounter = 1;
        
        while(true) {
            WebElement nextBtn = driver.findElement(nextPageBtn);
            
            if (!nextBtn.isEnabled() || nextBtn.getAttribute("disabled") != null) {
                String label = driver.findElement(pageInfoLabel).getText();
                String pathEnd = takeScreenshot("Pagination_2_LastPage");
                test.pass("Reached Last Page (" + pageCounter + "). Footer: " + label, 
                        MediaEntityBuilder.createScreenCaptureFromPath(pathEnd).build());
                break; 
            }

            nextBtn.click();
            pageCounter++;
            Thread.sleep(2500); 
        }

        test.info("<b>Starting Backward Navigation...</b>");
        
        while(true) {
            WebElement prevBtn = driver.findElement(prevPageBtn);
            
            if (!prevBtn.isEnabled() || prevBtn.getAttribute("disabled") != null) {
                String label = driver.findElement(pageInfoLabel).getText();
                String pathReturn = takeScreenshot("Pagination_3_ReturnedFirst");
                test.pass("Returned to First Page. Footer: " + label,
                        MediaEntityBuilder.createScreenCaptureFromPath(pathReturn).build());
                break; 
            }

            prevBtn.click();
            pageCounter--;
            Thread.sleep(2500); 
        }
        
        if (pageCounter == 1) {
            test.pass("Successfully traversed all pages and returned to Page 1.");
        } else {
            test.warning("Traversal logic finished but page counter is " + pageCounter);
        }
    }

    // ================= HELPER METHODS =================

    public List<String> getCellDataByField(String dataField) {
        List<String> values = new ArrayList<>();
        List<WebElement> cells = driver.findElements(By.xpath("//div[@role='gridcell' and @data-field='" + dataField + "']"));
        for (WebElement cell : cells) {
            values.add(cell.getText().trim());
        }
        return values;
    }
}
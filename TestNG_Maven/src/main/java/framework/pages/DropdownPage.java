package framework.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

/** Page object for the dropdown practice page. Wraps Selenium's {@link Select} helper. */
public class DropdownPage extends BasePage {

	private static final By BY_INDEX = By.id("dropdown1");
	private static final By MULTI = By.cssSelector("select[multiple]");

	public DropdownPage(WebDriver driver) {
		super(driver);
	}

	public DropdownPage open(String url) {
		driver.get(url);
		visible(BY_INDEX);
		return this;
	}

	public DropdownPage chooseTrainingByIndex(int index) {
		new Select(visible(BY_INDEX)).selectByIndex(index);
		return this;
	}

	public String selectedTraining() {
		return new Select(visible(BY_INDEX)).getFirstSelectedOption().getText();
	}

	public DropdownPage choosePrograms(String... names) {
		Select select = new Select(visible(MULTI));
		for (String name : names) {
			select.selectByVisibleText(name);
		}
		return this;
	}

	public List<String> selectedPrograms() {
		return new Select(visible(MULTI)).getAllSelectedOptions().stream().map(WebElement::getText).toList();
	}
}

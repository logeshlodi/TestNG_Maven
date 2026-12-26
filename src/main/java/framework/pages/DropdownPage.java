package framework.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

/**
 * Page object for the drop-downs on Selenium's own test page
 * ({@code www.selenium.dev/selenium/web/formPage.html}). Wraps Selenium's {@link Select} helper.
 *
 * <p>Dec 2026: the drop-down page it was written for (LeafGround's old {@code Dropdown.html},
 * copied into the local practice site) no longer exists live. Selenium's form page has a single
 * drop-down ({@code selectomatic}: One, Two, Four, Still learning how to count, apparently) and a
 * multi-select ({@code #multi}: Eggs, Ham, Sausages, Onion gravy, with Eggs and Sausages chosen
 * when the page opens, so {@link #choosePrograms} clears it first).
 */
public class DropdownPage extends BasePage {

	private static final By BY_INDEX = By.name("selectomatic");
	private static final By MULTI = By.id("multi");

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

	/** Chooses exactly these options in the multi-select. */
	public DropdownPage choosePrograms(String... names) {
		Select select = new Select(visible(MULTI));
		select.deselectAll();
		for (String name : names) {
			select.selectByVisibleText(name);
		}
		return this;
	}

	public List<String> selectedPrograms() {
		return new Select(visible(MULTI)).getAllSelectedOptions().stream().map(WebElement::getText).toList();
	}
}

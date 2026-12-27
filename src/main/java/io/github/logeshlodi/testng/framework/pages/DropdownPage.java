package io.github.logeshlodi.testng.framework.pages;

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

	private static final By TRAINING_DROPDOWN = By.name("selectomatic");
	private static final By PROGRAMS_MULTI_SELECT = By.id("multi");

	public DropdownPage(WebDriver driver) {
		super(driver);
	}

	public DropdownPage open(String url) {
		driver.get(url);
		visible(TRAINING_DROPDOWN);
		return this;
	}

	public DropdownPage chooseTrainingByIndex(int index) {
		new Select(visible(TRAINING_DROPDOWN)).selectByIndex(index);
		return this;
	}

	public String selectedTraining() {
		return new Select(visible(TRAINING_DROPDOWN)).getFirstSelectedOption().getText();
	}

	/** Chooses exactly these options in the multi-select. */
	public DropdownPage choosePrograms(String... names) {
		Select programs = new Select(visible(PROGRAMS_MULTI_SELECT));
		programs.deselectAll();
		for (String name : names) {
			programs.selectByVisibleText(name);
		}
		return this;
	}

	public List<String> selectedPrograms() {
		return new Select(visible(PROGRAMS_MULTI_SELECT)).getAllSelectedOptions().stream().map(WebElement::getText).toList();
	}
}

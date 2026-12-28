package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * The {@link Actions} class: double click, right click (context click), hover, drag and drop.
 * Build the steps, then {@code perform()} sends them to the browser as one user would make them.
 *
 * <p>Dec 2026: new example (coverage round). The first four run on
 * {@code www.selenium.dev/selenium/web/mouse_interaction.html}, the page the Selenium
 * documentation's own mouse examples use (it writes what happened into #click-status,
 * #move-status and #drop-status). The hover menu and the right click that opens an alert run on
 * the-internet.herokuapp.com/hovers and /context_menu.
 */
public class MouseActionsTest extends BaseTest {

	private static final String MOUSE_PAGE = "https://www.selenium.dev/selenium/web/mouse_interaction.html";

	private void openMousePage() {
		driver.get(page(MOUSE_PAGE, "seleniumdev/mouse_interaction.html"));
	}

	private String text(String id) {
		return driver.findElement(By.id(id)).getText();
	}

	@Test
	public void doubleClick() {
		openMousePage();
		new Actions(driver).doubleClick(driver.findElement(By.id("clickable"))).perform();
		assertThat(text("click-status")).isEqualTo("double-clicked");
	}

	@Test
	public void rightClick() {
		openMousePage();
		new Actions(driver).contextClick(driver.findElement(By.id("clickable"))).perform();
		assertThat(text("click-status")).isEqualTo("context-clicked");
	}

	@Test
	public void hover() {
		openMousePage();
		new Actions(driver).moveToElement(driver.findElement(By.id("hover"))).perform();
		assertThat(text("move-status")).isEqualTo("hovered");
	}

	@Test
	public void dragAndDrop() {
		openMousePage();
		WebElement draggable = driver.findElement(By.id("draggable"));
		WebElement droppable = driver.findElement(By.id("droppable"));
		new Actions(driver).dragAndDrop(draggable, droppable).perform();
		assertThat(text("drop-status")).isEqualTo("dropped");
	}

	@Test
	public void hoverShowsAHiddenCaption() {
		driver.get(page("https://the-internet.herokuapp.com/hovers", "theinternet/hovers.html"));
		List<WebElement> figures = driver.findElements(By.cssSelector(".figure"));
		assertThat(figures).hasSize(3);
		WebElement secondCaption = figures.get(1).findElement(By.cssSelector(".figcaption h5"));
		assertThat(secondCaption.isDisplayed()).isFalse();   // shown only while the mouse is over the picture

		new Actions(driver).moveToElement(figures.get(1)).perform();
		new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.visibilityOf(secondCaption));
		assertThat(secondCaption.getText()).isEqualTo("name: user2");
		assertThat(figures.get(1).findElement(By.linkText("View profile")).isDisplayed()).isTrue();
	}

	@Test
	public void rightClickOpensTheSitesOwnMenu() {
		driver.get(page("https://the-internet.herokuapp.com/context_menu", "theinternet/context_menu.html"));
		new Actions(driver).contextClick(driver.findElement(By.id("hot-spot"))).perform();
		Alert alert = new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.alertIsPresent());
		assertThat(alert.getText()).isEqualTo("You selected a context menu");
		alert.accept();
	}
}

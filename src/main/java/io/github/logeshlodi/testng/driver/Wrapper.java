package io.github.logeshlodi.testng.driver;

import java.io.IOException;

/**
 * The actions a keyword-style wrapper offers. Programming to an interface lets tests depend on
 * "something that can click and type" rather than on one implementation.
 */
public interface Wrapper {

	void launchBrowser(String url) throws IOException;

	void enterById(String id, String value) throws IOException;

	void enterByName(String name, String value) throws IOException;

	void clickByLinkText(String linkText) throws IOException;

	void enterByClass(String classValue, String value) throws IOException;

	void enterByTag(String tagName, String value) throws IOException;

	void enterByXpath(String xpath, String value) throws IOException;

	void clickById(String id) throws IOException;

	void clickByXpath(String xpath) throws IOException;

	void clickByName(String name) throws IOException;

	void clickByClass(String className) throws IOException;

	void clickByTag(String tagName) throws IOException;

	void takeScreenshot() throws IOException;
}

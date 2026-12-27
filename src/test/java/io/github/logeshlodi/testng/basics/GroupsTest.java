package io.github.logeshlodi.testng.basics;

import org.testng.annotations.Test;

public class GroupsTest {
	
	@Test(groups = {"Smoke"})
	public void login() {
		System.out.println("Login");
	}
	
	@Test(groups = {"Regression"})
	public void selectProduct() {
		System.out.println("Select Product");
	}
	
	@Test(groups = {"Sanity"})
	public void addToCart() {
		System.out.println("Add Item to the Cart");
	}
	
	@Test(groups = {"Sanity"} , alwaysRun =  false)
	public void donePayment() {
		System.out.println("Complete Payment");
	}
	
	@Test(groups = {"Smoke"})
	public void signout() {
		System.out.println("Signout");
	}

}

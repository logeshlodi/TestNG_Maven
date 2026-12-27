package io.github.logeshlodi.testng.basics;

import org.testng.annotations.Test;

public class DependsOnMethodsTest {
	
	@Test(priority = 1)
	public void login() {
		System.out.println("Login");
	}
	
	@Test(dependsOnMethods = "login")
	public void selectProduct() {
		System.out.println("Select Product");
	}
	
	@Test(priority = 3)
	public void addToCart() {
		System.out.println("Add Item to the Cart");
	}
	
	@Test(dependsOnMethods = "login")
	public void donePayment() {
		System.out.println("Complete Payment");
	}
	
	@Test(priority = 5)
	public void signout() {
		System.out.println("Signout");
	}
	

}

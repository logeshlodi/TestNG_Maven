package io.github.logeshlodi.testng.basics;

import org.testng.annotations.Test;

public class WithoutPriorityTest {
	
	@Test
	public void login() {
		System.out.println("Login");
	}
	
	@Test
	public void selectProduct() {
		System.out.println("Select Product");
	}
	
	@Test
	public void addToCart() {
		System.out.println("Add Item to the Cart");
	}
	
	@Test
	public void donePayment() {
		System.out.println("Complete Payment");
	}
	
	@Test
	public void signout() {
		System.out.println("Signout");
	}
	

}

package TestNGBasics;

import org.testng.annotations.Test;

public class TestNG_withoutPriorityExamples {
	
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

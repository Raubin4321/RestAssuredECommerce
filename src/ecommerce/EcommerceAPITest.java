package ecommerce;

import static io.restassured.RestAssured.*;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.testng.Assert;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.specification.RequestSpecification;
import pojo.LoginRequest;
import pojo.LoginResponse;
import pojo.OrderDetail;
import pojo.Orders;

public class EcommerceAPITest {
	
	public static void main(String args[]) {
		
		//Login API
		RequestSpecification req = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com")
				.setContentType(ContentType.JSON).build();
		
		LoginRequest loginRequest = new LoginRequest();
		loginRequest.setUserEmail("robinkr67@gmail.com");
		loginRequest.setUserPassword("Munna@4457");
		
		RequestSpecification reqlogin = given().log().all().spec(req).body(loginRequest);
		
		LoginResponse loginResponse = reqlogin.when().post("/api/ecom/auth/login").then().log().all().
				extract().response().as(LoginResponse.class);
		String token = loginResponse.getToken();
		String userId = loginResponse.getUserId();
		
		System.out.println(token);
		System.out.println(userId);
		
		//Add Product
		RequestSpecification addProductBaseReq = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com")
				.addHeader("authorization", token).build();
		
		RequestSpecification reqAddProduct = given().relaxedHTTPSValidation().log().all().spec(addProductBaseReq)
				.param("productName", "laptop").param("productAddedBy", userId).param("productCategory", 
				"fashion").param("productSubCategory", "shirts").param("productPrice", "12000").param(
				"productDescription", "Lenovo").param("productFor", "Men").multiPart("productImage",
				new File("C://Users//raubi//OneDrive//Documents//4650596.jpg"));
		
		String addProductResponse = reqAddProduct.when().post("/api/ecom/product/add-product").then()
				.log().all().extract().response().asString();
		JsonPath js = new JsonPath(addProductResponse);
		String productId = js.get("productId");
		System.out.println("Proiduct Id : "+productId);	
		
		//Create Order
		RequestSpecification createOrderBaseReq = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com")
				.addHeader("authorization", token).setContentType(ContentType.JSON).build();
		
		OrderDetail orderDetail = new OrderDetail();
		orderDetail.setCountry("India");
		orderDetail.setProductOrderedId(productId);
		
		List<OrderDetail> orderDetailList = new ArrayList<OrderDetail>();
		orderDetailList.add(orderDetail);
		Orders orders = new Orders();
		orders.setOrders(orderDetailList);
		
		RequestSpecification createOrderReq = given().log().all().spec(createOrderBaseReq).body(orders);
		
		String responseAddOrder = createOrderReq.when().post("/api/ecom/order/create-order").then()
				.log().all().extract().response().asString();
		System.out.println(responseAddOrder);
		
		//Delete Product
		RequestSpecification deleteProdBaseReq = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com")
				.addHeader("authorization", token).setContentType(ContentType.JSON).build();
		
		RequestSpecification deleteProdReq = given().log().all().spec(deleteProdBaseReq).pathParam("productId", 
				productId);
		
		String deleteProductResponse = deleteProdReq.when().delete("/api/ecom/product/delete-product/{productId}")
				.then().log().all().extract().response().asString();
		
		JsonPath js1 = new JsonPath(deleteProductResponse);
		
		Assert.assertEquals(js1.get("message"), "Product Deleted Successfully");
		
	}

}

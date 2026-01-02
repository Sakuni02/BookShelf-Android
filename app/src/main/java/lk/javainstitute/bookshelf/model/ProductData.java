package lk.javainstitute.bookshelf.model;

import com.google.firebase.Timestamp;

import java.util.Date;

public class ProductData {

    private int productId;

    private String productCategory;
    private String productTitle;

    private String description;
    private double productPrice;
    private Timestamp date_time;

    private String productStatus;
    private String productAuthor;
    private String productLocation;
    private String sellerMobile;

    private String productCondition;

    private int productQty;

    private String productImageUrl;

    public ProductData() {
    }

    public ProductData(String productImageUrl, String productTitle, double productPrice) {
        this.productImageUrl = productImageUrl;
        this.productTitle = productTitle;
        this.productPrice = productPrice;
    }


    public ProductData(String productImageUrl, String productTitle, double productPrice, String description, String productAuthor, String productLocation) {
        this.productImageUrl = productImageUrl;
        this.productTitle = productTitle;
        this.productPrice = productPrice;
        this.description = description;
        this.productAuthor = productAuthor;
        this.productLocation = productLocation;
    }

    public ProductData(String productImageUrl, String productTitle, double productPrice, String description, String productAuthor, String productLocation,String sellerMobile,int productQty,String productCondition) {
        this.productImageUrl = productImageUrl;
        this.productTitle = productTitle;
        this.productPrice = productPrice;
        this.description = description;
        this.productAuthor = productAuthor;
        this.productLocation = productLocation;
        this.sellerMobile = sellerMobile;
        this.productQty=productQty;
        this.productCondition=productCondition;

    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }

    public String getProductTitle() {
        return productTitle;
    }

    public void setProductTitle(String productTitle) {
        this.productTitle = productTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(double productPrice) {
        this.productPrice = productPrice;
    }

    public Timestamp getDate_time() {
        return date_time;
    }

    public void setDate_time(Timestamp date_time) {
        this.date_time = date_time;
    }

    public String getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(String productStatus) {
        this.productStatus = productStatus;
    }

    public int getProductQty() {
        return productQty;
    }

    public void setProductQty(int productQty) {
        this.productQty = productQty;
    }


    public String getProductImageUrl() {
        return productImageUrl;
    }

    public void setProductImageUrl(String productImageUrl) {
        this.productImageUrl = productImageUrl;
    }

    public String getProductAuthor() {
        return productAuthor;
    }

    public void setProductAuthor(String productAuthor) {
        this.productAuthor = productAuthor;
    }

    public String getProductLocation() {
        return productLocation;
    }

    public void setProductLocation(String productLocation) {
        this.productLocation = productLocation;
    }

    public String getSellerMobile() {
        return sellerMobile;
    }

    public void setSellerMobile(String sellerMobile) {
        this.sellerMobile = sellerMobile;
    }

    public String getProductCondition() {
        return productCondition;
    }

    public void setProductCondition(String productCondition) {
        this.productCondition = productCondition;
    }
}

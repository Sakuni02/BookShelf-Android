package lk.javainstitute.bookshelf.model;

public class CartData {

    private int cartId;
    private User user;

    private ProductData product;

    private String productTitle;
    private int cartQty;

    private int productImage;

    private double productPrice;

    private String productImageUrl;

    public CartData() {

    }

    public CartData(ProductData product, int cartQty, int productImage) {
        this.product = product;
        this.cartQty = cartQty;
        this.productImage = productImage;
    }

    public CartData(String productTitle, int cartQty, String productImageUrl) {
        this.productTitle = productTitle;
        this.cartQty = cartQty;
        this.productImageUrl = productImageUrl;
    }

    public CartData(String productTitle, int cartQty, String productImageUrl,double productPrice) {
        this.productTitle = productTitle;
        this.cartQty = cartQty;
        this.productImageUrl = productImageUrl;
        this.productPrice=productPrice;
    }

    public String getProductTitle() {
        return productTitle;
    }

    public void setProductTitle(String productTitle) {
        this.productTitle = productTitle;
    }

    public int getCartId() {
        return cartId;
    }

    public void setCartId(int cartId) {
        this.cartId = cartId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ProductData getProduct() {
        return product;
    }

    public void setProduct(ProductData product) {
        this.product = product;
    }

    public int getCartQty() {
        return cartQty;
    }

    public void setCartQty(int cartQty) {
        this.cartQty = cartQty;
    }

    public int getProductImage() {
        return productImage;
    }

    public void setProductImage(int productImage) {
        this.productImage = productImage;
    }

    public String getProductImageUrl() {
        return productImageUrl;
    }

    public void setProductImageUrl(String productImageUrl) {
        this.productImageUrl = productImageUrl;
    }

    public double getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(double productPrice) {
        this.productPrice = productPrice;
    }
}

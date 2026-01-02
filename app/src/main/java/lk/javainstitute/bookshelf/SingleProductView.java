package lk.javainstitute.bookshelf;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;

import lk.javainstitute.bookshelf.model.User;
import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.Item;
import lk.payhere.androidsdk.model.StatusResponse;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import lk.javainstitute.bookshelf.model.ContactSellerBottomSheet;

public class SingleProductView extends AppCompatActivity {
    private TextView singleProductTitle, singleProductPrice, singleProductDescription, singleProductAuthor, singleProductLocation, singleProductTvPlus, singleProductTvQuantity, singleProductTvMinus, singleProductCondition;
    private ImageView singleProductImage;
    private int availableQuantity; //Set available product quantity
    private int selectedQuantity = 1; // Default selection

    double totalPrice;
    String title;

    private static final String TAG = "PayHereDemo";
    private final ActivityResultLauncher<Intent> payHereLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    if (data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
                        Serializable serializable = data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);
                        if (serializable instanceof PHResponse) {
                            PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) serializable;
                            String msg = response.isSuccess() ? "Payment Success:" + response.getData() : "Payment Failed:" + response;
                            Log.d(TAG, msg);

                            saveOrderToFirestore();

                        }
                    }
                } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                    Log.d(TAG, "User canceled the request");
                }
            }
    );


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_single_product_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        singleProductTitle = findViewById(R.id.singleProductTitle);
        singleProductPrice = findViewById(R.id.singleProductPrice);
        singleProductImage = findViewById(R.id.singleProductImage);
        singleProductDescription = findViewById(R.id.singleProductDescription);
        singleProductCondition = findViewById(R.id.singleProductCondition);
        singleProductAuthor = findViewById(R.id.singleProductAuthor);
        singleProductLocation = findViewById(R.id.singleProductLocation);
        singleProductTvPlus = findViewById(R.id.singleProductTvPlus);
        singleProductTvQuantity = findViewById(R.id.singleProductTvQuantity);
        singleProductTvMinus = findViewById(R.id.singleProductTvMinus);

        // Set initial quantity
        singleProductTvQuantity.setText(String.valueOf(selectedQuantity));

        // Get Data from Intent
        Intent intent = getIntent();
        if (intent != null) {
            title = intent.getStringExtra("productTitle");
            String description = intent.getStringExtra("productDescription");
            String author = intent.getStringExtra("productAuthor");
            String price = intent.getStringExtra("productPrice");
            String imageUrl = intent.getStringExtra("productImage");
            String location = intent.getStringExtra("productLocation");
            String sellerMobile = intent.getStringExtra("sellerMobile");  // Retrieve seller's mobile
            String condition = intent.getStringExtra("productCondition");  // Retrieve seller's mobile

            availableQuantity = Integer.parseInt(intent.getStringExtra("productQty"));

            // Set Data to UI
            singleProductTitle.setText(title);
            singleProductPrice.setText("Rs. " + price);
            singleProductDescription.setText(description);
            singleProductAuthor.setText("By " + author);
            singleProductLocation.setText(location);
            singleProductCondition.setText(condition);

            // Load Image Using Glide
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.default_image)
                    .error(R.drawable.error_image)
                    .into(singleProductImage);

            Button contactSellerButton = findViewById(R.id.contactSellerButton);
            contactSellerButton.setOnClickListener(v -> {
                ContactSellerBottomSheet bottomSheet = new ContactSellerBottomSheet(sellerMobile, location);
                bottomSheet.show(getSupportFragmentManager(), "ContactSellerBottomSheet");
            });


            //Buy now button
            Button buyNowButton = findViewById(R.id.buyNowButton);
            buyNowButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    initiatePayment();
                }
            });

            checkStockAndUpdateUI(title);

            // Increase Quantity
            singleProductTvPlus.setOnClickListener(v -> {
                if (selectedQuantity < availableQuantity) {
                    selectedQuantity++;
                    singleProductTvQuantity.setText(String.valueOf(selectedQuantity));
                    highlightButton(singleProductTvPlus);
                } else {
                    Toast.makeText(this, "Cannot exceed available stock!", Toast.LENGTH_SHORT).show();
                }
            });

            // Decrease Quantity
            singleProductTvMinus.setOnClickListener(v -> {
                if (selectedQuantity > 1) {
                    selectedQuantity--;
                    singleProductTvQuantity.setText(String.valueOf(selectedQuantity));
                    highlightButton(singleProductTvMinus);
                } else {
                    Toast.makeText(this, "Minimum quantity is 1!", Toast.LENGTH_SHORT).show();
                }
            });

            SharedPreferences sharedPreferences = getSharedPreferences("BOOKSHELF", MODE_PRIVATE);
            Gson gson = new Gson();
            String userJson = sharedPreferences.getString("user", null);
            User currentUser = gson.fromJson(userJson, User.class);

            //Add to cart button
            Button addToCartButton = findViewById(R.id.addToCartButton);
            addToCartButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    FirebaseFirestore firestore = FirebaseFirestore.getInstance();

                    firestore.collection("products")
                            .whereEqualTo("title", title)
                            .get()
                            .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                                        DocumentSnapshot productDocument = task.getResult().getDocuments().get(0);
                                        long availableStock = productDocument.getLong("quantity") != null ? productDocument.getLong("quantity") : 0;

                                        // Check if the product is already in the cart
                                        firestore.collection("cart")
                                                .whereEqualTo("product", title)
                                                .whereEqualTo("user", currentUser.getEmail())
                                                .get()
                                                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                                        if (task.isSuccessful() && !task.getResult().isEmpty()) {
                                                            // Product already in cart, update quantity
                                                            DocumentSnapshot document = task.getResult().getDocuments().get(0);
                                                            String documentId = document.getId();
                                                            long currentQty = document.getLong("qty") != null ? document.getLong("qty") : 0;

                                                            long newQty = currentQty + selectedQuantity; // Ensure correct update

                                                            if (newQty > availableStock) {
                                                                Toast.makeText(SingleProductView.this, "Not enough stock available!", Toast.LENGTH_SHORT).show();

                                                            } else {
                                                                firestore.collection("cart")
                                                                        .document(documentId)
                                                                        .update("qty", newQty)
                                                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                                            @Override
                                                                            public void onSuccess(Void unused) {
                                                                                Toast.makeText(SingleProductView.this, "Cart updated!", Toast.LENGTH_SHORT).show();
                                                                            }
                                                                        })
                                                                        .addOnFailureListener(new OnFailureListener() {
                                                                            @Override
                                                                            public void onFailure(@NonNull Exception e) {
                                                                                Toast.makeText(SingleProductView.this, "Failed to update cart: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                                            }
                                                                        });
                                                            }


                                                        } else {

                                                            // Product not in cart
                                                            HashMap<String, Object> cartDocument = new HashMap<>();
                                                            cartDocument.put("product", title);
                                                            cartDocument.put("qty", selectedQuantity);
                                                            cartDocument.put("user", currentUser.getEmail());
                                                            cartDocument.put("price", price);

                                                            firestore.collection("cart").add(cartDocument)
                                                                    .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                                                        @Override
                                                                        public void onSuccess(DocumentReference documentReference) {
                                                                            Toast.makeText(SingleProductView.this, "Added to cart!", Toast.LENGTH_SHORT).show();

                                                                        }
                                                                    })

                                                                    .addOnFailureListener(new OnFailureListener() {
                                                                        @Override
                                                                        public void onFailure(@NonNull Exception e) {
                                                                            Toast.makeText(SingleProductView.this, "Failed to add to cart: " + e.getMessage(), Toast.LENGTH_SHORT).show();

                                                                        }
                                                                    });


                                                        }

                                                    }
                                                });

                                    }
                                }
                            });

                }
            });

        } else {
            Toast.makeText(this, "Product details not found!", Toast.LENGTH_SHORT).show();
        }

    }


    private void checkStockAndUpdateUI(String title) {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        firestore.collection("products")
                .whereEqualTo("title", title)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Long stockQuantity = document.getLong("quantity");
                            TextView quantityTextView = findViewById(R.id.singleProductTvQuantity);
                            Button buyNowButton = findViewById(R.id.buyNowButton);

                            if (stockQuantity != null) {
                                if (stockQuantity == 0) {
                                    buyNowButton.setEnabled(false);
                                    singleProductTvPlus.setEnabled(false);
                                    singleProductTvMinus.setEnabled(false);
                                    quantityTextView.setText("0"); // Set to 0 if out of stock
                                } else {
                                    buyNowButton.setEnabled(true);
                                    quantityTextView.setText("1"); // Default to 1 if in stock
                                    availableQuantity = stockQuantity.intValue();
                                }
                            }
                        }
                    } else {
                        Toast.makeText(SingleProductView.this, "Failed to check stock!", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void initiatePayment() {

        SharedPreferences sharedPreferences = getSharedPreferences("BOOKSHELF", MODE_PRIVATE);
        Gson gson = new Gson();
        String userJson = sharedPreferences.getString("user", null);
        User currentUser = gson.fromJson(userJson, User.class);

        // Convert price to double
        double pricePerUnit = Double.parseDouble(getIntent().getStringExtra("productPrice"));
        totalPrice = pricePerUnit * selectedQuantity; // Calculate total price

        Log.i("BookshelfLog", String.valueOf(totalPrice));


        InitRequest req = new InitRequest();
        req.setMerchantId("1225731");       // Merchant ID
        req.setCurrency("LKR");             // Currency code LKR/USD/GBP/EUR/AUD
        req.setAmount(totalPrice);             // Final Amount to be charged
        req.setOrderId(UUID.randomUUID().toString());        // Unique Reference ID
        req.setItemsDescription(singleProductTitle.getText().toString());  // Product title

        // Set customer details
        req.getCustomer().setFirstName(currentUser.getFname());
        req.getCustomer().setLastName(currentUser.getLname());
        req.getCustomer().setEmail(currentUser.getEmail());
        req.getCustomer().setPhone(currentUser.getMobile());

        req.getCustomer().getAddress().setAddress("");
        req.getCustomer().getAddress().setCity("");
        req.getCustomer().getAddress().setCountry("");

        req.getItems().add(new Item(null, singleProductTitle.getText().toString(), selectedQuantity, pricePerUnit));

        Intent intent = new Intent(this, PHMainActivity.class);
        intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);

        payHereLauncher.launch(intent);

    }

    private void saveOrderToFirestore() {

        SharedPreferences sharedPreferences = getSharedPreferences("BOOKSHELF", MODE_PRIVATE);
        Gson gson = new Gson();
        String userJson = sharedPreferences.getString("user", null);
        User currentUser = gson.fromJson(userJson, User.class);

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        Map<String, Object> orderData = new HashMap<>();

        orderData.put("timestamp", FieldValue.serverTimestamp());
        orderData.put("product_title", title);
        orderData.put("qty", selectedQuantity);
        orderData.put("totalPrice", totalPrice);
        orderData.put("user_email", currentUser.getEmail());

        firestore.collection("order").add(orderData)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        firestore.collection("products")
                                .whereEqualTo("title", title)
                                .get()
                                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                        if (task.isSuccessful() && !task.getResult().isEmpty()) {
                                            for (DocumentSnapshot document : task.getResult()) {
                                                Long currentStock = document.getLong("quantity");
                                                if (currentStock != null && currentStock >= selectedQuantity) {
                                                    // Update product stock
                                                    long updatedStock = currentStock - selectedQuantity;
                                                    firestore.collection("products")
                                                            .document(document.getId())
                                                            .update("quantity", updatedStock)
                                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                                @Override
                                                                public void onSuccess(Void unused) {
                                                                    Toast.makeText(SingleProductView.this, "Order placed successfully!", Toast.LENGTH_SHORT).show();
                                                                    checkStockAndUpdateUI(title);
                                                                }
                                                            })
                                                            .addOnFailureListener(new OnFailureListener() {
                                                                @Override
                                                                public void onFailure(@NonNull Exception e) {
                                                                    Toast.makeText(SingleProductView.this, "Failed to update stock!", Toast.LENGTH_SHORT).show();

                                                                }
                                                            });
                                                } else {
                                                    Toast.makeText(SingleProductView.this, "Not enough stock available!", Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        } else {
                                            Toast.makeText(SingleProductView.this, "Product not found!", Toast.LENGTH_SHORT).show();
                                        }

                                    }
                                });

                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(SingleProductView.this, "Fail to add to order to database", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void highlightButton(TextView button) {
        button.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.blue)));
        new Handler().postDelayed(() -> {
            button.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, android.R.color.white)));
        }, 200);  // 200ms delay
    }


}
package lk.javainstitute.bookshelf.navigation;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.UUID;

import lk.javainstitute.bookshelf.R;
import lk.javainstitute.bookshelf.adapter.CartAdapter;
import lk.javainstitute.bookshelf.model.CartData;
import lk.javainstitute.bookshelf.model.ProductData;
import lk.javainstitute.bookshelf.model.User;
import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.Item;
import lk.payhere.androidsdk.model.StatusResponse;

public class CartFragment extends Fragment {
    private FirebaseFirestore db;
    private RecyclerView cartRecyclerView;
    private CartAdapter cartAdapter;
    private ArrayList<CartData> cartList;

    TextView noResultsText;
    private TextView totalPriceTextView;
    double totalPrice;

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

                         //Save to order database
                            saveOrderToFirestore();
                        }
                    }
                } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                    Log.d(TAG, "User canceled the request");
                }
            }
    );

    private void saveOrderToFirestore() {

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        cartRecyclerView = view.findViewById(R.id.recyclerViewCart);
        noResultsText = view.findViewById(R.id.noResultsText);

        db = FirebaseFirestore.getInstance();
        cartList = new ArrayList<>();

        //calculating total price
        cartAdapter = new CartAdapter(requireContext(), cartList, new CartAdapter.OnTotalPriceUpdatedListener() {
            @Override
            public void onTotalPriceUpdated(double totalPrice) {
                // Update the total price UI
                totalPriceTextView.setText("Rs. " + String.format("%.2f", totalPrice));
            }
        });

        new Handler().postDelayed(() -> {
            totalPrice = cartAdapter.calculateTotalPrice();
            totalPriceTextView = view.findViewById(R.id.tvTotalPrice);
            totalPriceTextView.setText("Rs. " + String.format("%.2f", totalPrice));

            Log.i("BookshelfLog", String.valueOf(totalPrice));

        }, 500);  // Delay to ensure data is loaded



        cartRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        cartRecyclerView.setAdapter(cartAdapter);

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("BOOKSHELF", Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String userJson = sharedPreferences.getString("user", null);
        User currentUser = gson.fromJson(userJson, User.class);

        fetchCartData(currentUser.getEmail());

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                CartData cartData = cartList.get(position);

                // Remove from Firestore
                removeCartItemFromFirestore(cartData, position);
            }
        }).attachToRecyclerView(cartRecyclerView);



        //checkOut process
        Button checkoutButton=view.findViewById(R.id.checkoutButton);
        checkoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                initiatePayment();
            }
        });


        return view;
    }

    private void initiatePayment() {

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("BOOKSHELF", Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String userJson = sharedPreferences.getString("user", null);
        User currentUser = gson.fromJson(userJson, User.class);


        InitRequest req = new InitRequest();
        req.setMerchantId("****");       // Merchant ID
        req.setCurrency("LKR");             // Currency code LKR/USD/GBP/EUR/AUD
        req.setAmount(totalPrice);             // Final Amount to be charged
        req.setOrderId(UUID.randomUUID().toString());        // Unique Reference ID
        req.setItemsDescription("Door bell wireless");  // Item description title

        req.getCustomer().setFirstName(currentUser.getFname());
        req.getCustomer().setLastName(currentUser.getLname());
        req.getCustomer().setEmail(currentUser.getEmail());
        req.getCustomer().setPhone(currentUser.getMobile());

        req.getCustomer().getAddress().setAddress("");
        req.getCustomer().getAddress().setCity("");
        req.getCustomer().getAddress().setCountry("");


        Intent intent = new Intent(getContext(), PHMainActivity.class);
        intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);

        payHereLauncher.launch(intent);
        Log.i("BookshelfLog", String.valueOf(totalPrice));


    }


    private void removeCartItemFromFirestore(CartData cartData, int position) {
    db.collection("cart")
            .whereEqualTo("product",cartData.getProductTitle())
            .get()
            .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                @Override
                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        String documentId = task.getResult().getDocuments().get(0).getId();

                        db.collection("cart").document(documentId)
                                .delete()
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {
                                        cartList.remove(position);
                                        cartAdapter.notifyItemRemoved(position);

                                        // Update total price
                                        double totalPrice = calculateTotalPrice();  // Calculate the new total price
                                        updateTotalPrice(totalPrice);  // Update total price in UI

                                        Toast.makeText(getContext(), "Item removed from cart", Toast.LENGTH_SHORT).show();

                                        if (cartList.isEmpty()) {
                                            noResultsText.setVisibility(View.VISIBLE);
                                        }
                                    }
                                })
                                .addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        Toast.makeText(getContext(), "Failed to remove item", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                }
            });

    }

    private void fetchCartData(String userEmail) {
        db.collection("cart")
                .whereEqualTo("user",userEmail)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            cartList.clear(); // Clear the existing list
                            for (DocumentSnapshot snapshot : task.getResult()) {
                                String productName = snapshot.getString("product");
                                String imageUrl = "https://672f-112-134-133-66.ngrok-free.app/ImageTest/uploads/" + productName + "_product.png";
                                int quantity = snapshot.getLong("qty").intValue();
                                String price=snapshot.getString("price");

                                // Create ProductData object
                                cartList.add(new CartData(
                                        productName,
                                        quantity,
                                        imageUrl,
                                        Double.parseDouble(price)
                                ));

                            }
                            cartAdapter.notifyDataSetChanged(); // Notify adapter of data changes

                            // Show "No Results" message if cart is empty
                            if (cartList.isEmpty()) {
                                noResultsText.setVisibility(View.VISIBLE);
                            } else {
                                noResultsText.setVisibility(View.GONE);
                            }
                        }
                    }
                });
    }

    private void updateTotalPrice(double totalPrice) {
        totalPriceTextView.setText("Total: Rs. " + totalPrice);
    }

    public double calculateTotalPrice() {
        double total = 0.0;

        for (CartData cartData : cartList) {
            total += cartData.getProductPrice() * cartData.getCartQty();
        }

        return total;
    }


}
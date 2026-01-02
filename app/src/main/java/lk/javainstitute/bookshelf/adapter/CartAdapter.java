package lk.javainstitute.bookshelf.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

import lk.javainstitute.bookshelf.R;
import lk.javainstitute.bookshelf.model.CartData;


public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    ArrayList<CartData> cartDataArrayList;
    private Context context;  // Added context for starting activity

    private FirebaseFirestore db;

    private OnTotalPriceUpdatedListener totalPriceUpdatedListener;


    public interface OnTotalPriceUpdatedListener {
        void onTotalPriceUpdated(double totalPrice);
    }

    public CartAdapter(Context context, ArrayList<CartData> cartDataArrayList, OnTotalPriceUpdatedListener listener) {
        this.context = context;
        this.cartDataArrayList = cartDataArrayList;
        this.db = FirebaseFirestore.getInstance();
        this.totalPriceUpdatedListener = listener; // Set the listener

    }


    @NonNull
    @Override
    public CartAdapter.CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View inflatedView = layoutInflater.inflate(R.layout.cart_item, parent, false);
        CartViewHolder cartViewHolder = new CartViewHolder(inflatedView);

        return cartViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull CartAdapter.CartViewHolder holder, int position) {
        CartData cartData = cartDataArrayList.get(position);
        String cartProductTitle = cartData.getProductTitle();
        holder.cartProductTitle.setText(cartProductTitle);

        // Set initial quantity
        holder.tvQuantity.setText(String.valueOf(cartData.getCartQty()));

        // Set click listeners for + and -
        holder.tvPlus.setOnClickListener(v -> {
            int currentQuantity = Integer.parseInt(holder.tvQuantity.getText().toString());
            checkAvailableQuantity(cartProductTitle, currentQuantity, holder,true);

            // Change background color dynamically
            holder.tvPlus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), R.color.blue)));

            // Reset color after delay
            new Handler().postDelayed(() -> {
                holder.tvPlus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.white)));
            }, 200);  // 200ms delay
        });

        holder.tvMinus.setOnClickListener(v -> {
            int currentQuantity = Integer.parseInt(holder.tvQuantity.getText().toString());
            if (currentQuantity > 1) {
                updateCartQuantity(cartProductTitle, currentQuantity - 1, holder);
            }

            // Change background color dynamically
            holder.tvMinus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), R.color.blue)));

            // Reset color after delay
            new Handler().postDelayed(() -> {
                holder.tvMinus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.white)));
            }, 200);
        });


        double productPrice = cartData.getProductPrice();
        holder.cartProductPrice.setText("Rs. " + Double.toString(productPrice));


        Glide.with(holder.itemView.getContext())
                .load(cartData.getProductImageUrl())  // Use URL instead of local resource
                .placeholder(R.drawable.default_image)  // Show placeholder while loading
                .error(R.drawable.error_image)  // Show error image if loading fails
                .into(holder.productImage);


    }

    private void checkAvailableQuantity(String productName, int currentQuantity, CartViewHolder holder,boolean isIncrease) {
        db.collection("products").whereEqualTo("title", productName).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        DocumentSnapshot documentSnapshot = task.getResult().getDocuments().get(0);

                        int availableQuantity = documentSnapshot.getLong("quantity").intValue();

                        if (isIncrease && currentQuantity < availableQuantity) {
                            int newQuantity = currentQuantity + 1;
                            updateCartQuantity(productName, newQuantity, holder);
                        } else if (!isIncrease) {
                            int newQuantity = currentQuantity - 1;
                            updateCartQuantity(productName, newQuantity, holder);
                        } else {
                            Toast.makeText(context, "Not enough stock a vailable", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

    }

    private void updateCartQuantity(String productName, int newQuantity, CartViewHolder holder) {
        db.collection("cart")
                .whereEqualTo("product", productName)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        DocumentSnapshot documentSnapshot = task.getResult().getDocuments().get(0);
                        db.collection("cart").document(documentSnapshot.getId())
                                .update("qty", newQuantity)
                                .addOnSuccessListener(aVoid -> {
                                    holder.tvQuantity.setText(String.valueOf(newQuantity));

                                    // Update the local cart data
                                    for (CartData cartItem : cartDataArrayList) {
                                        if (cartItem.getProductTitle().equals(productName)) {
                                            cartItem.setCartQty(newQuantity);
                                            break;
                                        }
                                    }

                                    // Notify CartFragment to update the total price
                                    if (totalPriceUpdatedListener != null) {
                                        double totalPrice = calculateTotalPrice(); // Recalculate total price
                                        totalPriceUpdatedListener.onTotalPriceUpdated(totalPrice); // Update the total price
                                    }

                                    // Notify the adapter to refresh the UI
                                    this.notifyDataSetChanged();

                                })
                                .addOnFailureListener(e -> Toast.makeText(context, "Failed to update cart", Toast.LENGTH_SHORT).show());
                    }
                });
    }

    @Override
    public int getItemCount() {
        return cartDataArrayList.size();
    }

    public double calculateTotalPrice() {
        double total = 0.0;

        for (CartData cartData : cartDataArrayList) {
            if (cartData.getProductPrice() == 0.0 || cartData.getCartQty() == 0) {
                continue; // Skip invalid entries
            }
            total += cartData.getProductPrice() * cartData.getCartQty();
        }

        Log.d("BookshelfLog", "Total Price: " + total); // Debugging log to check if the total is correct
        return total;
    }



    static class CartViewHolder extends RecyclerView.ViewHolder {

        ImageView productImage;
        TextView cartProductTitle;
        TextView cartProductPrice;

        TextView tvMinus, tvQuantity, tvPlus;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImage);
            cartProductTitle = itemView.findViewById(R.id.cartProductTitle);
            cartProductPrice = itemView.findViewById(R.id.cartProductPrice);
            tvMinus = itemView.findViewById(R.id.tvMinus);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvPlus = itemView.findViewById(R.id.tvPlus);
        }
    }
}

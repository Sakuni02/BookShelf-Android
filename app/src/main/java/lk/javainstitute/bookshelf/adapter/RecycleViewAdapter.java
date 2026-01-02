package lk.javainstitute.bookshelf.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

import lk.javainstitute.bookshelf.R;
import lk.javainstitute.bookshelf.SingleProductView;
import lk.javainstitute.bookshelf.model.ProductData;

public class RecycleViewAdapter extends RecyclerView.Adapter<RecycleViewAdapter.RecyclerViewHolder> {
    ArrayList<ProductData> productDataArrayList;
    private Context context;  // Added context for starting activity

    public RecycleViewAdapter(Context context,ArrayList<ProductData> productDataArrayList){
        this.context = context;
        this.productDataArrayList=productDataArrayList;
    }


    @NonNull
    @Override
    public RecyclerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View inflatedView = layoutInflater.inflate(R.layout.product_item, parent, false);
        RecyclerViewHolder recyclerViewHolder = new RecyclerViewHolder(inflatedView);

        return recyclerViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerViewHolder holder, int position) {
        ProductData productData = productDataArrayList.get(position);
        String productTitle = productData.getProductTitle();
        String productDescription=productData.getDescription();
        String productAuthor=productData.getProductAuthor();
        String productLocation=productData.getProductLocation();
        String productCondition=productData.getProductCondition();
        holder.productTitle.setText(productTitle);
        double productPrice=productData.getProductPrice();
        holder.productPrice.setText("Rs. " + Double.toString(productPrice));


        Glide.with(holder.itemView.getContext())
                .load(productData.getProductImageUrl())  // Use URL instead of local resource
                .placeholder(R.drawable.default_image)  // Show placeholder while loading
                .error(R.drawable.error_image)  // Show error image if loading fails
                .into(holder.productImage);

        // Item Click Listener to Open SingleProductViewActivity**
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), SingleProductView.class);
            intent.putExtra("productTitle", productTitle);
            intent.putExtra("productDescription",productDescription);
            intent.putExtra("productAuthor",productAuthor);
            intent.putExtra("productLocation",productLocation);
            intent.putExtra("productPrice", String.valueOf(productData.getProductPrice()));
//            intent.putExtra("productPrice", productData.getProdcutPrice());  // Keep as double
            intent.putExtra("productImage", productData.getProductImageUrl());
            intent.putExtra("sellerMobile", productData.getSellerMobile());  // Pass seller's mobile
            intent.putExtra("productQty", String.valueOf(productData.getProductQty()));
            intent.putExtra("productCondition",productCondition);

            v.getContext().startActivity(intent);  // Use v.getContext() instead of context
        });
    }

    @Override
    public int getItemCount() {
        return productDataArrayList.size();
    }

    static class RecyclerViewHolder extends RecyclerView.ViewHolder{
        ImageView productImage;
         TextView productTitle;
         TextView productPrice;

        public RecyclerViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage=itemView.findViewById(R.id.productImage);
            productTitle=itemView.findViewById(R.id.productTitle);
            productPrice=itemView.findViewById(R.id.productPrice);
        }
    }



}

package lk.javainstitute.bookshelf.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import lk.javainstitute.bookshelf.R;
import lk.javainstitute.bookshelf.model.CategoryData;

public class CategoryRecyclerViewAdapter extends RecyclerView.Adapter<CategoryRecyclerViewAdapter.CategoryViewHolder> {

    ArrayList<CategoryData> categoryDataArrayList;
    private OnItemClickListener onItemClickListener;
    private int selectedPosition = RecyclerView.NO_POSITION; // Store selected position

    public interface OnItemClickListener {
        void onItemClick(String categoryName);
    }
    public CategoryRecyclerViewAdapter(ArrayList<CategoryData> categoryDataArrayList, OnItemClickListener listener){
        this.categoryDataArrayList=categoryDataArrayList;
        this.onItemClickListener = listener;

    }


    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater=LayoutInflater.from(parent.getContext());
        View inflatedView=layoutInflater.inflate(R.layout.category_item,parent,false);

        CategoryViewHolder categoryViewHolder=new CategoryViewHolder(inflatedView);

        return categoryViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {

        CategoryData categoryData =categoryDataArrayList.get(position);
        String categoryName=categoryData.getName();
        holder.categoryName.setText(categoryName);

        holder.itemView.setOnClickListener(v -> {
            onItemClickListener.onItemClick(categoryData.getName());
        });

        if (categoryName.equals("Fiction Books")) {
            holder.categoryIcon.setImageResource(R.drawable.cat_fiction_book);
        } else if (categoryName.equals("Cookbooks & Food")) {
            holder.categoryIcon.setImageResource(R.drawable.cat_cook_book);

        } else if (categoryName.equals("Educational & Academic")) {
            holder.categoryIcon.setImageResource(R.drawable.cat_education_book);

        } else if (categoryName.equals("Horror Books")) {
            holder.categoryIcon.setImageResource(R.drawable.cat_horror_book);

        }else if (categoryName.equals("Textbooks")) {
            holder.categoryIcon.setImageResource(R.drawable.cat_textbook);

        }else if (categoryName.equals("Romance Books")) {
            holder.categoryIcon.setImageResource(R.drawable.cat_romance_book);

        } else if (categoryName.equals("Show All")) {
            holder.categoryIcon.setImageResource(R.drawable.ic_show_all);

        }else if (categoryName.equals("Other Books")) {
            holder.categoryIcon.setImageResource(R.drawable.ic_show_all);

        }

        // Highlight selected item
        if (selectedPosition == holder.getAdapterPosition()) {
            holder.categoryCard.setCardBackgroundColor(Color.parseColor("#4A90E2"));
        } else {
            holder.categoryCard.setCardBackgroundColor(Color.WHITE); // Default color
        }

        // Handle Click Event
        holder.itemView.setOnClickListener(v -> {
            int previousPosition = selectedPosition;
            selectedPosition = holder.getAdapterPosition(); // Get updated position
            notifyItemChanged(previousPosition); // Refresh previous selection
            notifyItemChanged(selectedPosition); // Refresh new selection
            onItemClickListener.onItemClick(categoryData.getName());
        });
    }

    @Override
    public int getItemCount() {
        return categoryDataArrayList.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        ImageView categoryIcon;
        TextView categoryName;
        CardView categoryCard;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryIcon=itemView.findViewById(R.id.categoryIcon);
            categoryName=itemView.findViewById(R.id.productTitle);
            categoryCard = itemView.findViewById(R.id.categoryCard); // Reference to CardView

        }
    }
}

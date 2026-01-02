package lk.javainstitute.bookshelf.navigation;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.EventListener;


import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import lk.javainstitute.bookshelf.R;
import lk.javainstitute.bookshelf.adapter.CategoryRecyclerViewAdapter;
import lk.javainstitute.bookshelf.adapter.RecycleViewAdapter;
import lk.javainstitute.bookshelf.model.CategoryData;
import lk.javainstitute.bookshelf.model.ProductData;

public class HomeFragment extends Fragment {
    private FirebaseFirestore db;
    private RecyclerView productRecyclerView;
    private RecycleViewAdapter productAdapter;
    private ArrayList<ProductData> productList;
    private EditText searchText;

    TextView noResultsText;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);
        noResultsText = view.findViewById(R.id.noResultsText);

        db = FirebaseFirestore.getInstance();
        searchText = view.findViewById(R.id.searchText);
        productRecyclerView = view.findViewById(R.id.popularProductsRecycleView);

        productList = new ArrayList<>();
        productAdapter = new RecycleViewAdapter(requireContext(), productList);
        productRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        productRecyclerView.setAdapter(productAdapter);


//category RecyclerView
        ArrayList<CategoryData> categoryDataArrayList = new ArrayList<>();
        categoryDataArrayList.add(new CategoryData("Show All", R.drawable.ic_show_all));
        categoryDataArrayList.add(new CategoryData("Fiction Books", R.drawable.cat_fiction_book));
        categoryDataArrayList.add(new CategoryData("Cookbooks & Food", R.drawable.cat_cook_book));
        categoryDataArrayList.add(new CategoryData("Educational & Academic", R.drawable.cat_education_book));
        categoryDataArrayList.add(new CategoryData("Horror Books", R.drawable.cat_horror_book));
        categoryDataArrayList.add(new CategoryData("Textbooks", R.drawable.cat_textbook));
        categoryDataArrayList.add(new CategoryData("Romance Books", R.drawable.cat_romance_book));
        categoryDataArrayList.add(new CategoryData("Other Books", R.drawable.ic_show_all));


        RecyclerView categoryRecyclerView = view.findViewById(R.id.categoryRecyclerView);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        linearLayoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        categoryRecyclerView.setLayoutManager(linearLayoutManager);
        categoryRecyclerView.setAdapter(new CategoryRecyclerViewAdapter(categoryDataArrayList, null));

        //New Products RecyclerView

//        ArrayList<ProductData> productDataArrayList = new ArrayList<>();
//        productDataArrayList.add(new ProductData(R.drawable.product1, "Atomic Habits", 400.00));
//        productDataArrayList.add(new ProductData(R.drawable.product2, "Girl Moments", 1000.00));
//
//        RecyclerView newProductsRecyclerView = view.findViewById(R.id.newProductsRecycleView);
//        LinearLayoutManager linearLayoutManager1 = new LinearLayoutManager(getContext());
//        linearLayoutManager1.setOrientation(LinearLayoutManager.HORIZONTAL);
//        newProductsRecyclerView.setLayoutManager(linearLayoutManager1);
//        newProductsRecyclerView.setAdapter(new RecycleViewAdapter(requireContext(), productDataArrayList));


        //All Products RecyclerView

        // Inside onCreateView() - Set click listener for category items
        CategoryRecyclerViewAdapter categoryAdapter = new CategoryRecyclerViewAdapter(categoryDataArrayList, new CategoryRecyclerViewAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(String categoryName) {
                if (categoryName.equals("Show All")) {
                    loadAllProducts();  // Show all books again
                } else {
                    filterProductsByCategory(categoryName);
                }
            }
        });
        categoryRecyclerView.setAdapter(categoryAdapter);


        // Load all products initially
        loadAllProducts();

        searchText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                searchBooks(charSequence.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

        // Animation for welcomeText
        TextView welcomeText = view.findViewById(R.id.welcomeText);

        welcomeText.setTranslationY(-30f);  // Start position for the bounce effect

        SpringAnimation springAnimation = new SpringAnimation(welcomeText, DynamicAnimation.TRANSLATION_Y, 0f);
        SpringForce springForce = new SpringForce(0f);
        springForce.setStiffness(SpringForce.STIFFNESS_VERY_LOW);
        springForce.setDampingRatio(SpringForce.DAMPING_RATIO_HIGH_BOUNCY);
        springAnimation.setSpring(springForce);
        springAnimation.start();

        return view;

    }

    private void filterProductsByCategory(String categoryName) {
        db.collection("products")
                .whereEqualTo("permission", "Approved")
                .whereEqualTo("category", categoryName)  // Filter products by category
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot documentSnapshots = task.getResult();
                        productList.clear();
                        AtomicInteger pendingTasks = new AtomicInteger(documentSnapshots.size());

                        if (documentSnapshots.isEmpty()) {
                            noResultsText.setVisibility(View.VISIBLE);
                            return;
                        }
                        for (QueryDocumentSnapshot doc : documentSnapshots) {
                            String productName = String.valueOf(doc.get("title"));
                            String imageUrl = "https://672f-112-134-133-66.ngrok-free.app/ImageTest/uploads/" + productName + "_product.png";

                            String title = doc.getString("title");
                            String sellerEmail = doc.getString("user");

                            db.collection("user")
                                    .whereEqualTo("email", sellerEmail)
                                            .get()
                                                    .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                                        @Override
                                                        public void onComplete(@NonNull Task<QuerySnapshot> userTask) {
                                                            if (userTask.isSuccessful() && !userTask.getResult().isEmpty()) {
                                                                String sellerMobile = userTask.getResult().getDocuments().get(0).getString("mobile");

                                                                int quantity = doc.getLong("quantity").intValue();

                                                                productList.add(new ProductData(
                                                                        imageUrl, doc.getString("title"),
                                                                        Double.parseDouble(doc.getString("price")),
                                                                        doc.getString("description"),
                                                                        doc.getString("author"),
                                                                        doc.getString("location"),
                                                                        sellerMobile,
                                                                        quantity,
                                                                        doc.getString("condition")

                                                                ));
                                                            }

                                                            // Check if all tasks are complete and update UI
                                                            if (pendingTasks.decrementAndGet() == 0) {
                                                                // Show "No Results" message if no products found
                                                                if (productList.isEmpty()) {
                                                                    noResultsText.setVisibility(View.VISIBLE);
                                                                } else {
                                                                    noResultsText.setVisibility(View.GONE);
                                                                }

                                                                // Notify the adapter about the data change
                                                                productRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
                                                                productAdapter.notifyDataSetChanged();
                                                            }

                                                        }
                                                    });







                        }
                        // Show "No Results" message if no books found
                        if (productList.isEmpty()) {
                            noResultsText.setVisibility(View.VISIBLE);
                        } else {
                            noResultsText.setVisibility(View.GONE);
                        }
                        productRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
                        productAdapter.notifyDataSetChanged();
                    }
                });
    }

    private void searchBooks(String query) {

        if (query.isEmpty()) {
            loadAllProducts();
            return;
        }

        String lowercaseQuery = query.toLowerCase(); // Convert user input to lowercase

        // Clear previous results and reset "No Results" text visibility
        productList.clear();
        noResultsText.setVisibility(View.GONE);

        db.collection("products")
                .whereEqualTo("permission", "Approved")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot documentSnapshots = task.getResult();

                        // Temporary list to hold products before updating the UI
                        List<ProductData> tempProductList = new ArrayList<>();
                        AtomicBoolean foundResults = new AtomicBoolean(false);  // Use AtomicBoolean

                        productList.clear();

                        for (QueryDocumentSnapshot doc : documentSnapshots) {

                            String productName = String.valueOf(doc.get("title"));
                            String imageUrl = "https://672f-112-134-133-66.ngrok-free.app/ImageTest/uploads/" + productName + "_product.png";

                            String title = doc.getString("title");
                            String sellerEmail = doc.getString("user");

                            db.collection("user")
                                    .whereEqualTo("email", sellerEmail)
                                    .get()
                                    .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                        @Override
                                        public void onComplete(@NonNull Task<QuerySnapshot> userTask) {
                                            if (userTask.isSuccessful() && !userTask.getResult().isEmpty()) {
                                                String sellerMobile = userTask.getResult().getDocuments().get(0).getString("mobile");

                                                if (title != null && title.toLowerCase().contains(lowercaseQuery)) {

                                                    foundResults.set(true);  // Mark that we found a result

                                                    int quantity = doc.getLong("quantity").intValue();

                                                    tempProductList.add(new ProductData(
                                                            imageUrl, doc.getString("title"),
                                                            Double.parseDouble(doc.getString("price")),
                                                            doc.getString("description"),
                                                            doc.getString("author"), doc.getString("location"),
                                                            sellerMobile, quantity,
                                                            doc.getString("condition"))
                                                    );
                                                }


                                            }
                                            // After all user tasks are complete, update the UI
                                            if (userTask.isComplete()) {
                                                // Only update the UI once after processing all products
                                                productList.clear();  // Clear the old data

                                                // Add all valid results to productList
                                                productList.addAll(tempProductList);

                                                // Show "No Results" text if no valid products found
                                                if (foundResults.get()) {  // Use get() to retrieve the value
                                                    noResultsText.setVisibility(View.GONE);
                                                } else {
                                                    noResultsText.setVisibility(View.VISIBLE);
                                                }

                                                productAdapter.notifyDataSetChanged();  // Notify adapter after all results are processed
                                            }

                                        }
                                    });

                        }

                        productRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
                    }
                });
    }


    private void loadAllProducts() {
        db.collection("products")
                .whereEqualTo("permission", "Approved")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            QuerySnapshot documentSnapshots = task.getResult();
                            productList.clear();
                            for (DocumentSnapshot snapshot : documentSnapshots) {
                                String productName = String.valueOf(snapshot.get("title"));
                                String imageUrl = "https://672f-112-134-133-66.ngrok-free.app/ImageTest/uploads/" + productName + "_product.png";
                                String sellerEmail = snapshot.getString("user");
                                db.collection("user")
                                        .whereEqualTo("email", sellerEmail)
                                        .get()
                                        .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                            @Override
                                            public void onComplete(@NonNull Task<QuerySnapshot> userTask) {
                                                if (userTask.isSuccessful() && !userTask.getResult().isEmpty()) {
                                                    String sellerMobile = userTask.getResult().getDocuments().get(0).getString("mobile");

                                                    int quantity = snapshot.getLong("quantity").intValue();

                                                    productList.add(new ProductData(
                                                            imageUrl,
                                                            snapshot.getString("title"),
                                                            Double.parseDouble(snapshot.getString("price")),
                                                            snapshot.getString("description"),
                                                            snapshot.getString("author"),
                                                            snapshot.getString("location"),
                                                            sellerMobile,
                                                            quantity,
                                                            snapshot.getString("condition")
                                                    ));
                                                    productAdapter.notifyDataSetChanged();
                                                }
                                                // Show "No Results" message if no books found
                                                if (productList.isEmpty()) {
                                                    noResultsText.setVisibility(View.VISIBLE);
                                                } else {
                                                    noResultsText.setVisibility(View.GONE);
                                                }
                                            }
                                        });
                            }
                            productRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
                        }
                    }
                });
    }

}
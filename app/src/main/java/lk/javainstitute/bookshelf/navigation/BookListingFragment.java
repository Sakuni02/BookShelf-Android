package lk.javainstitute.bookshelf.navigation;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import lk.javainstitute.bookshelf.MainActivity;
import lk.javainstitute.bookshelf.R;
import lk.javainstitute.bookshelf.SigninActivity;
import lk.javainstitute.bookshelf.SignupActivity;
import lk.javainstitute.bookshelf.model.ApiService;
import lk.javainstitute.bookshelf.model.CategoryData;
import lk.javainstitute.bookshelf.model.FileUtils;
import lk.javainstitute.bookshelf.model.RetrofitClient;
import lk.javainstitute.bookshelf.model.User;
import lk.javainstitute.bookshelf.model.Validations;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookListingFragment extends Fragment {
    private EditText authorName;
    private EditText bookDescription;
    private EditText bookPrice;
    private EditText bookTitle;
    private EditText userLocation;
    private EditText bookQuantity;
    private Spinner spinnerCategory;
    private RadioGroup rgCondition;

    private ApiService apiService;

    private ImageView uploadedImage;

    private Uri imageUri;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_book_listing, container, false);

        bookTitle = view.findViewById(R.id.bookTitle);
        authorName = view.findViewById(R.id.authorName);
        bookDescription = view.findViewById(R.id.bookDescription);
        bookPrice = view.findViewById(R.id.bookPrice);
        bookQuantity = view.findViewById(R.id.bookQuantity);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        userLocation = view.findViewById(R.id.userLocation);
//        uploadIcon = view.findViewById(R.id.uploadIcon);
        rgCondition = view.findViewById(R.id.rgCondition);

        uploadedImage = view.findViewById(R.id.uploadedImage);

        apiService = RetrofitClient.getClient().create(ApiService.class);

        Button selectProductImage = view.findViewById(R.id.selectProductImage);
        selectProductImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openFileChooser();
            }
        });

        ArrayList<CategoryData> arrayList = new ArrayList<>();
        arrayList.add(new CategoryData(R.drawable.cat_select, "Select Category"));
        arrayList.add(new CategoryData(R.drawable.cat_cook_book, "Cookbooks & Food"));
        arrayList.add(new CategoryData(R.drawable.cat_education_book, "Educational & Academic"));
        arrayList.add(new CategoryData(R.drawable.cat_fiction_book, "Fiction Books"));
        arrayList.add(new CategoryData(R.drawable.cat_horror_book, "Horror Books"));
        arrayList.add(new CategoryData(R.drawable.cat_textbook, "Textbooks"));
        arrayList.add(new CategoryData(R.drawable.cat_romance_book, "Romance Books"));
        arrayList.add(new CategoryData(R.drawable.ic_show_all, "Other Books"));

        CategoryAdapter arrayAdapter = new CategoryAdapter(
                requireContext(),
                R.layout.category_spinner_item,
                arrayList
        );

        spinnerCategory.setAdapter(arrayAdapter);

        Button submitBookButton = view.findViewById(R.id.submitBookButton);
        submitBookButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String title = String.valueOf(bookTitle.getText());
                String author = String.valueOf(authorName.getText());
                String description = String.valueOf(bookDescription.getText());
                String price = String.valueOf(bookPrice.getText());
                String quantity = String.valueOf(bookQuantity.getText());
                String location = String.valueOf(userLocation.getText());
                CategoryData selectedCategory = (CategoryData) spinnerCategory.getSelectedItem();
                String category = selectedCategory.getName();
                String condition = getSelectedCondition();


                SharedPreferences sharedPreferences = getActivity().getSharedPreferences("BOOKSHELF", Context.MODE_PRIVATE);
                String userJson = sharedPreferences.getString("user", null);
                Gson gson = new Gson();
                User user = gson.fromJson(userJson, User.class);
                String userEmail = user.getEmail();


                if (title.isBlank()) {
                    Toast.makeText(getContext(), "Please enter a title", Toast.LENGTH_SHORT).show();

                } else if (author.isBlank()) {
                    Toast.makeText(getContext(), "Please enter a Author", Toast.LENGTH_SHORT).show();

                } else if (description.isBlank()) {
                    Toast.makeText(getContext(), "Please enter a Description", Toast.LENGTH_SHORT).show();

                } else if (price.isBlank()) {
                    Toast.makeText(getContext(), "Please enter a price", Toast.LENGTH_SHORT).show();

                } else if (!Validations.isDouble(price)) {
                    Toast.makeText(getContext(), "Invalid Price", Toast.LENGTH_SHORT).show();

                } else if ((Double.parseDouble(price) <= 0)) {
                    Toast.makeText(getContext(), "Invalid Price", Toast.LENGTH_SHORT).show();

                } else if (condition.isEmpty()) {
                    Toast.makeText(getContext(), "Please select a condition", Toast.LENGTH_SHORT).show();

                } else if (quantity.isBlank()) {
                    Toast.makeText(getContext(), "Please enter a quantity", Toast.LENGTH_SHORT).show();

                } else if (Integer.parseInt(quantity) <= 0) {
                    Toast.makeText(getContext(), "Invalid quantity", Toast.LENGTH_SHORT).show();

                } else if (category.equals("Select Category")) {
                    Toast.makeText(getContext(), "Please select a category", Toast.LENGTH_SHORT).show();

                } else if (location.isBlank()) {
                    Toast.makeText(getContext(), "Please enter your location", Toast.LENGTH_SHORT).show();

                } else {
                    Timestamp currentDate = Timestamp.now();

//                    Database insert code goes here

                    if (imageUri != null) {
                        uploadImage(title);

                        int qty = Integer.parseInt(quantity);

                        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
                        HashMap<String, Object> productDocument = new HashMap<>();
                        productDocument.put("title", title);
                        productDocument.put("author", author);
                        productDocument.put("description", description);
                        productDocument.put("price", price);
                        productDocument.put("quantity", qty);
                        productDocument.put("category", category);
                        productDocument.put("condition", condition);
                        productDocument.put("user", userEmail);
                        productDocument.put("location", location);
                        productDocument.put("date", currentDate);
                        productDocument.put("permission", "Pending");

                        firestore.collection("products").add(productDocument)
                                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                    @Override
                                    public void onSuccess(DocumentReference documentReference) {

                                        //Reset all the components
                                        bookTitle.setText("");
                                        authorName.setText("");
                                        bookDescription.setText("");
                                        bookPrice.setText("");
                                        bookQuantity.setText("");
                                        userLocation.setText("");
                                        spinnerCategory.setSelection(0);
                                        rgCondition.clearCheck();
                                        uploadedImage.setImageResource(R.drawable.default_image);

                                        Toast.makeText(getContext(), "Book added successfully wait for the admin permission", Toast.LENGTH_SHORT).show();

                                    }
                                })
                                .addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        Toast.makeText(getContext(), "Something went wrong with product registration", Toast.LENGTH_SHORT).show();

                                    }
                                });


                    } else {
                        Toast.makeText(getContext(), "Please add a image", Toast.LENGTH_SHORT).show();
                    }


                }


            }
        });

        return view;
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), imageUri);
                uploadedImage.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    private void uploadImage(String title) {
        File file = FileUtils.getFileFromUri(requireContext(), imageUri);
        RequestBody requestFile = RequestBody.create(MediaType.parse(requireActivity().getContentResolver().getType(imageUri)), file);
        MultipartBody.Part body = MultipartBody.Part.createFormData("image", title + "_product.png", requestFile);

        apiService.uploadImage(body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Log.i("BookshelfLog", "Profile Image Uploaded!");
                } else {
                    Log.e("BookshelfLog", "Profile Image Upload failed!");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("BookshelfLog", "Error: " + t.getMessage());
            }
        });
    }

    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, 1);
    }

    private String getSelectedCondition() {
        int selectedId = rgCondition.getCheckedRadioButtonId();
        if (selectedId == R.id.rbNew) {
            return "New";
        } else if (selectedId == R.id.rbUsed) {
            return "Used";
        } else {
            return "";
        }
    }

}

class CategoryAdapter extends ArrayAdapter<CategoryData> {

    List<CategoryData> categoryDataList;

    int layout;

    public CategoryAdapter(@NonNull Context context, int resource, @NonNull List<CategoryData> objects) {
        super(context, resource, objects);
        categoryDataList = objects;
        layout = resource;
    }

    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(layout, parent, false);
        ImageView imageView1 = view.findViewById(R.id.imageView1);
        TextView textView1 = view.findViewById(R.id.textView1);

        CategoryData categoryData = categoryDataList.get(position);
        imageView1.setImageResource(categoryData.getCategoryResourceTd());
        textView1.setText(categoryData.getName());

        return view;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        return getDropDownView(position, convertView, parent);

    }
}


package lk.javainstitute.bookshelf.navigation;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;

import java.io.File;
import java.io.IOException;

import lk.javainstitute.bookshelf.R;
import lk.javainstitute.bookshelf.SignupActivity;
import lk.javainstitute.bookshelf.model.ApiService;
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


public class UserProfileFragment extends Fragment {

    private Uri imageUri;

    private ApiService apiService;

    private ImageView profileImage;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_profile, container, false);

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("BOOKSHELF", Context.MODE_PRIVATE);

        Gson gson = new Gson();
        String userJson = sharedPreferences.getString("user", null);
        User currentUser = gson.fromJson(userJson, User.class);
        String imageUrl="https://672f-112-134-133-66.ngrok-free.app/ImageTest/uploads/"+currentUser.getEmail()+"_profile.png";

        profileImage=view.findViewById(R.id.profileImage);

        Glide.with(requireContext())
                .load(imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .placeholder(R.drawable.ic_user)
                .skipMemoryCache(true)
                .into(profileImage);


        apiService = RetrofitClient.getClient().create(ApiService.class);


        TextView firstNameText = view.findViewById(R.id.profileFname);
        TextView lastNameText = view.findViewById(R.id.profileLname);
        TextView emailText = view.findViewById(R.id.profileEmail);
        emailText.setEnabled(false);
        TextView mobileText=view.findViewById(R.id.profileMobile);

        TextView selectProfileImage=view.findViewById(R.id.selectProfileImage);
        selectProfileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openFileChooser();
            }
        });


            firstNameText.setText(currentUser.getFname());
            lastNameText.setText(currentUser.getLname());
            emailText.setText(currentUser.getEmail());
            mobileText.setText(currentUser.getMobile());


            Button saveChangesButton =view.findViewById(R.id.saveButton);
            saveChangesButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String newFirstName = String.valueOf(firstNameText.getText());
                    String newLastName = String.valueOf(lastNameText.getText());
                    String newMobile = String.valueOf(mobileText.getText());

                    if (newFirstName.isEmpty()) {
                        Toast.makeText(getContext(), "Please enter your first name", Toast.LENGTH_SHORT).show();
                    } else if (newLastName.isEmpty()) {
                        Toast.makeText(getContext(), "Please enter your last name", Toast.LENGTH_SHORT).show();
                    }else if(newMobile.isEmpty()){
                        Toast.makeText(getContext(), "Please enter a mobile", Toast.LENGTH_SHORT).show();
                    } else if (!Validations.isMobileNumberValid(newMobile)) {
                        Toast.makeText(getContext(), "Please enter a valid mobile number", Toast.LENGTH_SHORT).show();
                    } else {

                        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
                        firestore.collection("user")
                                        .whereEqualTo("email",currentUser.getEmail())
                                                .get()
                                                        .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                                            @Override
                                                            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                                                if (task.isSuccessful()) {
                                                                    QuerySnapshot documentSnapshots = task.getResult();
                                                                   String docId= documentSnapshots.getDocuments().get(0).getId();
                                                                    firestore.collection("user").document(docId)
                                                                            .update("fname", newFirstName,
                                                                                    "lname", newLastName,
                                                                                    "mobile", newMobile)
                                                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                                                @Override
                                                                                public void onSuccess(Void unused) {
                                                                                    currentUser.setFname(newFirstName);
                                                                                    currentUser.setLname(newLastName);
                                                                                    currentUser.setMobile(newMobile);

                                                                                    SharedPreferences   sharedPreferences = getActivity().getSharedPreferences("BOOKSHELF", Context.MODE_PRIVATE);
                                                                                    SharedPreferences.Editor editor=sharedPreferences.edit();

                                                                                    String userJson=gson.toJson(currentUser);

                                                                                    editor.putString("user",userJson);
                                                                                    editor.apply();

                                                                                    if (imageUri != null) {
                                                                                        uploadImage(currentUser.getEmail());

                                                                                    }else {
                                                                                        Log.i("Bookshelf","null");
                                                                                    }


                                                                                    Toast.makeText(getContext(), "Profile Updated", Toast.LENGTH_SHORT).show();

                                                                                }
                                                                            })
                                                                            .addOnFailureListener(new OnFailureListener() {
                                                                                @Override
                                                                                public void onFailure(@NonNull Exception e) {
                                                                                    Toast.makeText(getContext(), "Update Failed", Toast.LENGTH_SHORT).show();

                                                                                }
                                                                            });
                                                                }
                                                            }
                                                        });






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
                profileImage.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    private void uploadImage(String email){
        Log.i("Bookshelf",email);
        Log.i("Bookshelf", String.valueOf(imageUri));

        File file = FileUtils.getFileFromUri(requireContext(), imageUri);
        RequestBody requestFile = RequestBody.create(MediaType.parse(requireActivity().getContentResolver().getType(imageUri)), file);
        MultipartBody.Part body = MultipartBody.Part.createFormData("image", email + "_profile.png", requestFile);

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


}
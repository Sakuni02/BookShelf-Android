package lk.javainstitute.bookshelf;

import android.app.ActivityOptions;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;

import java.util.HashMap;

import lk.javainstitute.bookshelf.model.NetworkChangeReceiver;
import lk.javainstitute.bookshelf.model.User;
import lk.javainstitute.bookshelf.model.Validations;

public class SignupActivity extends AppCompatActivity {


    private SharedPreferences sharedPreferences;
    private NetworkChangeReceiver networkChangeReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        Button btnSignin=findViewById(R.id.btnSignin);
        btnSignin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(SignupActivity.this, SigninActivity.class);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(SignupActivity.this);
                startActivity(intent, options.toBundle());

            }
        });

        //Register to the application
        Button btnSignup=findViewById(R.id.btnSignup);
        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                EditText etEmail = findViewById(R.id.etEmail);
                EditText etPassword = findViewById(R.id.etPassword);
                EditText etFirstname = findViewById(R.id.etFname);
                EditText etLastname = findViewById(R.id.etLname);
                EditText etMobile = findViewById(R.id.etMobile);

                String email = String.valueOf(etEmail.getText());
                String password = String.valueOf(etPassword.getText());
                String firstName = String.valueOf(etFirstname.getText());
                String lastName = String.valueOf(etLastname.getText());
                String mobile = String.valueOf(etMobile.getText());

                if(email.isEmpty()){
                    Toast.makeText(SignupActivity.this, "Please enter an email", Toast.LENGTH_SHORT).show();
                } else if (!Validations.isEmailValid(email)) {
                    Toast.makeText(SignupActivity.this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
                } else if (password.isEmpty()) {
                    Toast.makeText(SignupActivity.this, "Please enter a password", Toast.LENGTH_SHORT).show();
                } else if (!Validations.isPasswordValid(password)) {
                    Toast.makeText(SignupActivity.this, "Please enter a valid password", Toast.LENGTH_SHORT).show();
                } else if (firstName.isEmpty()) {
                    Toast.makeText(SignupActivity.this, "Please enter your First name", Toast.LENGTH_SHORT).show();
                } else if (lastName.isEmpty()) {
                    Toast.makeText(SignupActivity.this, "Please enter your Last name", Toast.LENGTH_SHORT).show();
                } else if (mobile.isEmpty()) {
                    Toast.makeText(SignupActivity.this, "Please enter a mobile number", Toast.LENGTH_SHORT).show();
                } else if (!Validations.isMobileNumberValid(mobile)) {
                    Toast.makeText(SignupActivity.this, "Please enter a valid mobile number", Toast.LENGTH_SHORT).show();
                }else {

                    FirebaseFirestore firestore = FirebaseFirestore.getInstance();
                    firestore.collection("user")
                            .whereEqualTo("email",etEmail.getText().toString())
                            .get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                    if (task.isSuccessful()) {
                                        QuerySnapshot documentSnapshots = task.getResult();
                                        if (documentSnapshots.size() == 1) {
                                            //user with email already registered
                                            Toast.makeText(SignupActivity.this, "This email is already registered", Toast.LENGTH_SHORT).show();

                                        } else {
                                            //user with email not registered
                                            HashMap<String, Object> userDocument=new HashMap<>();
                                            userDocument.put("email", email);
                                            userDocument.put("password", password);
                                            userDocument.put("fname", firstName);
                                            userDocument.put("lname", lastName);
                                            userDocument.put("mobile", mobile);

                                            firestore.collection("user").add(userDocument)
                                                    .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                                        @Override
                                                        public void onSuccess(DocumentReference documentReference) {


                                                                User user=new User();
                                                                user.setEmail(email);
                                                                user.setFname(firstName);
                                                                user.setLname(lastName);
                                                                user.setMobile(mobile);
                                                                user.setPassword(password);

                                                                Gson gson=new Gson();
                                                                String userJson=gson.toJson(user);
                                                                sharedPreferences = getSharedPreferences("BOOKSHELF", MODE_PRIVATE);
                                                                SharedPreferences.Editor editor=sharedPreferences.edit();
                                                                editor.putString("user",userJson);
                                                                editor.apply();
                                                                 Log.i("BookshelfLog","User ekenek success");



                                                                Toast.makeText(SignupActivity.this, "User Registered Successfully", Toast.LENGTH_SHORT).show();
                                                                Intent intent = new Intent(SignupActivity.this, SigninActivity.class);
                                                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                                                ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(SignupActivity.this);
                                                                startActivity(intent, options.toBundle());
                                                                finish();
//
                                                        }
                                                    })

                                                    .addOnFailureListener(new OnFailureListener() {
                                                        @Override
                                                        public void onFailure(@NonNull Exception e) {
                                                            Toast.makeText(SignupActivity.this, "Error adding user to Firebase", Toast.LENGTH_SHORT).show();
                                                        }
                                                    });


                                        }
                                    }
                                }
                            });

                }

            }
        });

        networkChangeReceiver=new NetworkChangeReceiver();
        IntentFilter filter=new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkChangeReceiver,filter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(networkChangeReceiver);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

}
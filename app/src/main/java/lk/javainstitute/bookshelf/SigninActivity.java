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
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;

import lk.javainstitute.bookshelf.model.NetworkChangeReceiver;
import lk.javainstitute.bookshelf.model.User;
import lk.javainstitute.bookshelf.model.Validations;

public class SigninActivity extends AppCompatActivity {
    private NetworkChangeReceiver networkChangeReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

       SharedPreferences sharedPreferences = getSharedPreferences("BOOKSHELF", MODE_PRIVATE);

        if (sharedPreferences.contains("user")) {

            Log.i("BookshelfLog","log ekata yanawa");

            String userJson = sharedPreferences.getString("user", null);

            Gson gson = new Gson();
            User user = gson.fromJson(userJson, User.class);

            Intent intent =new Intent(SigninActivity.this,MainActivity.class);
            intent.putExtra("userEmail",user.getEmail());
            startActivity(intent);
            finish();

        }else {

            Button registerButton = findViewById(R.id.signupButton);
            registerButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(SigninActivity.this, SignupActivity.class);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(SigninActivity.this);
                    startActivity(intent, options.toBundle());

                }
            });

            //Login to the application
            Button signinButton = findViewById(R.id.saveButton);
            signinButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    EditText signinEmail = findViewById(R.id.signinEmail);
                    EditText signinpassword = findViewById(R.id.signinPassword);

                    String email = String.valueOf(signinEmail.getText());
                    String password = String.valueOf(signinpassword.getText());

                    if (email.isBlank()) {
                        Toast.makeText(SigninActivity.this, "Please enter a email", Toast.LENGTH_SHORT).show();
                    } else if (!Validations.isEmailValid(email)) {
                        Toast.makeText(SigninActivity.this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
                    } else if (password.isEmpty()) {
                        Toast.makeText(SigninActivity.this, "Please enter a password", Toast.LENGTH_SHORT).show();

                    } else if (!Validations.isPasswordValid(password)) {
                        Toast.makeText(SigninActivity.this, "Please enter a valid password", Toast.LENGTH_SHORT).show();

                    } else {

                        //check user with firebase
                        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
                        firestore.collection("user")
                                .whereEqualTo("email", email)
                                .whereEqualTo("password", password)
                                .get()
                                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                        if (task.isSuccessful()) {
                                            QuerySnapshot documentSnapshots = task.getResult();
                                            if (documentSnapshots.size() == 1) {

                                                User user=new User();
                                                for (DocumentSnapshot document : documentSnapshots.getDocuments()) {
                                                    user.setFname(document.getString("fname"));
                                                    user.setEmail(document.getString("email"));
                                                    user.setLname(document.getString("lname"));
                                                    user.setPassword(document.getString("password"));
                                                    user.setMobile(document.getString("mobile"));
                                                }

                                                Gson gson = new Gson();
                                                String userJson = gson.toJson(user);
                                                SharedPreferences sharedPreferences = getSharedPreferences("BOOKSHELF", MODE_PRIVATE);
                                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                                editor.putString("user", userJson);
                                                editor.apply();
                                                Log.i("BookshelfLog", "User ekenek success");


                                                Intent intent = new Intent(SigninActivity.this, MainActivity.class);

//                                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
//                                                ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(SigninActivity.this);
//                                                startActivity(intent, options.toBundle());
                                                startActivity(intent);
                                                finish();
                                            } else {
                                                //user with email and password not found
                                                Toast.makeText(SigninActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();

                                            }
                                        }
                                    }
                                });

                    }
                }
            });

        }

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
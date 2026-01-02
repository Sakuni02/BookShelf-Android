package lk.javainstitute.bookshelf;

import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.android.material.internal.NavigationMenuItemView;
import com.google.android.material.navigation.NavigationView;
import com.google.api.Context;
import com.google.gson.Gson;

import lk.javainstitute.bookshelf.model.NetworkChangeReceiver;
import lk.javainstitute.bookshelf.model.User;
import lk.javainstitute.bookshelf.navigation.AboutFragment;
import lk.javainstitute.bookshelf.navigation.BookListingFragment;
import lk.javainstitute.bookshelf.navigation.CartFragment;
import lk.javainstitute.bookshelf.navigation.HomeFragment;
import lk.javainstitute.bookshelf.navigation.UserProfileFragment;

public class MainActivity extends AppCompatActivity {

    private NetworkChangeReceiver networkChangeReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawerLayout1), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences sharedPreferences = getSharedPreferences("BOOKSHELF", MODE_PRIVATE);
        DrawerLayout drawerLayout1 = findViewById(R.id.drawerLayout1);
        Toolbar toolbar1 = findViewById(R.id.toolbar1);
        NavigationView navigationView1 = findViewById(R.id.nav_view);


        Gson gson = new Gson();
        String userJson = sharedPreferences.getString("user", null);
        User currentUser = gson.fromJson(userJson, User.class);



        View headerView = navigationView1.getHeaderView(0);
        TextView navHeaderName = headerView.findViewById(R.id.user_name);
        TextView navHeaderEmail = headerView.findViewById(R.id.user_email);

        navHeaderName.setText(currentUser.getFname() +" "+currentUser.getLname());
        navHeaderEmail.setText(currentUser.getEmail());


        loadFragment(new HomeFragment());
        ImageView menuButton = findViewById(R.id.menuButton);
        menuButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DrawerLayout drawerLayout =findViewById(R.id.drawerLayout1);
                if (drawerLayout != null) {
                    drawerLayout.openDrawer(GravityCompat.START); // Open drawer from left
                }

            }
        });

        navigationView1.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                if (item.getItemId()==R.id.nav_home){
                    loadFragment(new HomeFragment());

                } else if (item.getItemId() == R.id.nav_bookListing) {
                    loadFragment(new BookListingFragment());

                }else if (item.getItemId() == R.id.nav_cart) {
                    loadFragment(new CartFragment());

                }else if (item.getItemId() == R.id.nav_about) {
                    loadFragment(new AboutFragment());

                }else if (item.getItemId() == R.id.nav_profile) {
                    loadFragment(new UserProfileFragment());

                } else if (item.getItemId() == R.id.nav_logout) {

                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.clear(); // Clear all saved data
                    editor.apply();
                    Intent intent = new Intent(MainActivity.this, SigninActivity.class);
                    startActivity(intent);
                    finish(); // Close MainActivity

                    return true;

                }

                TextView titleText= findViewById(R.id.titleText);
                titleText.setText(item.getTitle());


                drawerLayout1.closeDrawers();
                return true;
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

    private void loadFragment(Fragment fragment){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragmentContainerView,fragment,null)
                .setReorderingAllowed(true)
                .commit();

    }
}
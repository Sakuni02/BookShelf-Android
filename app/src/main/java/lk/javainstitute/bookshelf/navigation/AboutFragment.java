package lk.javainstitute.bookshelf.navigation;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;

import lk.javainstitute.bookshelf.MainActivity;
import lk.javainstitute.bookshelf.R;
import lk.javainstitute.bookshelf.SigninActivity;
import lk.javainstitute.bookshelf.SignupActivity;
import lk.javainstitute.bookshelf.SocialMediaViewer;

public class AboutFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_about, container, false);

        // Initialize Icons
        ImageView imgInstagram = view.findViewById(R.id.imgInstagram);
        ImageView imgFacebook = view.findViewById(R.id.imgFacebook);

        imgInstagram.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                Intent intent = new Intent(getContext(),SocialMediaViewer.class);
                intent.putExtra("url", "https://www.facebook.com/apple");
                startActivity(intent);

            }
        });

        imgFacebook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getContext(), SocialMediaViewer.class);
                startActivity(intent);
            }
        });

        return view;

    }

}
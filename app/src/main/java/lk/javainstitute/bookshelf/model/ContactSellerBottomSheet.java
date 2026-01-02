package lk.javainstitute.bookshelf.model;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.Manifest;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import lk.javainstitute.bookshelf.MapsActivity;
import lk.javainstitute.bookshelf.R;

import android.location.Address;
import android.location.Geocoder;
import android.util.Log;
import android.widget.Toast;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class ContactSellerBottomSheet extends BottomSheetDialogFragment {

    private static final int CALL_PERMISSION_REQUEST_CODE = 101;

    private String sellerPhoneNumber;
    private String sellerLocation;

    public ContactSellerBottomSheet(String phoneNumber, String location) {
        this.sellerPhoneNumber = phoneNumber;
        this.sellerLocation = location;
    }


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.contact_seller_bottom_sheet, container, false);

        // Initialize UI components
        LinearLayout contactMessage = view.findViewById(R.id.contactMessage);
        LinearLayout contactPhone = view.findViewById(R.id.contactPhone);
        LinearLayout contactLocation = view.findViewById(R.id.contactLocation);


        // Open Messaging App
        contactMessage.setOnClickListener(v -> openMessagingApp());

        // Open Phone Dialer
        contactPhone.setOnClickListener(v -> makePhoneCall());

        // Open Google Maps
        contactLocation.setOnClickListener(v -> openGoogleMaps());

        return view;
    }

    private void openMessagingApp() {
        Intent smsIntent = new Intent(Intent.ACTION_VIEW);
        smsIntent.setData(Uri.parse("sms:" + sellerPhoneNumber));
        smsIntent.putExtra("sms_body", "Hello, I'm interested in your book.");
        startActivity(smsIntent);
    }

    private void makePhoneCall() {
        Context context = getContext();
        if (context == null) return;

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            // Permission granted, make the call
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + sellerPhoneNumber));
            startActivity(callIntent);
        } else {
            // Request the permission
            requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, CALL_PERMISSION_REQUEST_CODE);
        }
    }

    private void openGoogleMaps() {
        Geocoder geocoder = new Geocoder(getContext(), Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocationName(sellerLocation, 1);
            if (addresses != null && !addresses.isEmpty()) {
                double latitude = addresses.get(0).getLatitude();
                double longitude = addresses.get(0).getLongitude();

                Intent intent = new Intent(getContext(), MapsActivity.class);
                intent.putExtra("latitude", latitude);
                intent.putExtra("longitude", longitude);
                intent.putExtra("locationName", sellerLocation);
                getContext().startActivity(intent);
            } else {
                Toast.makeText(getContext(), "Location not found", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Failed to get location", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CALL_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, make the call
                makePhoneCall();
            }
        }
    }
}

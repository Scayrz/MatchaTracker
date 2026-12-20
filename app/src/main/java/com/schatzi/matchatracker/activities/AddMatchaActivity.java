package com.schatzi.matchatracker.activities;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.schatzi.matchatracker.R;
import com.schatzi.matchatracker.models.Matcha;
import com.schatzi.matchatracker.repository.MatchaRepository;
import com.schatzi.matchatracker.utils.ImageUtils;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class AddMatchaActivity extends AppCompatActivity {

    private static final String KEY_PHOTO_PATH = "current_photo_path";
    private static final String KEY_PHOTO_URI = "photo_uri";

    private String currentPhotoPath = null;
    private Uri photoUri = null;
    private ImageView imageViewPhoto;
    private ActivityResultLauncher<Intent> cameraActivityLauncher;
    private ActivityResultLauncher<String> requestCameraPermissionLauncher;
    private ActivityResultLauncher<String> requestLocationPermissionLauncher;
    private ActivityResultLauncher<String> galleryLauncher;
    private ActivityResultLauncher<Intent> ucropLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_matcha);
        int position = getIntent().getIntExtra("position", -1);

        boolean isEditing = position != -1;

        Matcha editingMatcha = null;

        if (isEditing) {
            editingMatcha = MatchaRepository.get(position);
        }

        TextView titleText = findViewById(R.id.titleText);
        Button saveButton = findViewById(R.id.saveButton);
        Button btnCapturePhoto = findViewById(R.id.btnCapturePhoto);
        Button btnChooseGallery = findViewById(R.id.btnChooseGallery);
        Button btnGetLocation = findViewById(R.id.btnGetLocation);
        Button deleteButton = findViewById(R.id.deleteButton);
        imageViewPhoto = findViewById(R.id.imageViewPhoto);

        EditText editName = findViewById(R.id.editName);
        EditText editCafe = findViewById(R.id.editCafe);
        EditText editLocation = findViewById(R.id.editLocation);
        EditText editPrice = findViewById(R.id.editPrice);
        EditText editTags = findViewById(R.id.editTags);
        EditText editNotes = findViewById(R.id.editNotes);
        RatingBar ratingBar = findViewById(R.id.ratingBar);
        CheckBox checkFavorite = findViewById(R.id.checkFavorite);

        if (isEditing) {
            titleText.setText("🍵 Edit Matcha");
            deleteButton.setVisibility(View.VISIBLE);
            deleteButton.setOnClickListener(v -> {
                MatchaRepository.remove(this, position);
                finish();
            });
        } else {
            titleText.setText("🍵 Add Matcha");
            deleteButton.setVisibility(View.GONE);
        }

        ucropLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        final Uri resultUri = com.yalantis.ucrop.UCrop.getOutput(result.getData());
                        if (resultUri != null) {
                            photoUri = resultUri;
                            imageViewPhoto.setVisibility(View.VISIBLE);
                            ImageUtils.loadImage(imageViewPhoto, photoUri.toString());
                            currentPhotoPath = photoUri.toString();
                        }
                    } else if (result.getResultCode() == com.yalantis.ucrop.UCrop.RESULT_ERROR) {
                        Intent data = result.getData();
                        final Throwable cropError = data != null ? com.yalantis.ucrop.UCrop.getError(data) : null;
                        if (cropError != null) {
                            Toast.makeText(this, cropError.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        cameraActivityLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String uriStr = result.getData().getStringExtra("photo_uri");
                        if (uriStr != null) {
                            startUCrop(Uri.parse(uriStr));
                        }
                    }
                }
        );

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        startUCrop(uri);
                    }
                }
        );

        requestCameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        Intent intent = new Intent(this, CameraActivity.class);
                        cameraActivityLauncher.launch(intent);
                    } else {
                        Toast.makeText(this, "Camera permission is required to take pictures", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestLocationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        fetchGpsLocation();
                    } else {
                        Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        btnCapturePhoto.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                Intent intent = new Intent(this, CameraActivity.class);
                cameraActivityLauncher.launch(intent);
            } else {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        btnChooseGallery.setOnClickListener(v -> {
            galleryLauncher.launch("image/*");
        });

        btnGetLocation.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fetchGpsLocation();
            } else {
                requestLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            }
        });

        imageViewPhoto.setOnClickListener(v -> {
            if (currentPhotoPath != null && !currentPhotoPath.isEmpty()) {
                ImageUtils.showFullImageDialog(this, currentPhotoPath);
            }
        });

        if (savedInstanceState != null) {
            currentPhotoPath = savedInstanceState.getString(KEY_PHOTO_PATH);
            String uriStr = savedInstanceState.getString(KEY_PHOTO_URI);
            if (uriStr != null) {
                photoUri = Uri.parse(uriStr);
            }
            if (currentPhotoPath != null && !currentPhotoPath.isEmpty()) {
                imageViewPhoto.setVisibility(View.VISIBLE);
                ImageUtils.loadImage(imageViewPhoto, currentPhotoPath);
            }
        } else if (isEditing && editingMatcha != null) {

            editName.setText(editingMatcha.getName());
            editCafe.setText(editingMatcha.getCafe());
            editLocation.setText(editingMatcha.getLocation());
            editPrice.setText(String.valueOf(editingMatcha.getPrice()));
            editTags.setText(editingMatcha.getTags());
            editNotes.setText(editingMatcha.getNotes());
            ratingBar.setRating(editingMatcha.getRating());
            checkFavorite.setChecked(editingMatcha.isFavorite());

            currentPhotoPath = editingMatcha.getImagePath();
            if (currentPhotoPath != null && !currentPhotoPath.isEmpty()) {
                imageViewPhoto.setVisibility(View.VISIBLE);
                ImageUtils.loadImage(imageViewPhoto, currentPhotoPath);
            }
        }

        saveButton.setOnClickListener(v -> {

            String name = editName.getText().toString();
            String cafe = editCafe.getText().toString();
            String location = editLocation.getText().toString();
            String tags = editTags.getText().toString();
            String notes = editNotes.getText().toString();

            float rating = ratingBar.getRating();
            boolean favorite = checkFavorite.isChecked();

            double price = 0;

            if (!editPrice.getText().toString().isEmpty()) {
                price = Double.parseDouble(editPrice.getText().toString());
            }

            if (isEditing) {
                Matcha nowEditingMatcha = MatchaRepository.get(position);
                nowEditingMatcha.setName(name);
                nowEditingMatcha.setCafe(cafe);
                nowEditingMatcha.setLocation(location);
                nowEditingMatcha.setPrice(price);
                nowEditingMatcha.setTags(tags);
                nowEditingMatcha.setNotes(notes);
                nowEditingMatcha.setRating(rating);
                nowEditingMatcha.setFavorite(favorite);
                nowEditingMatcha.setImagePath(currentPhotoPath);

                MatchaRepository.update(this);

            } else {

                Matcha matcha = new Matcha(
                        name,
                        cafe,
                        rating,
                        price,
                        notes
                );
                matcha.setLocation(location);
                matcha.setTags(tags);
                matcha.setFavorite(favorite);
                matcha.setImagePath(currentPhotoPath);

                MatchaRepository.add(this, matcha);
            }
            finish();
        });
    }

    private void fetchGpsLocation() {
        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (locationManager == null) {
            Toast.makeText(this, "Location service unavailable", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Location location = null;
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            }
            if (location == null && locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }

            if (location != null) {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address address = addresses.get(0);
                    String city = address.getLocality();
                    String country = address.getCountryName();
                    String locText = "";
                    if (city != null) locText += city;
                    if (country != null) {
                        locText += (locText.isEmpty() ? "" : ", ") + country;
                    }
                    if (locText.isEmpty()) {
                        locText = address.getAddressLine(0);
                    }
                    EditText editLocation = findViewById(R.id.editLocation);
                    editLocation.setText(locText);
                    Toast.makeText(this, "Location acquired!", Toast.LENGTH_SHORT).show();
                } else {
                    EditText editLocation = findViewById(R.id.editLocation);
                    editLocation.setText(location.getLatitude() + ", " + location.getLongitude());
                }
            } else {
                Toast.makeText(this, "Unable to get last known location. Ensure GPS is enabled.", Toast.LENGTH_LONG).show();
            }
        } catch (SecurityException e) {
            e.printStackTrace();
            Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Geocoder failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void startUCrop(Uri sourceUri) {
        Uri destinationUri = Uri.fromFile(new File(getFilesDir(), "cropped_" + System.currentTimeMillis() + ".jpg"));
        com.yalantis.ucrop.UCrop ucrop = com.yalantis.ucrop.UCrop.of(sourceUri, destinationUri)
                .withMaxResultSize(1080, 1080);

        com.yalantis.ucrop.UCrop.Options options = new com.yalantis.ucrop.UCrop.Options();
        options.setToolbarColor(ContextCompat.getColor(this, R.color.matcha_green));
        options.setStatusBarColor(ContextCompat.getColor(this, R.color.matcha_green_dark));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, R.color.white));
        ucrop.withOptions(options);

        Intent intent = ucrop.getIntent(this);
        intent.setClass(this, CustomCropActivity.class);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        ucropLauncher.launch(intent);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_PHOTO_PATH, currentPhotoPath);
        if (photoUri != null) {
            outState.putString(KEY_PHOTO_URI, photoUri.toString());
        }
    }
}

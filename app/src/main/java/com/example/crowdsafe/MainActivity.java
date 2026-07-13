package com.example.crowdsafe;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import android.content.res.Resources;
import androidx.appcompat.widget.SearchView;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.net.Uri;
import android.widget.ImageView;
import android.app.Activity;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;


public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "MainActivity";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private Location currentLocation;
    private SessionManager sessionManager;
    private static final int PICK_IMAGE_REQUEST = 100;

    private List<Hazard> allHazards = new ArrayList<>();

    private Uri selectedImageUri;
    private ImageView imgPreview;
    private TextView tvSelectedImage;
    private View cardPreview;
    private com.google.android.gms.maps.model.Marker reportMarker;

    private android.os.Handler refreshHandler = new android.os.Handler();
    private Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            fetchHazardsFromServer();
            // Refresh every 30 seconds
            refreshHandler.postDelayed(this, 30000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        findViewById(R.id.fab_report).setOnClickListener(v -> showReportDialog());
        findViewById(R.id.fab_about).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AboutActivity.class));
        });
        findViewById(R.id.fab_profile).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        });

        SearchView searchView = findViewById(R.id.searchView);

        searchView.setOnQueryTextListener(
                new SearchView.OnQueryTextListener() {

                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        filterHazards(query);
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        filterHazards(newText);
                        return true;
                    }
                });

        findViewById(R.id.fab_my_location).setOnClickListener(v -> {
            if (currentLocation != null) {
                updateCurrentLocation(currentLocation);
            } else {
                Toast.makeText(this, "Searching for location...", Toast.LENGTH_SHORT).show();
                enableMyLocation();
            }
        });

        // Start periodic refresh
        refreshHandler.post(refreshRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Stop refresh when activity is destroyed
        if (refreshHandler != null && refreshRunnable != null) {
            refreshHandler.removeCallbacks(refreshRunnable);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        enableMyLocation();
        fetchHazardsFromServer();

        mMap.setOnMapClickListener(latLng -> {
            if (reportMarker != null) reportMarker.remove();
            reportMarker = mMap.addMarker(new MarkerOptions()
                    .position(latLng)
                    .title("Report Location")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
            showReportDialog(latLng);
        });
    }

    private void enableMyLocation() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_REQUEST_CODE
            );
            return;
        }

        mMap.setMyLocationEnabled(true);

        // Keep all Google Map controls
        mMap.getUiSettings().setMyLocationButtonEnabled(true);
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMapToolbarEnabled(true);

        // Get current GPS location
        fusedLocationClient.getCurrentLocation(
                com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                null
        ).addOnSuccessListener(this, location -> {

            if (location != null) {

                currentLocation = location;

                updateCurrentLocation(location);

                Toast.makeText(
                        MainActivity.this,
                        "Current location detected",
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                Toast.makeText(
                        MainActivity.this,
                        "Unable to detect current location",
                        Toast.LENGTH_SHORT
                ).show();

            }

            // Continue listening for location updates
            requestContinuousLocationUpdates();

        });

    }

    private void requestContinuousLocationUpdates() {
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000)
                .setMinUpdateIntervalMillis(1000)
                .build();

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(locationRequest, new LocationCallback() {
                @Override
                public void onLocationResult(@NonNull LocationResult locationResult) {
                    Location location = locationResult.getLastLocation();
                    if (location != null) {
                        boolean isFirstLocation = (currentLocation == null);
                        currentLocation = location;
                        
                        if (isFirstLocation) {
                            updateCurrentLocation(location);
                            Toast.makeText(MainActivity.this, "Location detected from Emulator", Toast.LENGTH_SHORT).show();
                        }
                        
                        Log.d(TAG, "Location Update: " + location.getLatitude() + ", " + location.getLongitude());
                    }
                }
            }, android.os.Looper.getMainLooper());
        }
    }

    private void updateCurrentLocation(Location location) {
        currentLocation = location;
        LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (mMap != null) {
                    try {
                        mMap.setMyLocationEnabled(true);
                        mMap.getUiSettings().setMyLocationButtonEnabled(true);
                    } catch (SecurityException e) {
                        Log.e(TAG, "Permission denied after grant", e);
                    }
                }
                enableMyLocation();
            }
        }
    }

    private void fetchHazardsFromServer() {

        HazardApi api = RetrofitClient.getClient().create(HazardApi.class);

        api.getHazards().enqueue(new Callback<ApiResponse>() {

            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().isSuccess()) {

                    allHazards = response.body().getHazards();

                    displayHazards(allHazards);

                } else {

                    Toast.makeText(
                            MainActivity.this,
                            "Unable to load hazards",
                            Toast.LENGTH_SHORT
                    ).show();

                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {

                Log.e(TAG, "Retrofit Error", t);

                Toast.makeText(MainActivity.this,
                        "Network Error",
                        Toast.LENGTH_SHORT).show();

            }

        });

    }

    private void filterHazards(String keyword) {

        if (allHazards == null) return;

        List<Hazard> filteredList = new ArrayList<>();

        for (Hazard hazard : allHazards) {

            if (hazard.getCategory().toLowerCase().contains(keyword.toLowerCase())
                    || hazard.getDescription().toLowerCase().contains(keyword.toLowerCase())
                    || hazard.getUserName().toLowerCase().contains(keyword.toLowerCase())) {

                filteredList.add(hazard);

            }
        }

        displayHazards(filteredList);
    }
    private void displayHazards(List<Hazard> hazards) {
        if (mMap == null) return;
        mMap.clear();
        if (hazards == null || hazards.isEmpty()) {
            Log.d(TAG, "No hazards to display");
            return;
        }
        
        for (Hazard hazard : hazards) {
            // Only display approved hazards on the map
            // If status is null, we assume it's an older version and show it anyway
            if (hazard.getStatus() != null && !hazard.getStatus().equalsIgnoreCase("Approved")) {
                continue;
            }

            LatLng pos = new LatLng(hazard.getLatitude(), hazard.getLongitude());
            
            // Validate coordinates
            if (pos.latitude == 0 && pos.longitude == 0) continue;

            BitmapDescriptor icon = getHazardIcon(hazard.getCategory());
            mMap.addMarker(new MarkerOptions()
                    .position(pos)
                    .title(hazard.getCategory())
                    .snippet(hazard.getDescription())
                    .icon(icon));
        }
    }

    private BitmapDescriptor getHazardIcon(String category) {
        int resId = R.drawable.ic_road_hazard; // Default
        if (category != null) {
            String cat = category.toLowerCase();
            if (cat.contains("road")) {
                resId = R.drawable.ic_road_hazard;
            } else if (cat.contains("env")) {
                resId = R.drawable.ic_env_hazard;
            } else if (cat.contains("build")) {
                resId = R.drawable.ic_building_hazard;
            }
        }
        return getBitmapDescriptorFromVector(resId);
    }

    private BitmapDescriptor getBitmapDescriptorFromVector(int vectorResId) {
        Drawable vectorDrawable = ContextCompat.getDrawable(this, vectorResId);
        if (vectorDrawable == null) return BitmapDescriptorFactory.defaultMarker();
        
        // Increase size slightly and ensure it's proportional
        int width = (int) (vectorDrawable.getIntrinsicWidth() * 2.5);
        int height = (int) (vectorDrawable.getIntrinsicHeight() * 2.5);
        
        vectorDrawable.setBounds(0, 0, width, height);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        
        // Add a simple drop shadow effect by drawing a dark circle behind
        android.graphics.Paint shadowPaint = new android.graphics.Paint();
        shadowPaint.setColor(android.graphics.Color.parseColor("#40000000")); // 25% black
        shadowPaint.setAntiAlias(true);
        canvas.drawCircle(width / 2f, height / 2f, Math.min(width, height) / 2.2f, shadowPaint);

        vectorDrawable.draw(canvas);
        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    private void showReportDialog() {
        showReportDialog(null);
    }

    private void showReportDialog(LatLng manualLatLng) {
        if (currentLocation == null && manualLatLng == null) {
            Toast.makeText(this, "Location not available", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_report_hazard, null);
        
        EditText etUserName = view.findViewById(R.id.et_user_name);
        etUserName.setText(sessionManager.getUserName());

        Spinner spinner = view.findViewById(R.id.spinner_hazard_type);
        Spinner spinnerSeverity = view.findViewById(R.id.spinner_severity);
        EditText etLocation = view.findViewById(R.id.et_hazard_location);
        EditText etDescription = view.findViewById(R.id.et_hazard_description);
        Button btnChooseImage = view.findViewById(R.id.btn_choose_image);
        tvSelectedImage = view.findViewById(R.id.tv_selected_image);
        imgPreview = view.findViewById(R.id.imgPreview);
        cardPreview = view.findViewById(R.id.cardPreview);

        // Pre-fill location
        double lat = manualLatLng != null ? manualLatLng.latitude : currentLocation.getLatitude();
        double lon = manualLatLng != null ? manualLatLng.longitude : currentLocation.getLongitude();
        
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(lat, lon, 1);
            if (addresses != null && !addresses.isEmpty()) {
                etLocation.setText(addresses.get(0).getAddressLine(0));
            }
        } catch (IOException e) {
            Log.e(TAG, "Geocoder failed", e);
        }

        String[] hazardTypes = {getString(R.string.hazard_type_road), 
                                getString(R.string.hazard_type_env), 
                                getString(R.string.hazard_type_building)};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, hazardTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        String[] severityLevels = {
                "Low",
                "Medium",
                "High"
        };

        ArrayAdapter<String> severityAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        severityLevels
                );

        severityAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerSeverity.setAdapter(severityAdapter);

        btnChooseImage.setOnClickListener(v -> {

            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");

            startActivityForResult(intent, PICK_IMAGE_REQUEST);

        });

        builder.setView(view)
                .setPositiveButton(R.string.submit_report, (dialog, which) -> {

                    if (reportMarker != null)
                        reportMarker.remove();

                    String userName = etUserName.getText().toString().trim();

                    String category = spinner.getSelectedItem().toString();

                    String severity = spinnerSeverity.getSelectedItem().toString();

                    String locationName = etLocation.getText().toString().trim();

                    String description = etDescription.getText().toString().trim();

                    submitReport(
                            userName,
                            category,
                            severity,
                            locationName,
                            description,
                            lat,
                            lon
                    );

                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> {

                    if (reportMarker != null)
                        reportMarker.remove();

                })
                .show();
    }

    private void submitReport(String userName, String category, String severity,String locationName, String description, double latitude, double longitude) {
        String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        String userAgent = Build.MANUFACTURER + " " + Build.MODEL;
        
        RequestBody userIdPart = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(sessionManager.getUserId()));
        RequestBody userNamePart = RequestBody.create(MediaType.parse("text/plain"), userName);
        RequestBody dateTimePart = RequestBody.create(MediaType.parse("text/plain"), dateTime);
        RequestBody userAgentPart = RequestBody.create(MediaType.parse("text/plain"), userAgent);
        RequestBody locationNamePart = RequestBody.create(MediaType.parse("text/plain"), locationName);
        RequestBody latitudePart = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(latitude));
        RequestBody longitudePart = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(longitude));
        RequestBody categoryPart = RequestBody.create(MediaType.parse("text/plain"), category);
        RequestBody severityPart =
                RequestBody.create(
                        MediaType.parse("text/plain"),
                        severity);
        RequestBody descriptionPart = RequestBody.create(MediaType.parse("text/plain"), description);

        MultipartBody.Part imagePart = null;
        if (selectedImageUri != null) {
            imagePart = prepareImagePart("photo", selectedImageUri);
        }

        HazardApi api = RetrofitClient.getClient().create(HazardApi.class);
        api.reportHazard(
                imagePart,
                userIdPart,
                userNamePart,
                dateTimePart,
                userAgentPart,
                locationNamePart,
                latitudePart,
                longitudePart,
                categoryPart,
                severityPart,
                descriptionPart
        ).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call,
                                   Response<ApiResponse> response) {

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().isSuccess()) {

                    Toast.makeText(
                            MainActivity.this,
                            response.body().getMessage(),
                            Toast.LENGTH_SHORT
                    ).show();

                    fetchHazardsFromServer();

                } else {

                    Toast.makeText(
                            MainActivity.this,
                            "Failed to submit report",
                            Toast.LENGTH_SHORT
                    ).show();

                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST &&
                resultCode == RESULT_OK &&
                data != null &&
                data.getData() != null) {

            selectedImageUri = data.getData();

            if (tvSelectedImage != null) {
                tvSelectedImage.setText("✓ Photo selected");
            }

            if (imgPreview != null) {
                imgPreview.setImageURI(selectedImageUri);
                if (cardPreview != null) cardPreview.setVisibility(View.VISIBLE);
            }

            Toast.makeText(this,
                    "Photo Selected",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private MultipartBody.Part prepareImagePart(String partName, Uri fileUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(fileUri);
            if (inputStream == null) return null;

            File file = new File(getCacheDir(), "upload_image.jpg");
            FileOutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[1024];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, read);
            }

            outputStream.flush();
            outputStream.close();
            inputStream.close();

            RequestBody requestFile = RequestBody.create(MediaType.parse(getContentResolver().getType(fileUri)), file);
            return MultipartBody.Part.createFormData(partName, file.getName(), requestFile);
        } catch (IOException e) {
            Log.e(TAG, "Image prep failed", e);
            return null;
        }
    }
}

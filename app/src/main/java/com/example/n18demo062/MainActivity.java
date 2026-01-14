package com.example.n18demo062;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private MapView mapView;
    private IMapController mapController;
    private EditText etSearch;
    private Button btnSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etSearch = findViewById(R.id.et_search);
        btnSearch = findViewById(R.id.btn_search);
        mapView = findViewById(R.id.map_view);

        // בדיקת הרשאות בזמן ריצה (Runtime Permissions)
        checkPermissions();

        // הגדרת קונפיגורציה חובה עבור OSMDroid (טעינת אריחים)
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this));

        // הגדרות בסיס למפה
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true); // זום עם שתי אצבעות

        mapController = mapView.getController();
        mapController.setZoom(15.0);

        // נקודת התחלה - ירושלים
        GeoPoint startPoint = new GeoPoint(31.7683, 35.2137);
        mapController.setCenter(startPoint);

        // הוספת סמן (Marker) התחלתי
        addMarker(startPoint, "ירושלים", "ברוכים הבאים לבירה!");

        // מאזין לכפתור חיפוש (Geocoding)
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchLocation();
            }
        });
    }

    // פונקציה להוספת סמן למפה
    private void addMarker(GeoPoint point, String title, String snippet) {
        Marker marker = new Marker(mapView);
        marker.setPosition(point);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle(title);
        marker.setSnippet(snippet);
        mapView.getOverlays().add(marker);
        mapView.invalidate(); // רענון המפה
    }

    // פונקציה לחיפוש כתובת והפיכתה למיקוד במפה
    private void searchLocation() {
        String locationName = etSearch.getText().toString();
        if (locationName.isEmpty()) return;

        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocationName(locationName, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                GeoPoint targetPoint = new GeoPoint(address.getLatitude(), address.getLongitude());

                mapController.animateTo(targetPoint);
                mapController.setZoom(17.0);
                addMarker(targetPoint, locationName, address.getAddressLine(0));
            } else {
                Toast.makeText(this, "מקום לא נמצא", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "שגיאה בחיפוש", Toast.LENGTH_SHORT).show();
        }
    }

    // ניהול מחזור חיים של המפה
    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    // פונקציית עזר לבדיקת הרשאות
    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
            }, 1);
        }
    }
}
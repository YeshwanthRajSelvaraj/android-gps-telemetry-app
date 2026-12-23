package com.lab.gpslocation;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class MainActivity extends AppCompatActivity implements LocationListener {
    private static final int PERMISSION_REQUEST_LOCATION = 1001;
    private MaterialButton btnGetLocation;
    private MaterialButton btnOpenMaps;
    private MaterialButton btnRefreshLocation;
    private Location currentBestLocation = null;
    private LocationManager locationManager;
    private ProgressBar progressLocation;
    private TextView tvAccuracy;
    private TextView tvAltitude;
    private TextView tvLatitude;
    private TextView tvLongitude;
    private TextView tvProvider;
    private TextView tvStatus;
    private TextView tvTimestamp;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initializeViews();
        this.locationManager = (LocationManager) getSystemService("location");
        this.btnGetLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                MainActivity.this.handle_onCreate_0(view);
            }
        });
        this.btnRefreshLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                MainActivity.this.handle_onCreate_1(view);
            }
        });
        this.btnOpenMaps.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                MainActivity.this.handle_onCreate_2(view);
            }
        });
    }

    
    public  void handle_onCreate_0(View v) {
        checkPermissionAndFetchLocation();
    }

    
    public  void handle_onCreate_1(View v) {
        checkPermissionAndFetchLocation();
    }

    
    public  void handle_onCreate_2(View v) {
        openInMapsApp();
    }

    private void initializeViews() {
        this.tvStatus = (TextView) findViewById(R.id.tvStatus);
        this.progressLocation = (ProgressBar) findViewById(R.id.progressLocation);
        this.tvLatitude = (TextView) findViewById(R.id.tvLatitude);
        this.tvLongitude = (TextView) findViewById(R.id.tvLongitude);
        this.tvAccuracy = (TextView) findViewById(R.id.tvAccuracy);
        this.tvAltitude = (TextView) findViewById(R.id.tvAltitude);
        this.tvProvider = (TextView) findViewById(R.id.tvProvider);
        this.tvTimestamp = (TextView) findViewById(R.id.tvTimestamp);
        this.btnGetLocation = findViewById(R.id.btnGetLocation);
        this.btnRefreshLocation = findViewById(R.id.btnRefreshLocation);
        this.btnOpenMaps = findViewById(R.id.btnOpenMaps);
    }

    
    private void checkPermissionAndFetchLocation() {
        boolean fineGranted = ContextCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") == 0;
        boolean coarseGranted = ContextCompat.checkSelfPermission(this, "android.permission.ACCESS_COARSE_LOCATION") == 0;
        if (fineGranted || coarseGranted) {
            fetchDeviceLocation();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}, PERMISSION_REQUEST_LOCATION);
        }
    }

    
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == 0) {
                Toast.makeText((Context) this, (CharSequence) "Location permission granted!", 0).show();
                fetchDeviceLocation();
            } else {
                this.tvStatus.setText("⚠️ Location permission denied. Please grant permission in App Settings.");
                Toast.makeText((Context) this, (CharSequence) "Permission denied. Cannot retrieve GPS coordinates.", 1).show();
            }
        }
    }

    
    private void fetchDeviceLocation() {
        Location cached;
        if (this.locationManager == null) {
            this.tvStatus.setText("Error: LocationManager service is unavailable.");
            return;
        }
        boolean isGpsEnabled = this.locationManager.isProviderEnabled("gps");
        boolean isNetworkEnabled = this.locationManager.isProviderEnabled("network");
        if (!isGpsEnabled && !isNetworkEnabled) {
            showEnableLocationDialog();
            return;
        }
        this.tvStatus.setText("🛰️ Acquiring satellite / network fix...");
        this.progressLocation.setVisibility(0);
        if (ActivityCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") != 0 && ActivityCompat.checkSelfPermission(this, "android.permission.ACCESS_COARSE_LOCATION") != 0) {
            return;
        }
        Location lastGps = this.locationManager.getLastKnownLocation("gps");
        Location lastNetwork = this.locationManager.getLastKnownLocation("network");
        if (lastGps != null && lastNetwork != null) {
            Location cached2 = lastGps.getTime() > lastNetwork.getTime() ? lastGps : lastNetwork;
            cached = cached2;
        } else if (lastGps != null) {
            cached = lastGps;
        } else if (lastNetwork == null) {
            cached = null;
        } else {
            cached = lastNetwork;
        }
        if (cached != null) {
            displayLocationData(cached, true);
        }
        if (isGpsEnabled) {
            try {
                this.locationManager.requestLocationUpdates("gps", 2000L, 1.0f, this);
            } catch (SecurityException se) {
                this.tvStatus.setText("SecurityException: " + se.getMessage());
                return;
            }
        }
        if (isNetworkEnabled) {
            this.locationManager.requestLocationUpdates("network", 2000L, 1.0f, this);
        }
    }

    
    private void showEnableLocationDialog() {
        new AlertDialog.Builder(this).setTitle("Location Services Disabled").setMessage("GPS / Location is currently turned off on this device. Please turn it on in Settings to retrieve real coordinates.").setPositiveButton("Open Settings", new DialogInterface.OnClickListener() {
            @Override
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.handle_showEnableLocationDialog_0(dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    
    public  void handle_showEnableLocationDialog_0(DialogInterface dialog, int which) {
        Intent intent = new Intent("android.settings.LOCATION_SOURCE_SETTINGS");
        startActivity(intent);
    }

    @Override
    public void onLocationChanged(Location location) {
        this.progressLocation.setVisibility(8);
        displayLocationData(location, false);
    }

    private void displayLocationData(Location location, boolean isCached) {
        this.currentBestLocation = location;
        String prefix = isCached ? "🕒 Cached Fix" : "🛰️ Live Fix";
        this.tvStatus.setText(prefix + " (" + location.getProvider().toUpperCase(Locale.ROOT) + ")");
        this.tvLatitude.setText(String.format(Locale.getDefault(), "%.6f°", Double.valueOf(location.getLatitude())));
        this.tvLongitude.setText(String.format(Locale.getDefault(), "%.6f°", Double.valueOf(location.getLongitude())));
        this.tvAccuracy.setText(String.format(Locale.getDefault(), "± %.1f meters", Float.valueOf(location.getAccuracy())));
        boolean zHasAltitude = location.hasAltitude();
        TextView textView = this.tvAltitude;
        if (zHasAltitude) {
            textView.setText(String.format(Locale.getDefault(), "%.1f m above sea level", Double.valueOf(location.getAltitude())));
        } else {
            textView.setText("Unavailable");
        }
        this.tvProvider.setText(location.getProvider().toUpperCase(Locale.ROOT));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        this.tvTimestamp.setText(sdf.format(new Date(location.getTime())));
        this.btnOpenMaps.setEnabled(true);
    }

    
    private void openInMapsApp() {
        if (this.currentBestLocation == null) {
            Toast.makeText((Context) this, (CharSequence) "No valid location acquired yet.", 0).show();
            return;
        }
        double lat = this.currentBestLocation.getLatitude();
        double lng = this.currentBestLocation.getLongitude();
        String uriString = String.format(Locale.US, "geo:%f,%f?q=%f,%f(Lab+GPS+Location)", Double.valueOf(lat), Double.valueOf(lng), Double.valueOf(lat), Double.valueOf(lng));
        Intent mapIntent = new Intent("android.intent.action.VIEW", Uri.parse(uriString));
        try {
            startActivity(mapIntent);
        } catch (Exception e) {
            String webMapsUrl = String.format(Locale.US, "https://maps.google.com/?q=%f,%f", Double.valueOf(lat), Double.valueOf(lng));
            Intent webIntent = new Intent("android.intent.action.VIEW", Uri.parse(webMapsUrl));
            try {
                startActivity(webIntent);
            } catch (Exception ex) {
                Toast.makeText((Context) this, (CharSequence) ("Unable to launch Maps: " + ex.getMessage()), 0).show();
            }
        }
    }

    protected void onPause() {
        super.onPause();
        if (this.locationManager != null) {
            this.locationManager.removeUpdates(this);
        }
        this.progressLocation.setVisibility(8);
    }

    
    @Override
    public void onProviderEnabled(String provider) {
        Toast.makeText((Context) this, (CharSequence) (provider.toUpperCase(Locale.ROOT) + " enabled"), 0).show();
    }

    
    @Override
    public void onProviderDisabled(String provider) {
        Toast.makeText((Context) this, (CharSequence) (provider.toUpperCase(Locale.ROOT) + " disabled"), 0).show();
    }
}

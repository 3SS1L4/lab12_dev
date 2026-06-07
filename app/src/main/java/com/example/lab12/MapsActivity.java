package com.example.lab12;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.lab12.databinding.ActivityMapsBinding;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        requestQueue = Volley.newRequestQueue(this);
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        loadPositions();
    }

    private void loadPositions() {
        String url = Config.BASE_URL + "?action=get";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray data = response.getJSONArray("data");
                        if (data.length() == 0) {
                            Toast.makeText(this, "Aucun point sur la carte", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        mMap.clear();
                        LatLng lastPoint = null;
                        for (int i = 0; i < data.length(); i++) {
                            JSONObject pos = data.getJSONObject(i);
                            lastPoint = new LatLng(pos.getDouble("latitude"), pos.getDouble("longitude"));
                            mMap.addMarker(new MarkerOptions()
                                    .position(lastPoint)
                                    .title("Capturé le: " + pos.getString("recorded_at"))
                                    .icon(BitmapDescriptorFactory.defaultMarker(i == 0 ? BitmapDescriptorFactory.HUE_RED : BitmapDescriptorFactory.HUE_BLUE)));
                        }
                        if (lastPoint != null) {
                            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(lastPoint, 12.0f));
                        }
                    } catch (JSONException e) {
                        Log.e("MAP_ERR", "JSON Error: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e("MAP_ERR", "Volley Error: " + error.toString());
                    Toast.makeText(this, "Erreur Réseau : " + url, Toast.LENGTH_LONG).show();
                }
        );
        requestQueue.add(request);
    }
}

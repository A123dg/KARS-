package com.example.BusCompany.service;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

@Service
public class DistanceService {

    private final String apiKey = "YOUR_GOOGLE_MAPS_API_KEY";

    private static final int NEARBY_DISTANCE_METERS = 3000;

    public boolean isNearby(String address1, String address2) {
        try {
            String url = "https://maps.googleapis.com/maps/api/distancematrix/json?" +
                    "origins=" + URLEncoder.encode(address1, StandardCharsets.UTF_8) +
                    "&destinations=" + URLEncoder.encode(address2, StandardCharsets.UTF_8) +
                    "&key=" + apiKey;

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JSONObject json = new JSONObject(response.body());

            // Kiểm tra xem response có lỗi không
            if (!"OK".equals(json.optString("status"))) {
                return false;
            }

            int distanceInMeters = json
                    .getJSONArray("rows")
                    .getJSONObject(0)
                    .getJSONArray("elements")
                    .getJSONObject(0)
                    .getJSONObject("distance")
                    .getInt("value");

            return distanceInMeters <= NEARBY_DISTANCE_METERS;

        } catch (Exception e) {
            e.printStackTrace();  // hoặc log
            return false;
        }
    }
}

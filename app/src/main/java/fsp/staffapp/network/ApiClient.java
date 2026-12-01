package fsp.staffapp.network;

import android.net.Uri;
import org.json.JSONObject;

public class ApiClient {
    // Callback for returning API results
    public interface ApiCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    // GET: Retrieve the expected license plate for a parking spot
    public static void getLicensePlate(String parkingSpot, ApiCallback callback) {

        String endpoint = "/api/parking-spots/" + Uri.encode(parkingSpot);

        ApiRequest.makeRequest("GET", endpoint, null, callback);
    }

    // POST: Submit an illegal parking report
    public static void reportIllegalParking(JSONObject report, ApiCallback callback) {

        ApiRequest.makeRequest("POST", "/api/parking-spots/report", report, callback);
    }
}

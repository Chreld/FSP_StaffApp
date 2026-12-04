package fsp.staffapp.network;

import org.json.JSONObject;

public interface IllegalParkingReportApi {

    // Submit an illegal parking report
    void reportIllegalParking(
            JSONObject report,
            ApiClient.ApiCallback callback
    );
}

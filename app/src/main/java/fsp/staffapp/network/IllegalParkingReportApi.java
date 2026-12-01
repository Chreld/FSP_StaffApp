package fsp.staffapp.network;

import org.json.JSONObject;

public interface IllegalParkingReportApi {

    void reportIllegalParking(
            JSONObject report,
            ApiClient.ApiCallback callback
    );
}

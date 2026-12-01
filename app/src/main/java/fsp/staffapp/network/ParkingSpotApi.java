package fsp.staffapp.network;

public interface ParkingSpotApi {

    void getLicensePlate(
            String parkingSpot,
            ApiClient.ApiCallback callback
    );
}

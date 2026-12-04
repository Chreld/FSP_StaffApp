package fsp.staffapp.network;

public interface ParkingSpotApi {

    // Retrieve the expected license plate for a parking spot
    void getLicensePlate(
            String parkingSpot,
            ApiClient.ApiCallback callback
    );
}

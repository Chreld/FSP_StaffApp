package fsp.staffapp.network;

public interface StaffLoginApi {

    // Attempt login
    void postStaffLogin(
            String email,
            String password,
            ApiClient.ApiCallback callback
    );
}
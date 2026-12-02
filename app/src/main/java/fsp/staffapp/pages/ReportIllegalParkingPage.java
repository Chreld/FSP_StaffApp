package fsp.staffapp.pages;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import fsp.staffapp.R;
import fsp.staffapp.network.ApiClient;
import fsp.staffapp.network.IllegalParkingReportApi;
import fsp.staffapp.template.Template;

import org.json.JSONException;
import org.json.JSONObject;

import java.time.OffsetDateTime;

public class ReportIllegalParkingPage extends Template {

    private Spinner countryCodeSpinner;
    private EditText licensePlateInput;
    private EditText parkingSpotInput;
    private Button submitReportBtn;
    private TextView reportResult;

    static IllegalParkingReportApi reportApi = ApiClient::reportIllegalParking;

    @Override
    protected void onCreate(Bundle instance) {
        super.onCreate(instance);
        setContentView(R.layout.activity_report_illegal_parking);

        countryCodeSpinner = findViewById(R.id.countryCodeSpinner);
        licensePlateInput = findViewById(R.id.licensePlateInput);
        parkingSpotInput = findViewById(R.id.parkingSpotInput);
        submitReportBtn = findViewById(R.id.submitReportBtn);
        reportResult = findViewById(R.id.reportResult);

        String[] countryCodes = {
                getString(R.string.country_code_hint),
                "CN",
                "D",
                "DK",
                "PL",
                "SRB"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, countryCodes) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);

                TextView text = (TextView) view;

                if (position == 0) {
                    text.setTextColor(Color.GRAY);
                } else {
                    text.setTextColor(Color.BLACK);
                }

                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);

                TextView text = (TextView) view;

                if (position == 0) {
                    text.setTextColor(Color.GRAY);
                } else {
                    text.setTextColor(Color.BLACK);
                }

                return view;
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        countryCodeSpinner.setAdapter(adapter);

        String parkingSpot = getIntent().getStringExtra("parkingSpot");

        if (parkingSpot != null) {
            parkingSpotInput.setText(parkingSpot);
        }

        submitReportBtn.setOnClickListener(view -> submitReport());
    }

    private void submitReport() {

        if (countryCodeSpinner.getSelectedItemPosition() == 0) {
            reportResult.setText(R.string.report_select_country_error);
            reportResult.setVisibility(View.VISIBLE);
            return;
        }

        String countryCode = countryCodeSpinner
                .getSelectedItem()
                .toString();

        String licensePlate = licensePlateInput
                .getText()
                .toString()
                .trim()
                .toUpperCase();

        String parkingSpot = parkingSpotInput
                .getText()
                .toString()
                .trim()
                .toUpperCase();

        if (licensePlate.isEmpty() || parkingSpot.isEmpty()) {
            reportResult.setText(R.string.report_missing_fields_error);
            reportResult.setVisibility(View.VISIBLE);
            return;
        }

        String fullLicensePlate = countryCode + " " + licensePlate;

        JSONObject report = new JSONObject();

        try {
            report.put("licensePlate", fullLicensePlate);
            report.put("parkingSpot", parkingSpot);
            report.put("reportedAt", OffsetDateTime.now().toString());

        } catch (JSONException e) {
            reportResult.setText(R.string.report_prepare_error);
            reportResult.setVisibility(View.VISIBLE);
            return;
        }

        submitReportBtn.setEnabled(false);
        reportResult.setText(R.string.report_submitting);
        reportResult.setVisibility(View.VISIBLE);

        reportApi.reportIllegalParking(report, new ApiClient.ApiCallback() {

            @Override
            public void onSuccess(String response) {
                reportResult.setText(R.string.report_success);
                submitReportBtn.setEnabled(true);
            }

            @Override
            public void onError(String error) {
                reportResult.setText(getString(R.string.report_error, error));
                submitReportBtn.setEnabled(true);
            }
        });
    }
}
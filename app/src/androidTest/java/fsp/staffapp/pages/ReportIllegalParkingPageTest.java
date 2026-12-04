package fsp.staffapp.pages;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import fsp.staffapp.R;
import fsp.staffapp.network.ApiClient;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import static org.hamcrest.Matchers.containsString;

@RunWith(AndroidJUnit4.class)
public class ReportIllegalParkingPageTest {

    private ActivityScenario<ReportIllegalParkingPage> scenario;

    private JSONObject submittedReport;
    private boolean reportSubmitted;
    private boolean simulateError;

    @Before
    public void setUp() {

        // Reset the test variables before each test
        submittedReport = null;
        reportSubmitted = false;
        simulateError = false;

        // Replace the real API with a mock that captures the submitted report
        ReportIllegalParkingPage.reportApi = (report, callback) -> {

            reportSubmitted = true;

            // Store a copy of the submitted report for verification
            try {
                submittedReport = new JSONObject(report.toString());
            } catch (org.json.JSONException e) {
                throw new RuntimeException(e);
            }

            // Simulate either a successful response or a server error
            if (simulateError) {
                callback.onError("Internal Server Error");
            } else {
                callback.onSuccess("");
            }
        };
    }

    @After
    public void tearDown() {

        // Close the activity after each test
        if (scenario != null) {
            scenario.close();
        }

        // Restore the real API after each test
        ReportIllegalParkingPage.reportApi = ApiClient::reportIllegalParking;
    }

    private void launchPage() {

        // Launch the report page without any prefilled parking spot
        scenario = ActivityScenario.launch(ReportIllegalParkingPage.class);
    }

    private void launchPageWithParkingSpot(String parkingSpot) {

        // Create an intent containing the selected parking spot
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ReportIllegalParkingPage.class);

        intent.putExtra("parkingSpot", parkingSpot);

        // Launch the report page with the parking spot provided by the intent
        scenario = ActivityScenario.launch(intent);
    }

    @Test
    public void validReportIsSubmittedSuccessfully() throws Exception {

        // Open the report page
        launchPage();

        // Enter the vehicle license plate
        onView(withId(R.id.licensePlateInput)).perform(typeText("AB-12345"));

        // Enter the parking spot
        onView(withId(R.id.parkingSpotInput)).perform(typeText("A1"), closeSoftKeyboard());

        // Submit the illegal parking report
        onView(withId(R.id.submitReportBtn)).perform(click());

        // Verify that the report was submitted and captured
        assertTrue(reportSubmitted);
        assertNotNull(submittedReport);

        // Verify that the submitted report contains the correct license plate
        assertEquals("AB-12345", submittedReport.getString("licensePlate"));

        // Verify that the submitted report contains the correct parking spot
        assertEquals("A1", submittedReport.getString("parkingSpot"));

        // Verify that the report contains a submission timestamp
        assertTrue(submittedReport.has("reportedAt"));

        // Verify that the success message is displayed
        onView(withId(R.id.reportResult)).check(matches(withText("Report submitted successfully.")));
    }

    @Test
    public void emptyLicensePlateDisplaysValidationMessage() {

        // Open the report page
        launchPage();

        // Enter a parking spot but leave the license plate empty
        onView(withId(R.id.parkingSpotInput)).perform(typeText("A1"), closeSoftKeyboard());

        // Attempt to submit the report
        onView(withId(R.id.submitReportBtn)).perform(click());

        // Verify that the validation message is displayed
        onView(withId(R.id.reportResult)).check(matches(withText("Please enter a license plate and parking spot.")));

        // Verify that no API request was made
        assertFalse(reportSubmitted);
    }

    @Test
    public void emptyParkingSpotDisplaysValidationMessage() {

        // Open the report page
        launchPage();

        // Enter a license plate but leave the parking spot empty
        onView(withId(R.id.licensePlateInput)).perform(typeText("AB-12345"), closeSoftKeyboard());

        // Attempt to submit the report
        onView(withId(R.id.submitReportBtn)).perform(click());

        // Verify that the validation message is displayed
        onView(withId(R.id.reportResult)).check(matches(withText("Please enter a license plate and parking spot.")));

        // Verify that no API request was made
        assertFalse(reportSubmitted);
    }

    @Test
    public void mockErrorDisplaysErrorMessage() {

        // Configure the mock API to simulate a server error
        simulateError = true;

        // Open the report page
        launchPage();

        // Enter the vehicle license plate
        onView(withId(R.id.licensePlateInput)).perform(typeText("AB-12345"));

        // Enter the parking spot
        onView(withId(R.id.parkingSpotInput)).perform(typeText("A1"), closeSoftKeyboard());

        // Submit the report
        onView(withId(R.id.submitReportBtn)).perform(click());

        // Verify that the error message is displayed
        onView(withId(R.id.reportResult)).check(matches(withText(containsString("Could not submit report:"))));

        // Verify that the API request was made
        assertTrue(reportSubmitted);
    }

    @Test
    public void parkingSpotIsPrefilledFromIntent() {

        // Open the report page with parking spot A1 supplied through the intent
        launchPageWithParkingSpot("A1");

        // Verify that the parking spot field is prefilled with A1
        onView(withId(R.id.parkingSpotInput)).check(matches(withText("A1")));
    }
}

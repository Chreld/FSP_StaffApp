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

        submittedReport = null;
        reportSubmitted = false;
        simulateError = false;

        ReportIllegalParkingPage.reportApi = (report, callback) -> {

            reportSubmitted = true;

            // Store a copy of the report in memory.
            try {
                submittedReport = new JSONObject(report.toString());
            } catch (org.json.JSONException e) {
                throw new RuntimeException(e);
            }

            if (simulateError) {
                callback.onError("Internal Server Error");
            } else {
                callback.onSuccess("");
            }
        };
    }

    @After
    public void tearDown() {

        if (scenario != null) {
            scenario.close();
        }

        // Restore the real API.
        ReportIllegalParkingPage.reportApi = ApiClient::reportIllegalParking;
    }

    private void launchPage() {

        scenario = ActivityScenario.launch(ReportIllegalParkingPage.class);
    }

    private void launchPageWithParkingSpot(String parkingSpot) {

        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                ReportIllegalParkingPage.class
        );

        intent.putExtra("parkingSpot", parkingSpot);

        scenario = ActivityScenario.launch(intent);
    }

    @Test
    public void validReportIsSubmittedSuccessfully() throws Exception {

        launchPage();

        onView(withId(R.id.licensePlateInput)).perform(typeText("AB-12345"));

        onView(withId(R.id.parkingSpotInput)).perform(typeText("A1"), closeSoftKeyboard());

        onView(withId(R.id.submitReportBtn)).perform(click());

        assertTrue(reportSubmitted);
        assertNotNull(submittedReport);

        assertEquals(
                "AB-12345",
                submittedReport.getString("licensePlate")
        );

        assertEquals(
                "A1",
                submittedReport.getString("parkingSpot")
        );

        assertTrue(submittedReport.has("reportedAt"));

        onView(withId(R.id.reportResult))
                .check(matches(withText(
                        "Report submitted successfully."
                )));
    }

    @Test
    public void emptyLicensePlateDisplaysValidationMessage() {

        launchPage();

        onView(withId(R.id.parkingSpotInput)).perform(typeText("A1"), closeSoftKeyboard());

        onView(withId(R.id.submitReportBtn)).perform(click());

        onView(withId(R.id.reportResult)).check(matches(withText("Please enter a license plate and parking spot.")));

        assertFalse(reportSubmitted);
    }

    @Test
    public void emptyParkingSpotDisplaysValidationMessage() {

        launchPage();

        onView(withId(R.id.licensePlateInput)).perform(typeText("AB-12345"), closeSoftKeyboard());

        onView(withId(R.id.submitReportBtn)).perform(click());

        onView(withId(R.id.reportResult)).check(matches(withText("Please enter a license plate and parking spot.")));

        assertFalse(reportSubmitted);
    }

    @Test
    public void mockErrorDisplaysErrorMessage() {

        simulateError = true;

        launchPage();

        onView(withId(R.id.licensePlateInput)).perform(typeText("AB-12345"));

        onView(withId(R.id.parkingSpotInput)).perform(typeText("A1"), closeSoftKeyboard());

        onView(withId(R.id.submitReportBtn)).perform(click());

        onView(withId(R.id.reportResult)).check(matches(withText(containsString("Could not submit report:"))));

        assertTrue(reportSubmitted);
    }

    @Test
    public void parkingSpotIsPrefilledFromIntent() {

        launchPageWithParkingSpot("A1");

        onView(withId(R.id.parkingSpotInput)).check(matches(withText("A1")));
    }
}

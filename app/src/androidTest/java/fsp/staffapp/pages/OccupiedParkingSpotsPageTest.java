package fsp.staffapp.pages;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import fsp.staffapp.R;
import fsp.staffapp.network.ApiClient;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class OccupiedParkingSpotsPageTest {

    // Launches the OccupiedParkingSpotsPage before each test
    @Rule
    public ActivityScenarioRule<OccupiedParkingSpotsPage> activityRule = new ActivityScenarioRule<>(OccupiedParkingSpotsPage.class);

    @Before
    public void setUp() {

        // Replace the real API with a mock that returns predefined test results
        OccupiedParkingSpotsPage.parkingSpotApi = (parkingSpot, callback) -> {

            switch (parkingSpot) {
                case "A1":
                    callback.onSuccess("AB-11223");
                    break;

                case "B2":
                    callback.onSuccess("XY-55667");
                    break;

                case "C3":
                    callback.onSuccess("");
                    break;

                default:
                    callback.onError("Parking spot not found");
                    break;
            }
        };
    }

    @After
    public void tearDown() {

        // Restore the real API after each test
        OccupiedParkingSpotsPage.parkingSpotApi = ApiClient::getLicensePlate;
    }

    @Test
    public void searchA1DisplaysExpectedLicensePlate() {

        // Enter parking spot A1
        onView(withId(R.id.spotInput)).perform(typeText("A1"), closeSoftKeyboard());

        // Search for the parking spot
        onView(withId(R.id.searchBtn)).perform(click());

        // Verify that the expected license plate is displayed
        onView(withId(R.id.result)).check(matches(withText(getExpectedLicensePlate("AB-11223"))));
    }

    @Test
    public void searchB2DisplaysExpectedLicensePlate() {

        // Enter parking spot B2
        onView(withId(R.id.spotInput)).perform(typeText("B2"), closeSoftKeyboard());

        // Search for the parking spot
        onView(withId(R.id.searchBtn)).perform(click());

        // Verify that the expected license plate is displayed
        onView(withId(R.id.result)).check(matches(withText(getExpectedLicensePlate("XY-55667"))));
    }

    @Test
    public void searchC3DisplaysNoCarMessageAndReportButton() {

        // Enter parking spot C3, which has no expected vehicle
        onView(withId(R.id.spotInput)).perform(typeText("C3"), closeSoftKeyboard());

        // Search for the parking spot
        onView(withId(R.id.searchBtn)).perform(click());

        // Verify that the message indicating no expected car is displayed
        onView(withId(R.id.result)).check(matches(withText(R.string.no_car_expected)));

        // Verify that the report button is displayed
        onView(withId(R.id.reportBtn)).check(matches(isDisplayed()));
    }

    @Test
    public void emptyParkingSpotDisplaysValidationMessage() {

        // Attempt to search without entering a parking spot
        onView(withId(R.id.searchBtn)).perform(click());

        // Verify that the validation message is displayed
        onView(withId(R.id.result)).check(matches(withText(R.string.enter_parking_spot)));
    }

    private String getExpectedLicensePlate(String licensePlate) {

        // Retrieve the formatted expected license plate string from resources
        return androidx.test.platform.app.InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext()
                .getString(R.string.expected_license_plate, licensePlate);
    }
}

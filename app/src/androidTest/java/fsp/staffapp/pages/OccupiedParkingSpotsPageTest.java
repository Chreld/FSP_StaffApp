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

    @Rule
    public ActivityScenarioRule<OccupiedParkingSpotsPage> activityRule = new ActivityScenarioRule<>(OccupiedParkingSpotsPage.class);

    @Before
    public void setUp() {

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

        // Restore the real API.
        OccupiedParkingSpotsPage.parkingSpotApi = ApiClient::getLicensePlate;
    }

    @Test
    public void searchA1DisplaysExpectedLicensePlate() {

        onView(withId(R.id.spotInput)).perform(typeText("A1"), closeSoftKeyboard());

        onView(withId(R.id.searchBtn)).perform(click());

        onView(withId(R.id.result)).check(matches(withText(getExpectedLicensePlate("AB-11223"))));
    }

    @Test
    public void searchB2DisplaysExpectedLicensePlate() {

        onView(withId(R.id.spotInput)).perform(typeText("B2"), closeSoftKeyboard());

        onView(withId(R.id.searchBtn)).perform(click());

        onView(withId(R.id.result)).check(matches(withText(getExpectedLicensePlate("XY-55667"))));
    }

    @Test
    public void searchC3DisplaysNoCarMessageAndReportButton() {

        onView(withId(R.id.spotInput)).perform(typeText("C3"), closeSoftKeyboard());

        onView(withId(R.id.searchBtn)).perform(click());

        onView(withId(R.id.result)).check(matches(withText(R.string.no_car_expected)));

        onView(withId(R.id.reportBtn)).check(matches(isDisplayed()));
    }

    @Test
    public void emptyParkingSpotDisplaysValidationMessage() {

        onView(withId(R.id.searchBtn)).perform(click());

        onView(withId(R.id.result)).check(matches(withText(R.string.enter_parking_spot)));
    }

    private String getExpectedLicensePlate(String licensePlate) {

        return androidx.test.platform.app.InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext()
                .getString(R.string.expected_license_plate, licensePlate);
    }
}

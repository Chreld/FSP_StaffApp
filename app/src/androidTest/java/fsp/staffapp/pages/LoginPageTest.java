package fsp.staffapp.pages;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;

import fsp.staffapp.R;

@RunWith(AndroidJUnit4.class)
public class LoginPageTest {

    // Launches the LoginPage before each test
    @Rule
    public ActivityScenarioRule<LoginPage> activityRule = new ActivityScenarioRule<>(LoginPage.class);

    @Test
    public void incorrectLoginDisplaysError() {

        // Enter the correct staff email
        onView(withId(R.id.emailInput)).perform(typeText("Staff@fsp.dk"));

        // Enter an incorrect password
        onView(withId(R.id.passwordInput)).perform(typeText("badPassword"), closeSoftKeyboard());

        // Attempt to log in
        onView(withId(R.id.loginButton)).perform(click());

        // Verify that the login error message is displayed
        onView(withId(R.id.loginMessage)).check(matches(withText(R.string.login_error)));
    }

    @Test
    public void emptyCredentialsDisplaysError() {

        // Attempt to log in without entering any credentials
        onView(withId(R.id.loginButton)).perform(click());

        // Verify that the login error message is displayed
        onView(withId(R.id.loginMessage)).check(matches(withText(R.string.login_error)));
    }

    @Test
    public void incorrectEmailDisplaysError() {

        // Enter an incorrect email
        onView(withId(R.id.emailInput)).perform(typeText("wrong@example.com"));

        // Enter a password
        onView(withId(R.id.passwordInput)).perform(typeText("1234"), closeSoftKeyboard());

        // Attempt to log in
        onView(withId(R.id.loginButton)).perform(click());

        // Verify that the login error message is displayed
        onView(withId(R.id.loginMessage)).check(matches(withText(R.string.login_error)));
    }

    @Test
    public void validLoginOpensMainMenu() {

        // Enter the staff email
        onView(withId(R.id.emailInput)).perform(typeText("Staff@fsp.dk"));

        // Enter the correct staff password
        onView(withId(R.id.passwordInput)).perform(typeText("1234"), closeSoftKeyboard());

        // Attempt to log in
        onView(withId(R.id.loginButton)).perform(click());

        // Verify that the main menu buttons are displayed
        onView(withId(R.id.usedSpotsButton)).check(matches(isDisplayed()));

        onView(withId(R.id.reportIllegalButton)).check(matches(isDisplayed()));

        onView(withId(R.id.logoutButton)).check(matches(isDisplayed()));
    }

    @Test
    public void logoutReturnsToLoginPage() {

        // Enter the staff email
        onView(withId(R.id.emailInput)).perform(typeText("Staff@fsp.dk"));

        // Enter the correct staff password
        onView(withId(R.id.passwordInput)).perform(typeText("1234"), closeSoftKeyboard());

        // Log in
        onView(withId(R.id.loginButton)).perform(click());

        // Verify that the logout button is displayed in the main menu
        onView(withId(R.id.logoutButton)).check(matches(isDisplayed()));

        // Log out
        onView(withId(R.id.logoutButton)).perform(click());

        // Verify that the login screen is displayed again
        onView(withId(R.id.emailInput)).check(matches(isDisplayed()));

        onView(withId(R.id.passwordInput)).check(matches(isDisplayed()));
    }
}
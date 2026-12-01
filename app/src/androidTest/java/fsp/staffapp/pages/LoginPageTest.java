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

    @Rule
    public ActivityScenarioRule<LoginPage> activityRule = new ActivityScenarioRule<>(LoginPage.class);

    @Test
    public void incorrectLoginDisplaysError() {
        onView(withId(R.id.usernameInput)).perform(typeText("staff"));

        onView(withId(R.id.passwordInput)).perform(typeText("wrong"), closeSoftKeyboard());

        onView(withId(R.id.loginButton)).perform(click());

        onView(withId(R.id.loginMessage)).check(matches(withText(R.string.login_error)));
    }

    @Test
    public void emptyCredentialsDisplaysError() {
        onView(withId(R.id.loginButton)).perform(click());

        onView(withId(R.id.loginMessage)).check(matches(withText(R.string.login_error)));
    }

    @Test
    public void incorrectUsernameDisplaysError() {
        onView(withId(R.id.usernameInput)).perform(typeText("wrong"));

        onView(withId(R.id.passwordInput)).perform(typeText("1234"), closeSoftKeyboard());

        onView(withId(R.id.loginButton)).perform(click());

        onView(withId(R.id.loginMessage)).check(matches(withText(R.string.login_error)));
    }

    @Test
    public void validLoginOpensMainMenu() {
        onView(withId(R.id.usernameInput)).perform(typeText("staff"));

        onView(withId(R.id.passwordInput)).perform(typeText("1234"), closeSoftKeyboard());

        onView(withId(R.id.loginButton)).perform(click());

        onView(withId(R.id.usedSpotsButton)).check(matches(isDisplayed()));
    }
}
package fsp.staffapp.config;

/**
 * This is the config containing the ip and port to connect to the backend.
 * There is however an issue specifically when running android apps on localhost.
 * A hack is to run 'adb reverse'.
 * This cmd has been added to src/build.gradle.kts, which should run when the app runs.
 */
public class ApiConfig {
    public static final String BASE_URL = "http://localhost:9090";
}

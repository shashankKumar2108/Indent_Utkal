package utils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Loads per-module JSON test data arrays from src/test/resources for TestNG DataProviders.
 */
public final class TestDataLoader {

    private static final Gson GSON = new Gson();

    private TestDataLoader() {
    }

    public static <T> Object[][] loadAsDataProvider(String resourcePath, Class<T> itemClass) {
        try (InputStream is = TestDataLoader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("Test data resource not found: " + resourcePath);
            }
            Type listType = TypeToken.getParameterized(List.class, itemClass).getType();
            List<T> records = GSON.fromJson(new InputStreamReader(is, StandardCharsets.UTF_8), listType);
            Object[][] matrix = new Object[records.size()][1];
            for (int i = 0; i < records.size(); i++) {
                matrix[i][0] = records.get(i);
            }
            return matrix;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load test data from " + resourcePath, e);
        }
    }
}

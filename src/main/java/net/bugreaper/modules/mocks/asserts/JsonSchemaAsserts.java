package net.bugreaper.modules.mocks.asserts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema;
import static net.bugreaper.modules.mocks.enchanted.EnchantedSetup.BODY_ABSENT_KEY;
import static net.bugreaper.modules.mocks.enchanted.EnchantedSetup.BODY_WRONG_KEY;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonSchemaAsserts {

    private static final Logger logger = LoggerFactory.getLogger(JsonSchemaAsserts.class);

    private JsonSchemaAsserts() {
        throw new IllegalStateException("Utility class");
    }

    private static final ObjectMapper objectMapper = new ObjectMapper();

    // use for enchanted report for mocks (used enums)
    // if no assert error will be null
    public static String assertSchemaMethod(
            String expectedSchema,
            String actualJson,
            boolean returnReport) {

        String message;

        JsonNode jsonNode;

        try {
            jsonNode = objectMapper.readTree(actualJson);
        } catch (JsonProcessingException e) {
            message = "Schema assert failed (Actual body not JSON)";
            return handleSchemaResult(message, returnReport);
        }

        if (jsonNode.has(BODY_WRONG_KEY)) {
            message = "Schema assert failed (Actual body not JSON)";
            return handleSchemaResult(message, returnReport);
        }

        if (jsonNode.has(BODY_ABSENT_KEY)) {
            message = "Schema assert failed (Actual body absent)";
            return handleSchemaResult(message, returnReport);
        }

        try {
            assertThat(actualJson, matchesJsonSchema(expectedSchema));
            logger.debug("Schema passed");
            return null;
        } catch (AssertionError ex) {
            message = ex.getMessage();
            return handleSchemaResult(message, returnReport);
        }
    }

    private static String handleSchemaResult(
            String message,
            boolean returnReport) {

        if (returnReport) {
            return message;
        }

        throw new AssertionError(message);
    }
}

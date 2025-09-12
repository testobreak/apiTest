package core.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import core.logging.TestLogger;

public class JsonComparisonUtil {
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Compares actual JSON response with expected JSON from file
     * @param actualResponse The actual API response as String
     * @param expectedJsonFilePath Path to the expected JSON file
     * @return ComparisonResult containing comparison details
     */
    public static ComparisonResult compareWithFile(String actualResponse, String expectedJsonFilePath) {
        try {
            TestLogger.logInfo("Starting JSON comparison with file: " + expectedJsonFilePath);
            
            // Read expected JSON from file
            Path filePath = Paths.get(expectedJsonFilePath);
            String expectedJson = Files.readString(filePath);
            
            // Parse both JSONs
            JsonNode actualNode = objectMapper.readTree(actualResponse);
            JsonNode expectedNode = objectMapper.readTree(expectedJson);
            
            // Perform comparison
            ComparisonResult result = compareJsonNodes(actualNode, expectedNode, "");
            
            TestLogger.logInfo("JSON comparison completed. Match: " + result.isMatch());
            if (!result.isMatch()) {
                TestLogger.logInfo("Differences found: " + result.getDifferences().size());
                for (String diff : result.getDifferences()) {
                    TestLogger.logInfo("Difference: " + diff);
                }
            }
            
            return result;
            
        } catch (IOException e) {
            TestLogger.logError("Error reading expected JSON file: " + expectedJsonFilePath, e);
            return new ComparisonResult(false, List.of("Error reading file: " + e.getMessage()));
        } catch (Exception e) {
            TestLogger.logError("Error during JSON comparison", e);
            return new ComparisonResult(false, List.of("Comparison error: " + e.getMessage()));
        }
    }
    
    /**
     * Compares two JSON strings directly
     * @param actualJson The actual JSON response
     * @param expectedJson The expected JSON response
     * @return ComparisonResult containing comparison details
     */
    public static ComparisonResult compareJsonStrings(String actualJson, String expectedJson) {
        try {
            TestLogger.logInfo("Starting JSON string comparison");
            
            JsonNode actualNode = objectMapper.readTree(actualJson);
            JsonNode expectedNode = objectMapper.readTree(expectedJson);
            
            ComparisonResult result = compareJsonNodes(actualNode, expectedNode, "");
            
            TestLogger.logInfo("JSON comparison completed. Match: " + result.isMatch());
            return result;
            
        } catch (Exception e) {
            TestLogger.logError("Error during JSON string comparison", e);
            return new ComparisonResult(false, List.of("Comparison error: " + e.getMessage()));
        }
    }
    
    /**
     * Recursively compares two JsonNode objects
     */
    private static ComparisonResult compareJsonNodes(JsonNode actual, JsonNode expected, String path) {
        List<String> differences = new ArrayList<>();
        
        // Check if both are null
        if (actual == null && expected == null) {
            return new ComparisonResult(true, differences);
        }
        
        // Check if one is null
        if (actual == null || expected == null) {
            differences.add("Null mismatch at path: " + path);
            return new ComparisonResult(false, differences);
        }
        
        // Check node types
        if (actual.getNodeType() != expected.getNodeType()) {
            differences.add("Type mismatch at path: " + path + 
                " (actual: " + actual.getNodeType() + ", expected: " + expected.getNodeType() + ")");
            return new ComparisonResult(false, differences);
        }
        
        // Compare based on node type
        switch (actual.getNodeType()) {
            case OBJECT:
                return compareObjects((ObjectNode) actual, (ObjectNode) expected, path);
            case ARRAY:
                return compareArrays((ArrayNode) actual, (ArrayNode) expected, path);
            case STRING:
            case NUMBER:
            case BOOLEAN:
                if (!actual.equals(expected)) {
                    differences.add("Value mismatch at path: " + path + 
                        " (actual: " + actual.asText() + ", expected: " + expected.asText() + ")");
                    return new ComparisonResult(false, differences);
                }
                break;
            case NULL:
                // Both are null, which is fine
                break;
        }
        
        return new ComparisonResult(true, differences);
    }
    
    /**
     * Compares two JSON objects
     */
    private static ComparisonResult compareObjects(ObjectNode actual, ObjectNode expected, String path) {
        List<String> differences = new ArrayList<>();
        
        // Get all field names from both objects
        var actualFields = actual.fieldNames();
        var expectedFields = expected.fieldNames();
        
        // Check for missing fields in actual
        expected.fieldNames().forEachRemaining(fieldName -> {
            if (!actual.has(fieldName)) {
                differences.add("Missing field in actual: " + path + "." + fieldName);
            }
        });
        
        // Check for extra fields in actual
        actual.fieldNames().forEachRemaining(fieldName -> {
            if (!expected.has(fieldName)) {
                differences.add("Extra field in actual: " + path + "." + fieldName);
            }
        });
        
        // Compare common fields
        actual.fieldNames().forEachRemaining(fieldName -> {
            if (expected.has(fieldName)) {
                String currentPath = path.isEmpty() ? fieldName : path + "." + fieldName;
                ComparisonResult fieldResult = compareJsonNodes(
                    actual.get(fieldName), 
                    expected.get(fieldName), 
                    currentPath
                );
                if (!fieldResult.isMatch()) {
                    differences.addAll(fieldResult.getDifferences());
                }
            }
        });
        
        return new ComparisonResult(differences.isEmpty(), differences);
    }
    
    /**
     * Compares two JSON arrays
     */
    private static ComparisonResult compareArrays(ArrayNode actual, ArrayNode expected, String path) {
        List<String> differences = new ArrayList<>();
        
        // Check array sizes
        if (actual.size() != expected.size()) {
            differences.add("Array size mismatch at path: " + path + 
                " (actual: " + actual.size() + ", expected: " + expected.size() + ")");
            return new ComparisonResult(false, differences);
        }
        
        // Compare each element
        for (int i = 0; i < actual.size(); i++) {
            String currentPath = path + "[" + i + "]";
            ComparisonResult elementResult = compareJsonNodes(
                actual.get(i), 
                expected.get(i), 
                currentPath
            );
            if (!elementResult.isMatch()) {
                differences.addAll(elementResult.getDifferences());
            }
        }
        
        return new ComparisonResult(differences.isEmpty(), differences);
    }
    
    /**
     * Result class for JSON comparison
     */
    public static class ComparisonResult {
        private final boolean match;
        private final List<String> differences;
        
        public ComparisonResult(boolean match, List<String> differences) {
            this.match = match;
            this.differences = differences != null ? differences : new ArrayList<>();
        }
        
        public boolean isMatch() {
            return match;
        }
        
        public List<String> getDifferences() {
            return differences;
        }
        
        public String getSummary() {
            if (match) {
                return "JSON comparison: MATCH";
            } else {
                return "JSON comparison: MISMATCH - " + differences.size() + " differences found";
            }
        }
    }
}

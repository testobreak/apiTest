package core.logging;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class ApiLoggingFilter implements Filter {
    
    @Override
    public Response filter(FilterableRequestSpecification requestSpec, 
                          FilterableResponseSpecification responseSpec, 
                          FilterContext ctx) {
        
        // Log API call
        String method = requestSpec.getMethod();
        String url = requestSpec.getURI();
        TestLogger.logApiCall(method, url);
        
        // Log headers (excluding sensitive ones)
        if (requestSpec.getHeaders() != null && requestSpec.getHeaders().size() > 0) {
            TestLogger.logInfo("Headers: " + requestSpec.getHeaders().toString());
        }
        
        // Log payload if present
        if (requestSpec.getBody() != null) {
            String body = requestSpec.getBody().toString();
            TestLogger.logPayload(body);
        }
        
        // Execute the request
        Response response = ctx.next(requestSpec, responseSpec);
        
        // Log response
        int statusCode = response.getStatusCode();
        String responseBody = response.getBody().asString();
        TestLogger.logResponse(statusCode, responseBody);
        
        return response;
    }
}

package core.http;

import core.config.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;


public class RequestSpecFactory {
    public static RequestSpecification create() {
        return new RequestSpecBuilder()
                .setBaseUri(Config.baseUrl())
                .setContentType(ContentType.JSON)
                .setConfig(RestAssuredConfig.config()
                    .sslConfig(SSLConfig.sslConfig().relaxedHTTPSValidation()))
                .build();
    }
}

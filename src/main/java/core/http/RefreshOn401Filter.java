package core.http;

import core.auth.TokenManager;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class RefreshOn401Filter implements Filter {
    private final TokenManager tokens;
    public RefreshOn401Filter(TokenManager tokens){ this.tokens = tokens; }

    @Override
    public Response filter(FilterableRequestSpecification req,
                           FilterableResponseSpecification res,
                           FilterContext ctx) {
        // attach token
        req.removeHeader("Authorization");
        String token = tokens.getToken();
        req.header("Authorization", token);
        Response r = ctx.next(req, res);

        if (r.statusCode() == 401) {
            // refresh once and retry
            tokens.forceRefresh();
            req.removeHeader("Authorization");
            String refreshedToken = tokens.getToken();
            req.header("Authorization", refreshedToken);
            r = ctx.next(req, res);
        }
        return r;
    }
}

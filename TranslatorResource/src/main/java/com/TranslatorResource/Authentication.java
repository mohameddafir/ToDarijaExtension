package com.TranslatorResource;

import jakarta.annotation.Priority;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.Priorities;
import java.io.IOException;
import java.util.Base64;
import java.util.StringTokenizer;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class Authentication implements ContainerRequestFilter {

    private static final String AUTHENTICATION_SCHEME = "Basic";
    
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "secret123";

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        
        String authorizationHeader = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);

        if (authorizationHeader == null || !authorizationHeader.startsWith(AUTHENTICATION_SCHEME + " ")) {
            abortWithUnauthorized(requestContext);
            return;
        }

        String base64Credentials = authorizationHeader.substring(AUTHENTICATION_SCHEME.length()).trim();
        
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(base64Credentials);
            String credentials = new String(decodedBytes, "UTF-8");
            
            StringTokenizer tokenizer = new StringTokenizer(credentials, ":");
            String username = tokenizer.nextToken();
            String password = tokenizer.nextToken();

            if (!isValidUser(username, password)) {
                abortWithUnauthorized(requestContext);
            }
            
        } catch (Exception e) {
            abortWithUnauthorized(requestContext);
        }
    }

    private boolean isValidUser(String username, String password) {
        return USERNAME.equals(username) && PASSWORD.equals(password);
    }

    private void abortWithUnauthorized(ContainerRequestContext requestContext) {
        requestContext.abortWith(
            Response.status(Response.Status.UNAUTHORIZED)
                .header(HttpHeaders.WWW_AUTHENTICATE, AUTHENTICATION_SCHEME + " realm=\"Translation API\"")
                .entity("{ \"error\": \"Unauthorized\", \"message\": \"Invalid credentials\" }")
                .build()
        );
    }
}
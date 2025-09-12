#!/bin/bash

# Set environment variables for the BNG API tests
export API_BASE_URL="https://api-qa.bng.ai"
export AUTH_LOGIN_URL="https://isms-alpha.aidash.io/"
export POST_LOGIN_HOST="isms-alpha.aidash.io"
export AUTH_USER="wizard@mailinator.com"
export AUTH_PASS="Test@1234"
export TOKEN_CACHE_PATH=".tokens/access_token.json"
export TOKEN_TTL="3600"

# Run the tests using Maven
echo "Running BNG API tests with environment variables..."
echo "API_BASE_URL: $API_BASE_URL"
echo "AUTH_USER: $AUTH_USER"
echo "POST_LOGIN_HOST: $POST_LOGIN_HOST"
echo ""

mvn test

echo ""
echo "Tests completed!"

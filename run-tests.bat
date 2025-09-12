d @echo off

REM Set environment variables for the BNG API tests
set API_BASE_URL=https://api-qa.bng.ai
set AUTH_LOGIN_URL=https://isms-alpha.aidash.io/
set POST_LOGIN_HOST=isms-alpha.aidash.io
set AUTH_USER=wizard@mailinator.com
set AUTH_PASS=Test@1234
set TOKEN_CACHE_PATH=.tokens/access_token.json
set TOKEN_TTL=3600

REM Run the tests using Maven
echo Running BNG API tests with environment variables...
mvn test

echo Tests completed!
pause

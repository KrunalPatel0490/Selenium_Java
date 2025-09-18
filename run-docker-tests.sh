#!/bin/bash

# Build the test image
docker-compose build tests

# Run the tests
docker-compose up --exit-code-from tests tests
test_exit_code=$?

# Stop and remove containers
docker-compose down

exit $test_exit_code

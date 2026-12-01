#!/bin/sh
set -eu
cd "$(dirname "$0")"
java -version
exec ./mvnw spring-boot:run

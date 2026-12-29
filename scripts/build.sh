#!/bin/bash

cd "$(dirname "$0")/.." || exit 1

rm -rf out dist
mkdir -p dist

javac -d out --module-source-path src $(find src -name "*.java") || exit 1

jar --create \
    --file dist/task-cli.jar \
    --main-class com.app.MainApp \
    -C out/com.app com/app \
    -C out/com.cli cli \
    -C out/com.cli storage \
    -C out/com.jsonutils array \
    -C out/com.jsonutils converter \
    -C out/com.jsonutils exception \
    -C out/com.jsonutils formatter \
    -C out/com.jsonutils lexer \
    -C out/com.jsonutils object \
    -C out/com.jsonutils parser \
    -C out/com.jsonutils path \
    -C out/com.jsonutils serializer \
    -C out/com.jsonutils token \
    -C out/com.jsonutils utils \
    -C out/com.tasktracker models \
    -C out/com.tasktracker services

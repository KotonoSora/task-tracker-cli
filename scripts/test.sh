#!/bin/bash

set -euo pipefail

cd "$(dirname "$0")/.." || exit 1

bash ./scripts/build.sh

rm -rf out-test
mkdir -p out-test

javac \
    --module-path out \
    --add-modules com.cli,com.tasktracker,com.jsonutils \
    -d out-test \
    $(find tests -name "*.java") || exit 1

java \
    --module-path out \
    --add-modules com.cli,com.tasktracker,com.jsonutils \
    -cp out-test \
    -Dtask.cli.jar="$PWD/dist/task-cli.jar" \
    com.tests.TestRunner

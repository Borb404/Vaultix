#!/usr/bin/env bash
# Compiles and runs the project on macOS and Linux.
#
# Usage:  bash run.sh              runs the application (main.App)
#         bash run.sh Main         runs the console test of BankService
#         bash run.sh ModelDemo    runs the console test of the model classes
set -e
cd "$(dirname "$0")"
CLASSNAME="${1:-App}"
javac -d bin -sourcepath src "src/main/${CLASSNAME}.java"
java -cp bin "main.${CLASSNAME}"

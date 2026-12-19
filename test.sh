#!/bin/sh
set -eu
cd "$(dirname "$0")"
sh build.sh
mkdir -p build/test-classes
find tests -name '*.java' -print | sort > build/test-sources.txt
find tests -name '*Test.java' -print | sort > build/test-programs.txt
case "$(javac -version 2>&1)" in
  *" 1.8."*) javac -encoding UTF-8 -source 8 -target 8 -cp build/classes -d build/test-classes @build/test-sources.txt ;;
  *) javac -encoding UTF-8 --release 8 -cp build/classes -d build/test-classes @build/test-sources.txt ;;
esac
count=0
while IFS= read -r source; do
  test_class=$(printf '%s' "$source" | sed 's/\.java$//; s,/,.,g')
  echo "Running $test_class"
  java -ea -Djava.awt.headless=true -cp build/classes:build/test-classes "$test_class"
  count=$((count + 1))
done < build/test-programs.txt
echo "$count test programs passed."

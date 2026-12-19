#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/classes
find src -name '*.java' -print | sort > build/sources.txt
case "$(javac -version 2>&1)" in
  *" 1.8."*) javac -encoding UTF-8 -source 8 -target 8 -d build/classes @build/sources.txt ;;
  *) javac -encoding UTF-8 --release 8 -d build/classes @build/sources.txt ;;
esac
echo "Compiled application into build/classes."

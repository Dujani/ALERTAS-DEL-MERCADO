#!/bin/bash
# Reintenta Gradle ante fallos transitorios de resolución de plugins.
for i in 1 2 3; do
  if ./gradlew "$@"; then exit 0; fi
  echo "Reintento Gradle $i"; sleep 15
done
exit 1

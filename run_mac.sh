#!/bin/bash
# ============================================================
# run_mac.sh — Use this instead of mvn javafx:run on macOS
# macOS requires -XstartOnFirstThread for JavaFX to work
# ============================================================

echo "Compiling..."
mvn compile -q

if [ $? -ne 0 ]; then
  echo "Compile failed. Run 'mvn compile' to see errors."
  exit 1
fi

echo "Running..."
# Find all JavaFX jars downloaded by Maven into ~/.m2
JAVAFX_JARS=$(find ~/.m2/repository/org/openjfx -name "*.jar" 2>/dev/null | tr '\n' ':')

java -XstartOnFirstThread \
     --module-path "target/classes:${JAVAFX_JARS}" \
     --add-modules javafx.controls,javafx.fxml \
     -m hotel.management/hotel.ui.MainApp
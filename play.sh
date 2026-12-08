#!/bin/bash

CURRENT_DIR="$(pwd)"
EXPECTED_DIR="${CURRENT_DIR##*/}"

if [[ "$EXPECTED_DIR" == "Breakout" ]]; then
	echo "Breakout installation directory found."

	if [[ -d "$CURRENT_DIR/target" ]]; then
		echo "Maven build directory found."

		if [[ -f "$CURRENT_DIR/target/Breakout-1.0-SNAPSHOT.jar" ]]; then
			echo "Game found, launching game..."
			java -jar "$CURRENT_DIR/target/Breakout-1.0-SNAPSHOT.jar"
		else
			echo "Java JAR file missing, please compile the project using: mvn clean package"
			exit 1
		fi

	else
		echo "Maven build folder does not exist, please compile the project using: mvn clean package"
		exit 1
	fi

else
	echo "Please run the script from the Breakout installation directory."
	exit 1
fi

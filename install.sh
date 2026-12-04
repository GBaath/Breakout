#!/bin/bash

# Installation variables
REPO_URL="https://github.com/GBaath/Breakout.git"
OS="$(uname -s)"

echo -e   "\n*************************"
echo        "* Breakout Installation *"
echo        "*************************"

# Dependency checks
echo -e "\nChecking Dependencies..."


# Check that Git is installed
if command -v git &> /dev/null; then
    GIT_VERSION="$(git --version | cut -d " " -f 3)"
    echo "Git version ${GIT_VERSION} installed."
else
    echo "Git is not installed, please install Git."
    exit 1
fi


# Check that Java is installed and has the correct version
if command -v java &> /dev/null; then
    JAVA_VERSION="$(java --version | head -n 1 | cut -d ' ' -f 2)"
    echo "Java version ${JAVA_VERSION} installed."
    if [[ "$(echo "$JAVA_VERSION" | cut -d '.' -f 1 | head -n 2)" != "25" ]]; then
        echo "Java 25 required, please install Java JDK 25."
        exit 1
    fi
else
    echo "Java is not installed, please install Java JDK 25."
    exit 1
fi


# Download remote repo
echo -e "\nDownloading and Compiling Game..."
git clone $REPO_URL

cd Breakout

# Use different Maven Wrapper syntax depending on OS
if [[ "$OS" == Linux* ]] || [[ "$OS" == Darwin* ]]; then
    ./mvnw clean package
elif [[ "$OS" == MINGW* ]] || [[ "$OS" == MSYS* ]] || [[ "$OS" == CYGWIN* ]]; then
    ./mvnw.cmd clean package
else
    echo "Unsupported operating system: $OS"
    exit 1
fi


echo -e   "\n***************************"
echo        "* Installation Successful *"
echo        "***************************"

echo -e "\nRun run.sh script in the Breakout directory to play the game!"

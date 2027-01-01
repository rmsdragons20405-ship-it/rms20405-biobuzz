#!/bin/bash
# Point directly to Android Studio's adb tool
ADB="$HOME/Library/Android/sdk/platform-tools/adb"

"$ADB" connect 192.168.43.1:5555

# Pull all files inside the Datalogs folder to your local Google Drive synced folder
"$ADB" pull /sdcard/FIRST/java/src/Datalogs/. "$HOME/Documents/datalogging/"

# Optional: Delete the logs from the robot after pulling
"$ADB" shell rm -f /sdcard/FIRST/java/src/Datalogs/*.txt

echo "Datalogs synced!"

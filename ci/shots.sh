#!/bin/sh
# Installs the APK on the emulator and captures phone, landscape and tablet in both themes.
mkdir -p preview
adb install -r app/build/outputs/apk/release/app-release.apk
adb logcat -c
shot() { adb exec-out screencap -p > "preview/$1.png"; }
start() {
  adb shell am force-stop com.kirobeta.app
  adb shell am start -n com.kirobeta.app/.MainActivity
  sleep "$1"
}
scroll() { adb shell input swipe $1 $2 $1 $3 600; sleep 4; }

adb shell cmd uimode night yes
start 30; shot 01-phone-dark-hero
scroll 500 1900 300; shot 02-phone-dark-latest
scroll 500 1900 300; scroll 500 1900 300; shot 03-phone-dark-more
scroll 500 1900 300; scroll 500 1900 300; shot 04-phone-dark-lists
adb shell cmd uimode night no
start 15; shot 05-phone-light-hero
scroll 500 1900 300; shot 06-phone-light-latest
adb shell input tap 270 1500; sleep 5; shot 07-phone-light-details

adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
start 15; shot 08-landscape-light
adb shell settings put system user_rotation 0
adb shell wm size 1600x2560
adb shell wm density 320
adb shell cmd uimode night yes
start 20; shot 09-tablet-dark-hero
scroll 800 2300 400; shot 10-tablet-dark-latest

adb logcat -d -b crash > preview/crash.txt

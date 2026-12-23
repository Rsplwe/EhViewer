#!/bin/sh
# Builds an unsigned ipa for sideloading, which signs it with the Apple ID of the user.
set -e
cd "$(dirname "$0")"
OUT="$PWD/build"
rm -rf "$OUT/Payload" "$OUT/EhViewer.ipa"
xcodebuild -project iosApp.xcodeproj -scheme EhViewer -configuration "${1:-Release}" -sdk iphoneos \
    -derivedDataPath "$OUT/DerivedData" CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO CODE_SIGN_IDENTITY="" build
mkdir -p "$OUT/Payload"
cp -R "$OUT/DerivedData/Build/Products/${1:-Release}-iphoneos/EhViewer.app" "$OUT/Payload/"
(cd "$OUT" && zip -qry EhViewer.ipa Payload)
rm -rf "$OUT/Payload"
echo "$OUT/EhViewer.ipa"

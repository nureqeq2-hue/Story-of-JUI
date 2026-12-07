#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
TARGET="$ROOT/app/src/main/java/com/jui/storyofjui/MainActivity.kt"

if ! command -v sha256sum >/dev/null 2>&1; then
  echo "sha256sum পাওয়া যায়নি। আগে চালাও: pkg install coreutils"
  exit 1
fi
if [ ! -f "$TARGET" ]; then
  echo "MainActivity.kt পাওয়া যায়নি। ZIP ফাইলের মূল ফোল্ডার থেকে চালাও।"
  exit 1
fi

printf 'নতুন shared password লিখুন (লেখা স্ক্রিনে দেখা যাবে না): '
IFS= read -r -s PASS
echo
if [ "${#PASS}" -lt 12 ]; then
  unset PASS
  echo "নিরাপত্তার জন্য অন্তত ১২ অক্ষরের পাসওয়ার্ড দিন।"
  exit 1
fi
HASH="$(printf 'StoryOfJUI-shared-lock-v1:%s' "$PASS" | sha256sum | cut -d' ' -f1)"
unset PASS

if ! grep -q 'private val sharedPasswordHash = ' "$TARGET"; then
  unset HASH
  echo "পাসওয়ার্ড সেটিংসের লাইন পাওয়া যায়নি; ফাইল পরিবর্তন করা হয়নি।"
  exit 1
fi
sed -i "s|private val sharedPasswordHash = .*|private val sharedPasswordHash = \"$HASH\"|" "$TARGET"
unset HASH

echo "Shared password hash সেট হয়েছে। এখন এই ফাইল commit/push করলে তৈরি APK-তে সব ফোনের জন্য একই পাসওয়ার্ড থাকবে।"
echo "পাসওয়ার্ডটি কাউকে পাঠিও না এবং GitHub-এ plaintext password লিখো না।"

#!/usr/bin/env bash
# Build the debug APK (the one that goes to the phone, as in Tofu/Miso) and attach it to a new
# GitHub release on the private repo RB-Khang/Natto. The owner downloads it from the release page.
#   scripts/release-apk.sh            build + release
#   scripts/release-apk.sh --no-build release the APK already built
# Refuses a dirty tree: a build must be traceable to a pushed commit.
set -euo pipefail
cd "$(dirname "$0")/.."

if [[ -n "$(git status --porcelain)" ]]; then echo "working tree not clean: commit first" >&2; exit 1; fi
git push -q origin HEAD

if [[ "${1:-}" != "--no-build" ]]; then
  export JAVA_HOME="${JAVA_HOME:-$HOME/.local/opt/jdk-17.0.21+9}"
  trap './gradlew --stop -q || true' EXIT      # also when a test fails
  # memory cap: an out-of-memory build gets killed, not the terminal
  systemd-run --user --scope -q -p MemoryMax=6G -p MemorySwapMax=0 \
    ./gradlew --console=plain -q :core:test :app:testDebugUnitTest :app:assembleDebug
  ./gradlew --stop -q || true
  trap - EXIT
fi

commit=$(git rev-parse --short=7 HEAD)
version=$(sed -n 's/.*versionName = "\(.*\)".*/\1/p' app/build.gradle.kts)
stamp=$(date +%Y%m%d-%H%M)
name="Natto-${version}-${stamp}-${commit}.apk"
tag="build-${stamp}-${commit}"
out="build/release/$name"
mkdir -p build/release
cp app/build/outputs/apk/debug/app-debug.apk "$out"

notes=$(git log -1 --format='%s%n%n%b' | sed '/^Co-Authored-By/d;/^Claude-Session/d')
gh release create "$tag" "$out" --repo RB-Khang/Natto --target "$(git rev-parse HEAD)" \
  --title "Natto $version · $stamp · $commit" --notes "$notes" --prerelease >/dev/null
echo "https://github.com/RB-Khang/Natto/releases/tag/$tag"

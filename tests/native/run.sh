#!/usr/bin/env bash
# Builds the two plugins for this computer and runs the sound engine tests.
# Needs: g++, cmake, pkg-config, liblilv-dev, lv2-dev, and scripts/fetch_deps.sh.
# With an argument, also writes the test sounds as WAV files into that folder.
set -euo pipefail
cd "$(dirname "$0")/../.."
out="$PWD/build/native-test"
mkdir -p "$out/compat"
echo '#include <lv2/core/lv2.h>' > "$out/compat/lv2.h"
for pair in GxBlueAmp:gx_blueamp GxUltraCab:gx_ultracab; do
  bundle="${pair%%:*}.lv2"; name="${pair##*:}"
  src="third_party/GxPlugins.lv2/$bundle"
  mkdir -p "$out/plugins/$bundle"
  # shellcheck disable=SC2046
  g++ -fPIC -O2 -std=c++17 -w -shared -I"$out/compat" $(pkg-config --cflags lv2) \
    -I"$src" -I"$src/dsp" -I"$src/plugin" "$src/plugin/$name.cpp" -lm \
    -o "$out/plugins/$bundle/$name.so"
  cp "$src"/plugin/*.ttl "$out/plugins/$bundle/"
done
cmake -S tests/native -B "$out/cmake" >/dev/null
cmake --build "$out/cmake" -j4
"$out/cmake/engine_test" "$out/plugins" "$@"

#!/usr/bin/env bash
# Fetches the source code the sound engine is built from, each at one fixed
# commit, into third_party/. To take a newer version, change the commit here.
set -euo pipefail
cd "$(dirname "$0")/.."

fetch() { # folder, address, commit
  local dir="third_party/$1"
  if [ "$(git --git-dir="$dir/.git" rev-parse HEAD 2>/dev/null)" = "$3" ]; then
    return
  fi
  echo "== $1 $3"
  rm -rf "$dir"
  git init -q "$dir"
  git -C "$dir" remote add origin "$2"
  git -C "$dir" fetch -q --depth 1 origin "$3"
  git -C "$dir" -c advice.detachedHead=false checkout -q FETCH_HEAD
}

fetch lv2 https://gitlab.com/lv2/lv2.git 3c57dae600a5ad8d05acd53ee3490f7d91cb7be6
fetch zix https://gitlab.com/drobilla/zix.git 3a026cd65b26eba0c8c60c7f8fdaa9acd97ba4b6
fetch serd https://gitlab.com/drobilla/serd.git 3c7e7b1c1376083c4236e95f13e4f495dfb2e5cc
fetch sord https://gitlab.com/drobilla/sord.git 4b5232bb91e7f2f1b84df384494d073fabbcd312
fetch sratom https://gitlab.com/lv2/sratom.git 9e8ee84eed502e6030ce8bb49694fd28542b08fc
# This fork builds for Android; the original does not.
fetch lilv https://github.com/atsushieno/lilv 15bd526f078b3183b6db494e04367903a9f26743
fetch GuitarRackCraft https://github.com/Varcain/GuitarRackCraft 024da31825e3016ecfb1e8ced20719f5524b8e5d
# The two plugins are submodules, so this commit fixes their versions too.
fetch GxPlugins.lv2 https://github.com/brummer10/GxPlugins.lv2 19df03e5e1be1a97bf3c60c66a0d3f830c0f35b9

git -C third_party/lilv submodule update -q --init --recursive --depth 1
git -C third_party/GxPlugins.lv2 submodule update -q --init --depth 1 GxBlueAmp.lv2 GxUltraCab.lv2

mkdir -p third_party/patches/lilv
cp third_party/GuitarRackCraft/3rd_party/patches/lilv/*.patch third_party/patches/lilv/

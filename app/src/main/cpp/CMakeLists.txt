# myguitar_audio: the sound engine (C++17, Oboe, lilv).
# Builds on Android via Gradle/NDK. tests/native has its own CMakeLists.txt.
cmake_minimum_required(VERSION 3.22.1)
project(myguitar_audio)
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(myguitar_audio SHARED
    audio_engine.cpp
    jni_bridge.cpp
    karplus_strong.cpp
    lv2_host.cpp
    lv2_host_lilv.cpp
    plugin_chain.cpp
)

target_include_directories(myguitar_audio PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})

# Oboe via Prefab (app/build.gradle.kts enables prefab = true).
find_package(oboe REQUIRED CONFIG)
target_link_libraries(myguitar_audio
    oboe::oboe
    android
    log
)

# LV2 host libraries, built by scripts/build_plugins_arm64.sh.
set(LV2 ${CMAKE_CURRENT_SOURCE_DIR}/../../../../build/lv2-prefix)
target_compile_definitions(myguitar_audio PRIVATE MYGUITAR_WITH_LILV)
target_include_directories(myguitar_audio PRIVATE ${LV2}/include)
foreach(name lilv sratom sord serd zix)
    target_include_directories(myguitar_audio PRIVATE ${LV2}/include/${name}-0)
endforeach()
foreach(name lilv sratom sord serd zix)
    target_link_libraries(myguitar_audio ${LV2}/lib/lib${name}-0.a)
endforeach()
target_link_libraries(myguitar_audio dl)

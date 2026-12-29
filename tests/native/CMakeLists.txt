# Sound engine tests on Linux, with the real GxBlueAmp and GxUltraCab.
# Run tests/native/run.sh; it fetches and builds what is needed.
cmake_minimum_required(VERSION 3.22)
project(myguitar_native_tests CXX)
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
if(NOT CMAKE_BUILD_TYPE)
  set(CMAKE_BUILD_TYPE Release)
endif()
set(CPP ${CMAKE_CURRENT_SOURCE_DIR}/../../app/src/main/cpp)

find_package(PkgConfig REQUIRED)
pkg_check_modules(LILV REQUIRED IMPORTED_TARGET lilv-0)

add_executable(engine_test engine_test.cpp
  ${CPP}/audio_engine.cpp ${CPP}/karplus_strong.cpp ${CPP}/lv2_host.cpp
  ${CPP}/lv2_host_lilv.cpp ${CPP}/plugin_chain.cpp)
target_include_directories(engine_test PRIVATE ${CPP})
target_compile_definitions(engine_test PRIVATE MYGUITAR_WITH_LILV)
target_compile_options(engine_test PRIVATE -Wall -Wextra -Werror)
target_link_libraries(engine_test PkgConfig::LILV)

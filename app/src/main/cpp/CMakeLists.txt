cmake_minimum_required(VERSION 3.22.1)
project(natto_synth C)

add_library(natto_synth SHARED natto_synth.c)
target_compile_options(natto_synth PRIVATE -O3 -ffast-math -Wall -Wno-unused-parameter -Wno-unused-function)
target_link_libraries(natto_synth m log)
# 16 KB page alignment (Android 15+ devices).
target_link_options(natto_synth PRIVATE "-Wl,-z,max-page-size=16384")

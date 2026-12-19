cmake_minimum_required(VERSION 3.22.1)
project("ingenioso_llama" LANGUAGES C CXX)

set(CMAKE_C_STANDARD 11)
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# llama.cpp oficial (ggml-org/llama.cpp, MIT) fijado al tag b13209.
# El codigo fuente NO va en git (40 MB el tarball): se baja de la fuente
# oficial con hash verificado antes de compilar:
#   Windows: powershell -ExecutionPolicy Bypass -File scripts\descargar-llama-cpp.ps1
#   Linux/macOS: bash scripts/descargar-llama-cpp.sh
# Sin ese paso el build truena aqui con este mensaje, a proposito: mejor
# un error claro que una app sin motor que simule respuestas.
set(LLAMA_CPP_DIR "${CMAKE_CURRENT_LIST_DIR}/llama.cpp")
if(NOT EXISTS "${LLAMA_CPP_DIR}/include/llama.h")
    message(FATAL_ERROR
        "Falta llama.cpp en app/src/main/cpp/llama.cpp. "
        "Corre scripts/descargar-llama-cpp.ps1 (Windows) o "
        "scripts/descargar-llama-cpp.sh antes de compilar. "
        "Guia completa: MOTOR-LLAMA-CPP.md")
endif()

# Solo el nucleo (libllama + ggml), estatico dentro de nuestra .so:
# sin common, sin herramientas, sin servidor, sin OpenSSL, sin GPU.
# GGML_NATIVE=OFF: binario arm64 base que corre en cualquier POCO
# arm64; optimizar por CPU concreta queda para despues de medir.
set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_COMMON OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TOOLS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_SERVER OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_APP OFF CACHE BOOL "" FORCE)
set(LLAMA_OPENSSL OFF CACHE BOOL "" FORCE)
set(GGML_NATIVE OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP OFF CACHE BOOL "" FORCE)

add_subdirectory("${LLAMA_CPP_DIR}" build-llama)

add_library(ingenioso_llama SHARED llama_jni.cpp)

target_include_directories(ingenioso_llama PRIVATE
        "${LLAMA_CPP_DIR}/include"
        "${LLAMA_CPP_DIR}/ggml/include")

target_link_libraries(ingenioso_llama PRIVATE
        llama
        android
        log)

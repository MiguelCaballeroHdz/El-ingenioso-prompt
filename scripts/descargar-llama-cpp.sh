#!/usr/bin/env bash
# Descarga llama.cpp OFICIAL (ggml-org/llama.cpp, licencia MIT) fijado
# al tag b13209, verifica su SHA-256 y lo deja en
# app/src/main/cpp/llama.cpp (fuera de git, ver .gitignore).
#
# Uso (desde la raiz del proyecto, una sola vez antes de compilar):
#   bash scripts/descargar-llama-cpp.sh
#
# Si el hash no coincide, borra lo descargado y truena: nunca compila
# con un fuente distinto al fijado. Guia completa: MOTOR-LLAMA-CPP.md
set -euo pipefail

TAG="b13209"
COMMIT="a48159cd9903ccaaa585f393ec086a0a921d89b5"
URL="https://codeload.github.com/ggml-org/llama.cpp/tar.gz/refs/tags/${TAG}"
SHA256="d8d0f74cd33a7f45ae6f3af2a8faadedaa9a0b855572d1947680298f9e2115d3"

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
DESTINO="$RAIZ/app/src/main/cpp/llama.cpp"
MARCA="$DESTINO/.tag-$TAG"

if [ -f "$MARCA" ] && [ -f "$DESTINO/include/llama.h" ]; then
    echo "llama.cpp $TAG ya esta en app/src/main/cpp/llama.cpp. Nada que bajar."
    exit 0
fi

# Temporal junto al proyecto: /tmp puede estar lleno o en otro disco.
TEMPORAL="$RAIZ/.llama-cpp-$TAG.tar.gz.tmp"
trap 'rm -f "$TEMPORAL"' EXIT
echo "Bajando llama.cpp $TAG (oficial, ~40 MB)..."
curl -fL -o "$TEMPORAL" "$URL"

if command -v sha256sum >/dev/null 2>&1; then
    HASH_REAL="$(sha256sum "$TEMPORAL" | awk '{print $1}')"
else
    HASH_REAL="$(shasum -a 256 "$TEMPORAL" | awk '{print $1}')"
fi
if [ "$HASH_REAL" != "$SHA256" ]; then
    echo "SHA-256 no coincide. Esperado $SHA256, llego $HASH_REAL." >&2
    echo "Borrado; no se compila con esto." >&2
    exit 1
fi
echo "Hash verificado: $HASH_REAL"

rm -rf "$DESTINO"
mkdir -p "$DESTINO"
tar -xzf "$TEMPORAL" -C "$DESTINO" --strip-components=1

if [ ! -f "$DESTINO/include/llama.h" ]; then
    echo "Descomprimio pero falta include/llama.h. Revisa MOTOR-LLAMA-CPP.md." >&2
    exit 1
fi
echo "$TAG $COMMIT" > "$MARCA"
echo "Listo: llama.cpp $TAG en app/src/main/cpp/llama.cpp (fuera de git)."
echo "Siguiente paso: compila en Android Studio (guia en MOTOR-LLAMA-CPP.md)."

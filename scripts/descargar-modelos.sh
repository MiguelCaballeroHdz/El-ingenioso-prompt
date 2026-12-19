#!/usr/bin/env bash
# Descarga los pesos cara+voz de la fuente oficial y verifica SHA-256.
# Los pesos NO van en git (63 MB). Corre esto antes de compilar:
#   bash scripts/descargar-modelos.sh
# Si un hash no coincide, el script truena y borra el archivo: no se
# compila con un modelo distinto al fijado. Ver LICENCIAS-MODELOS.md.
set -euo pipefail
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
DESTINO="$RAIZ/app/src/main/assets/modelos"
mkdir -p "$DESTINO"

descargar() {
    nombre="$1"; url="$2"; sha="$3"; tamano="$4"
    ruta="$DESTINO/$nombre"
    if [ -f "$ruta" ] && [ "$(stat -c%s "$ruta" 2>/dev/null || stat -f%z "$ruta")" = "$tamano" ] \
        && echo "$sha  $ruta" | sha256sum -c - >/dev/null 2>&1; then
        echo "OK (ya estaba): $nombre"
        return
    fi
    echo "Descargando $nombre ..."
    curl -fL -o "$ruta" "$url"
    if ! echo "$sha  $ruta" | sha256sum -c - >/dev/null; then
        rm -f "$ruta"
        echo "Hash no coincide para $nombre. Archivo borrado; no compiles con esto." >&2
        exit 1
    fi
    echo "OK verificado: $nombre"
}

descargar "face_recognition_sface_2021dec.onnx" \
    "https://media.githubusercontent.com/media/opencv/opencv_zoo/47534e27c9851bb1128ccc0102f1145e27f23f98/models/face_recognition_sface/face_recognition_sface_2021dec.onnx" \
    "0ba9fbfa01b5270c96627c4ef784da859931e02f04419c829e83484087c34e79" \
    "38696353"

descargar "wespeaker_en_voxceleb_resnet34_LM.onnx" \
    "https://github.com/k2-fsa/sherpa-onnx/releases/download/speaker-recongition-models/wespeaker_en_voxceleb_resnet34_LM.onnx" \
    "ce2c5db3fb2c438f1d58de35577c951bc27ea0d41ef74968de4a480a1a59e39b" \
    "26530589"

echo "Modelos listos en app/src/main/assets/modelos. Ahora sí: assembleDebug."

# --- Sprint 3: Vosk español (voz a texto) + Qwen3-0.6B (lenguaje) ---
# Vosk: zip oficial de Alpha Cephei, se descomprime en assets y se le
# escribe el archivo uuid que StorageService exige para desempaquetar.
VOSK_ZIP="$DESTINO/vosk-model-small-es-0.42.zip"
VOSK_DIR="$DESTINO/vosk-model-small-es-0.42"
VOSK_SHA="09b239888f633ef2f0b4e09736e3d9936acfd810bc65d53fad45261762c6511f"
if [ -f "$VOSK_DIR/am/final.mdl" ] && [ -f "$VOSK_DIR/uuid" ]; then
    echo "OK (ya estaba): vosk-model-small-es-0.42"
else
    echo "Descargando vosk-model-small-es-0.42.zip ..."
    curl -fL -o "$VOSK_ZIP" "https://alphacephei.com/vosk/models/vosk-model-small-es-0.42.zip"
    if ! echo "$VOSK_SHA  $VOSK_ZIP" | sha256sum -c - >/dev/null; then
        rm -f "$VOSK_ZIP"
        echo "Hash no coincide para Vosk. Archivo borrado; no compiles con esto." >&2
        exit 1
    fi
    rm -rf "$VOSK_DIR"
    unzip -q "$VOSK_ZIP" -d "$DESTINO"
    rm -f "$VOSK_ZIP"
    echo "$VOSK_SHA" > "$VOSK_DIR/uuid"
    echo "OK verificado: vosk-model-small-es-0.42"
fi

# Qwen: GGUF oficial Q8_0 (639 MB) NO va en el APK ni en git. Se baja a
# modelos-locales/ y se copia al telefono (guia en
# SPRINT-3-QWEN-VOSK-TEXTO.md). Ojo: el repo oficial de Qwen solo
# publica Q8_0; el Q4_K_M de 484 MB seria de terceros o cuantizado por
# nosotros (decision anotada en el documento del sprint).
QWEN_DIR="$RAIZ/modelos-locales"
mkdir -p "$QWEN_DIR"
QWEN_RUTA="$QWEN_DIR/Qwen3-0.6B-Q8_0.gguf"
QWEN_SHA="9465e63a22add5354d9bb4b99e90117043c7124007664907259bd16d043bb031"
if [ -f "$QWEN_RUTA" ] && echo "$QWEN_SHA  $QWEN_RUTA" | sha256sum -c - >/dev/null 2>&1; then
    echo "OK (ya estaba): Qwen3-0.6B-Q8_0.gguf"
else
    echo "Descargando Qwen3-0.6B-Q8_0.gguf (639 MB, paciencia) ..."
    curl -fL -o "$QWEN_RUTA" "https://huggingface.co/Qwen/Qwen3-0.6B-GGUF/resolve/23749fefcc72300e3a2ad315e1317431b06b590a/Qwen3-0.6B-Q8_0.gguf"
    if ! echo "$QWEN_SHA  $QWEN_RUTA" | sha256sum -c - >/dev/null; then
        rm -f "$QWEN_RUTA"
        echo "Hash no coincide para Qwen. Archivo borrado; no lo uses." >&2
        exit 1
    fi
    echo "OK verificado: Qwen3-0.6B-Q8_0.gguf en modelos-locales/"
fi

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

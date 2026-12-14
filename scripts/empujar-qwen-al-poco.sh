#!/usr/bin/env bash
# Empaqueta Qwen en el POCO con un solo comando: verifica el GGUF
# fijado (descargandolo si falta) y lo empuja por adb a la carpeta
# externa de la app, que es donde la app lo busca
# (EstadoModelosLocales: getExternalFilesDir/modelos).
# Qwen NO va en el APK ni en git: 639 MB no caben en GitHub (limite
# 100 MB por archivo) ni en la descarga base de Play (200 MB). Para
# repartir por Play despues tocara Play Asset Delivery o descarga
# dentro de la app; para probar, esto deja el telefono listo.
# Uso (con el POCO conectado por USB y depuracion USB activa):
#   bash scripts/empujar-qwen-al-poco.sh
set -euo pipefail
raiz="$(cd "$(dirname "$0")/.." && pwd)"
paquete="com.xalapa.gateboxlauncher"
nombre="Qwen3-0.6B-Q8_0.gguf"
tamano=639446688
sha256="9465e63a22add5354d9bb4b99e90117043c7124007664907259bd16d043bb031"
ruta_local="$raiz/modelos-locales/$nombre"
destino_remoto="/sdcard/Android/data/$paquete/files/modelos"

qwen_ok() {
  [ -f "$ruta_local" ] &&
  [ "$(stat -c %s "$ruta_local" 2>/dev/null || stat -f %z "$ruta_local")" = "$tamano" ] &&
  [ "$(sha256sum "$ruta_local" | cut -d' ' -f1)" = "$sha256" ]
}
if ! qwen_ok; then
  echo "Qwen no esta verificado en modelos-locales/. Bajando con scripts/descargar-modelos.sh ..."
  bash "$raiz/scripts/descargar-modelos.sh"
  qwen_ok || { echo "Qwen sigue sin verificar en $ruta_local (tamano o hash). No se empuja nada." >&2; exit 1; }
fi
echo "OK Qwen local verificado: $nombre ($tamano bytes)"

command -v adb >/dev/null 2>&1 || { echo "No encontre adb en PATH. Instala Android platform-tools." >&2; exit 1; }
dispositivos="$(adb devices | grep -c $'\tdevice$' || true)"
if [ "$dispositivos" != "1" ]; then
  echo "adb no ve exactamente un POCO listo. Conecta el POCO por USB, activa depuracion USB y acepta la huella en el telefono." >&2
  adb devices >&2
  exit 1
fi
echo "OK POCO conectado"

adb shell pm list packages "$paquete" | grep -q "$paquete" || {
  echo "La app ($paquete) no esta instalada en el POCO. Instala primero el APK y vuelve a correr este script." >&2
  exit 1
}

adb shell mkdir -p "$destino_remoto"
echo "Empujando $nombre a $destino_remoto (639 MB, paciencia) ..."
adb push "$ruta_local" "$destino_remoto/$nombre"
remoto="$(adb shell stat -c %s "$destino_remoto/$nombre" | tr -d '\r')"
if [ "$remoto" != "$tamano" ]; then
  echo "El archivo en el POCO mide $remoto bytes y debia medir $tamano. Vuelve a correr el script." >&2
  exit 1
fi
echo "OK Qwen en el POCO: $destino_remoto/$nombre ($remoto bytes)"
echo "Abre la app: el estado de modelos debe decir que Qwen esta listo. Escribe 'Hola, quien eres?' y anota cuanto tarda la primera respuesta."

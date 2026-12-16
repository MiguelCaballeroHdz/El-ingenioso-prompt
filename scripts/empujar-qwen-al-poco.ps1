# Empaqueta Qwen en el POCO con un solo comando: verifica el GGUF
# fijado (descargandolo si falta) y lo empuja por adb a la carpeta
# externa de la app, que es donde la app lo busca
# (EstadoModelosLocales: getExternalFilesDir/modelos).
# Qwen NO va en el APK ni en git: 639 MB no caben en GitHub (limite
# 100 MB por archivo) ni en la descarga base de Play (200 MB). Para
# repartir por Play despues tocara Play Asset Delivery o descarga
# dentro de la app; para probar, esto deja el telefono listo.
# Uso (con el POCO conectado por USB y depuracion USB activa):
#   powershell -ExecutionPolicy Bypass -File scripts\empujar-qwen-al-poco.ps1
$ErrorActionPreference = "Stop"
$raiz = Split-Path -Parent $PSScriptRoot
$paquete = "com.xalapa.gateboxlauncher"
$nombre = "Qwen3-0.6B-Q8_0.gguf"
$tamano = 639446688
$sha256 = "9465e63a22add5354d9bb4b99e90117043c7124007664907259bd16d043bb031"
$rutaLocal = Join-Path $raiz "modelos-locales\$nombre"
$destinoRemoto = "/sdcard/Android/data/$paquete/files/modelos"

# 1. Qwen local verificado; si falta o no coincide, se baja con el
#    script de modelos (fuente oficial + hash) y se re-verifica.
function Test-QwenLocal {
    (Test-Path $rutaLocal) -and
    ((Get-Item $rutaLocal).Length -eq $tamano) -and
    ((Get-FileHash $rutaLocal -Algorithm SHA256).Hash.ToLower() -eq $sha256)
}
if (-not (Test-QwenLocal)) {
    Write-Host "Qwen no esta verificado en modelos-locales\. Bajando con scripts\descargar-modelos.ps1 ..."
    & powershell -ExecutionPolicy Bypass -File (Join-Path $raiz "scripts\descargar-modelos.ps1")
    if (-not (Test-QwenLocal)) {
        throw "Qwen sigue sin verificar en $rutaLocal (tamano o hash). No se empuja nada."
    }
}
Write-Host "OK Qwen local verificado: $nombre ($tamano bytes)"

# 2. adb: en PATH o en el SDK de Android Studio.
$adb = $null
$cmd = Get-Command adb -ErrorAction SilentlyContinue
if ($cmd) { $adb = $cmd.Source }
if (-not $adb) {
    $candidato = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
    if (Test-Path $candidato) { $adb = $candidato }
}
if (-not $adb) {
    throw "No encontre adb. Instala Android Studio (SDK platform-tools) o agrega adb al PATH."
}

# 3. Exactamente un dispositivo listo.
$lineas = & $adb devices | Select-String "^\S+\s+device$"
if (-not $lineas -or $lineas.Count -ne 1) {
    throw "adb no ve exactamente un POCO listo. Conecta el POCO por USB, activa depuracion USB y acepta la huella en el telefono. Salida: $(& $adb devices)"
}
Write-Host "OK POCO conectado: $($lineas[0].ToString().Trim())"

# 4. La app debe estar instalada (su carpeta externa nace con ella).
$instalada = & $adb shell pm list packages $paquete
if ($instalada -notmatch [regex]::Escape($paquete)) {
    throw "La app ($paquete) no esta instalada en el POCO. Instala primero el APK (assembleDebug + instalar) y vuelve a correr este script."
}

# 5. Empuje y verificacion remota por tamano exacto.
& $adb shell mkdir -p $destinoRemoto | Out-Null
Write-Host "Empujando $nombre a $destinoRemoto (639 MB, paciencia) ..."
& $adb push $rutaLocal "$destinoRemoto/$nombre"
$remoto = (& $adb shell stat -c %s "$destinoRemoto/$nombre").Trim()
if ($remoto -ne "$tamano") {
    throw "El archivo en el POCO mide $remoto bytes y debia medir $tamano. Vuelve a correr el script."
}
Write-Host "OK Qwen en el POCO: $destinoRemoto/$nombre ($remoto bytes)"
Write-Host "Abre la app: el estado de modelos debe decir que Qwen esta listo. Escribe 'Hola, quien eres?' y anota cuanto tarda la primera respuesta."

# Descarga los pesos cara+voz de la fuente oficial y verifica SHA-256.
# Los pesos NO van en git (63 MB). Corre esto en la PC antes de compilar:
#   powershell -ExecutionPolicy Bypass -File scripts\descargar-modelos.ps1
# Si un hash no coincide, el script truena y borra el archivo: no se
# compila con un modelo distinto al fijado. Ver LICENCIAS-MODELOS.md.
$ErrorActionPreference = "Stop"
$raiz = Split-Path -Parent $PSScriptRoot
$destino = Join-Path $raiz "app\src\main\assets\modelos"
New-Item -ItemType Directory -Force -Path $destino | Out-Null

$modelos = @(
    @{
        Nombre = "face_recognition_sface_2021dec.onnx"
        Url = "https://media.githubusercontent.com/media/opencv/opencv_zoo/47534e27c9851bb1128ccc0102f1145e27f23f98/models/face_recognition_sface/face_recognition_sface_2021dec.onnx"
        Sha256 = "0ba9fbfa01b5270c96627c4ef784da859931e02f04419c829e83484087c34e79"
        Tamano = 38696353
    },
    @{
        Nombre = "wespeaker_en_voxceleb_resnet34_LM.onnx"
        Url = "https://github.com/k2-fsa/sherpa-onnx/releases/download/speaker-recongition-models/wespeaker_en_voxceleb_resnet34_LM.onnx"
        Sha256 = "ce2c5db3fb2c438f1d58de35577c951bc27ea0d41ef74968de4a480a1a59e39b"
        Tamano = 26530589
    }
)

foreach ($modelo in $modelos) {
    $ruta = Join-Path $destino $modelo.Nombre
    if ((Test-Path $ruta) -and ((Get-Item $ruta).Length -eq $modelo.Tamano) -and
        ((Get-FileHash $ruta -Algorithm SHA256).Hash.ToLower() -eq $modelo.Sha256)) {
        Write-Host "OK (ya estaba): $($modelo.Nombre)"
        continue
    }
    Write-Host "Descargando $($modelo.Nombre) ..."
    Invoke-WebRequest -Uri $modelo.Url -OutFile $ruta
    $hash = (Get-FileHash $ruta -Algorithm SHA256).Hash.ToLower()
    if ($hash -ne $modelo.Sha256 -or (Get-Item $ruta).Length -ne $modelo.Tamano) {
        Remove-Item $ruta -Force
        throw "Hash o tamano no coincide para $($modelo.Nombre): $hash. Archivo borrado; no compiles con esto."
    }
    Write-Host "OK verificado: $($modelo.Nombre)"
}
Write-Host "Modelos listos en app\src\main\assets\modelos. Ahora si: assembleDebug."

# --- Sprint 3: Vosk espanol (voz a texto) + Qwen3-0.6B (lenguaje) ---
$voskZip = Join-Path $destino "vosk-model-small-es-0.42.zip"
$voskDir = Join-Path $destino "vosk-model-small-es-0.42"
$voskSha = "09b239888f633ef2f0b4e09736e3d9936acfd810bc65d53fad45261762c6511f"
if ((Test-Path (Join-Path $voskDir "am\final.mdl")) -and (Test-Path (Join-Path $voskDir "uuid"))) {
    Write-Host "OK (ya estaba): vosk-model-small-es-0.42"
} else {
    Write-Host "Descargando vosk-model-small-es-0.42.zip ..."
    Invoke-WebRequest -Uri "https://alphacephei.com/vosk/models/vosk-model-small-es-0.42.zip" -OutFile $voskZip
    $hash = (Get-FileHash $voskZip -Algorithm SHA256).Hash.ToLower()
    if ($hash -ne $voskSha) {
        Remove-Item $voskZip -Force
        throw "Hash no coincide para Vosk: $hash. Archivo borrado; no compiles con esto."
    }
    if (Test-Path $voskDir) { Remove-Item $voskDir -Recurse -Force }
    Expand-Archive -Path $voskZip -DestinationPath $destino -Force
    Remove-Item $voskZip -Force
    Set-Content -Path (Join-Path $voskDir "uuid") -Value $voskSha -NoNewline
    Write-Host "OK verificado: vosk-model-small-es-0.42"
}

# Qwen: GGUF oficial Q8_0 (639 MB) NO va en el APK ni en git. Se baja a
# modelos-locales\ y se copia al telefono (guia en
# SPRINT-3-QWEN-VOSK-TEXTO.md).
$qwenDir = Join-Path $raiz "modelos-locales"
New-Item -ItemType Directory -Force -Path $qwenDir | Out-Null
$qwenRuta = Join-Path $qwenDir "Qwen3-0.6B-Q8_0.gguf"
$qwenSha = "9465e63a22add5354d9bb4b99e90117043c7124007664907259bd16d043bb031"
if ((Test-Path $qwenRuta) -and ((Get-FileHash $qwenRuta -Algorithm SHA256).Hash.ToLower() -eq $qwenSha)) {
    Write-Host "OK (ya estaba): Qwen3-0.6B-Q8_0.gguf"
} else {
    Write-Host "Descargando Qwen3-0.6B-Q8_0.gguf (639 MB, paciencia) ..."
    Invoke-WebRequest -Uri "https://huggingface.co/Qwen/Qwen3-0.6B-GGUF/resolve/23749fefcc72300e3a2ad315e1317431b06b590a/Qwen3-0.6B-Q8_0.gguf" -OutFile $qwenRuta
    $hash = (Get-FileHash $qwenRuta -Algorithm SHA256).Hash.ToLower()
    if ($hash -ne $qwenSha) {
        Remove-Item $qwenRuta -Force
        throw "Hash no coincide para Qwen: $hash. Archivo borrado; no lo uses."
    }
    Write-Host "OK verificado: Qwen3-0.6B-Q8_0.gguf en modelos-locales\"
}

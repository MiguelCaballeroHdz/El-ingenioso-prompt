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

# Descarga llama.cpp OFICIAL (ggml-org/llama.cpp, licencia MIT) fijado
# al tag b13209, verifica su SHA-256 y lo deja en
# app\src\main\cpp\llama.cpp (fuera de git, ver .gitignore).
#
# Uso (desde la raiz del proyecto, una sola vez antes de compilar):
#   powershell -ExecutionPolicy Bypass -File scripts\descargar-llama-cpp.ps1
#
# Si el hash no coincide, borra lo descargado y truena: nunca compila
# con un fuente distinto al fijado. Guia completa: MOTOR-LLAMA-CPP.md
$ErrorActionPreference = "Stop"

$Tag = "b13209"
$Commit = "a48159cd9903ccaaa585f393ec086a0a921d89b5"
$Url = "https://codeload.github.com/ggml-org/llama.cpp/tar.gz/refs/tags/$Tag"
$Sha256 = "d8d0f74cd33a7f45ae6f3af2a8faadedaa9a0b855572d1947680298f9e2115d3"

$Raiz = Split-Path -Parent $PSScriptRoot
$Destino = Join-Path $Raiz "app\src\main\cpp\llama.cpp"
$Marca = Join-Path $Destino ".tag-$Tag"

if ((Test-Path $Marca) -and (Test-Path (Join-Path $Destino "include\llama.h"))) {
    Write-Host "llama.cpp $Tag ya esta en app\src\main\cpp\llama.cpp. Nada que bajar."
    exit 0
}

$Temporal = Join-Path $env:TEMP "llama-cpp-$Tag.tar.gz"
Write-Host "Bajando llama.cpp $Tag (oficial, ~40 MB)..."
Invoke-WebRequest -Uri $Url -OutFile $Temporal

$HashReal = (Get-FileHash -Path $Temporal -Algorithm SHA256).Hash.ToLower()
if ($HashReal -ne $Sha256) {
    Remove-Item $Temporal -Force
    throw "SHA-256 no coincide. Esperado $Sha256, llego $HashReal. Borrado; no se compila con esto."
}
Write-Host "Hash verificado: $HashReal"

if (Test-Path $Destino) { Remove-Item $Destino -Recurse -Force }
New-Item -ItemType Directory -Force -Path $Destino | Out-Null

# tar.exe viene con Windows 10/11. --strip-components quita la carpeta
# raiz llama.cpp-b13209 del tarball.
tar -xzf $Temporal -C $Destino --strip-components=1
if ($LASTEXITCODE -ne 0) { throw "tar fallo al descomprimir llama.cpp." }
Remove-Item $Temporal -Force

if (-not (Test-Path (Join-Path $Destino "include\llama.h"))) {
    throw "Descomprimio pero falta include\llama.h. Revisa MOTOR-LLAMA-CPP.md."
}
Set-Content -Path $Marca -Value "$Tag $Commit"
Write-Host "Listo: llama.cpp $Tag en app\src\main\cpp\llama.cpp (fuera de git)."
Write-Host "Siguiente paso: compila en Android Studio (guia en MOTOR-LLAMA-CPP.md)."

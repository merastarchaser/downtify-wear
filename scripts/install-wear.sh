#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/.."
SDK_PATH="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
ADB_PATH="$SDK_PATH/platform-tools/adb"
APK_PATH="${DOWNTIFY_WEAR_APK:-$PWD/dist/Downtify-Wear-0.3.0-wear.2.apk}"
if [ "$#" -ne 2 ]; then
  echo 'Uso: ./scripts/install-wear.sh IP:PUERTO_ENLACE IP:PUERTO_DEPURACION'
  echo 'Abre en el reloj Depuración inalámbrica → Enlazar dispositivo con código.'
  exit 1
fi
if [ ! -x "$ADB_PATH" ]; then echo "No se encontró adb en $ADB_PATH"; exit 1; fi
if [ ! -f "$APK_PATH" ]; then echo "No se encontró el APK: $APK_PATH"; exit 1; fi
"$ADB_PATH" pair "$1"
"$ADB_PATH" connect "$2"
features=$("$ADB_PATH" -s "$2" shell pm list features)
case "$features" in *android.hardware.type.watch*) ;; *) echo 'El dispositivo no se identifica como reloj Wear OS. Instalación detenida.'; exit 1 ;; esac
printf 'Modelo: '
"$ADB_PATH" -s "$2" shell getprop ro.product.model
"$ADB_PATH" -s "$2" install -r "$APK_PATH"
"$ADB_PATH" -s "$2" shell am start -n com.henriquesebastiao.downtify.wear/.MainActivity
echo 'Instalado. Enlaza el servidor desde Downtify en el reloj.'

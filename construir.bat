@echo off
REM Compila la app, corre las pruebas, genera Kover y el APK firmado. El resultado queda en construir.log
cd /d "%~dp0"
set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
echo INICIO > construir.log
call gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:koverHtmlReport :app:assembleRelease --console=plain --continue >> construir.log 2>&1
echo CODIGO_SALIDA %ERRORLEVEL% >> construir.log
if exist app\build\outputs\apk\release\app-release.apk copy /Y app\build\outputs\apk\release\app-release.apk apk\HuertoEscolar-v2.0.apk >> construir.log
echo FIN >> construir.log

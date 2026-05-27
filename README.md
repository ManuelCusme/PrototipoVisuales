Sistema de Registro de Empleados — Instrucciones rápidas (PowerShell)
=================================================================

Este README contiene los comandos exactos para Windows PowerShell para iniciar la app, abrir el servidor QR y probar el flujo móvil usando la IP del PC: 10.79.17.247 y puerto 8082.

Importante: pega los comandos exactamente en PowerShell (no en el navegador). Si PowerShell requiere privilegios para crear reglas de firewall, ejecútalo "Como administrador".

1) Generar classpath con Maven
--------------------------------
Ejecuta en la raíz del proyecto:

```powershell
& "$env:USERPROFILE\tools\maven-3.9.9\bin\mvn.cmd" -q dependency:build-classpath "-Dmdep.outputFile=target/cp.txt"
```

2) Iniciar la aplicación (GUI + servidor QR)
-------------------------------------------
Esto arranca la app en segundo plano y levanta el servidor HTTP para recibir peticiones desde móviles.

```powershell
$cp = Get-Content target/cp.txt -Raw
Start-Process -FilePath 'C:\Program Files\Java\jdk-25\bin\javaw.exe' -ArgumentList @('-cp', "target/classes;$cp", 'com.empresa.sistema.Main')
```

3) (Si el móvil no puede conectar) Abrir el puerto en el Firewall de Windows
-----------------------------------------------------------------------------
Si el móvil da timeout, ejecuta (requiere PowerShell con permisos de administrador):

```powershell
New-NetFirewallRule -DisplayName "SistemaEmpleados QR" -Direction Inbound -LocalPort 8082 -Protocol TCP -Action Allow
```

4) Generar el QR firmado (genera `qr\qr_1712345678.png` y muestra la URL)
---------------------------------------------------------------------
Este comando imprime la URL firmada (la que debes abrir desde el móvil) y guarda la imagen PNG en la carpeta `qr`.

```powershell
$cp = Get-Content target/cp.txt -Raw
& 'C:\Program Files\Java\jdk-25\bin\java.exe' -cp "target/classes;$cp" com.empresa.sistema.tools.QrDemoMain 1712345678
```

Ejemplo de URL resultante (tu IP puede variar; usa la que imprima `QrDemoMain`):

```
http://10.79.17.247:8082/picar?c=1712345678&t=1779824849&h=50b1ec7e174441d2f2427dd4dc1628382c5086341df070f0f9a60184578ae52e
```

5) Probar la URL desde el PC (opcional — para ver el JSON de respuesta)
---------------------------------------------------------------------
Pega la URL exacta que imprimió `QrDemoMain` en este comando:

```powershell
Invoke-WebRequest -UseBasicParsing -Uri "http://10.79.17.247:8082/picar?c=1712345678&t=1779824849&h=50b1ec7e174441d2f2427dd4dc1628382c5086341df070f0f9a60184578ae52e" -TimeoutSec 10 | Select-Object -ExpandProperty Content
```

6) Abrir desde el móvil
-----------------------
- Conecta el móvil a la misma Wi‑Fi que el PC (NO uses datos móviles para esta prueba).
- Abre el navegador del móvil y visita exactamente la URL que imprimió `QrDemoMain`.
- Si da timeout: verifica la IP del PC (ejecuta `ipconfig` en el PC), revisa que el Firewall permite el puerto 8082 y que la URL coincide con la IP actual.

7) Limpiar (quitar la regla del Firewall cuando ya no la necesites)
-----------------------------------------------------------------

```powershell
Remove-NetFirewallRule -DisplayName "SistemaEmpleados QR"
```

Notas finales
-------------
- No pegues los comandos en el navegador; deben ir en PowerShell.
- Si la IP del PC cambia, regenera el QR o sustituye la IP en la URL por la correcta.
- Cambia `qr.secret` en `src/main/resources/config.properties` por una clave fuerte para producción.

Si quieres, puedo ejecutar ahora la petición de prueba desde el PC y pegarte la respuesta JSON; dime si quieres que la haga. 

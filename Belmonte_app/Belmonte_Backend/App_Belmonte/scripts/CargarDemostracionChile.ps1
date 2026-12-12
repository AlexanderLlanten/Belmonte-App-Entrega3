param([switch]$SoloVerificar,[string]$FechaBase='')
$ErrorActionPreference='Stop'
$python='C:\Program Files\PostgreSQL\18\pgAdmin 4\python\python.exe'
if(!(Test-Path -LiteralPath $python)) {throw 'No se encontro el Python incluido con pgAdmin de PostgreSQL 18.'}
$script=Join-Path $PSScriptRoot 'CargarDemostracionChile.py'
$arguments=@($script)
if($SoloVerificar) {$arguments+='--verificar'}
if($FechaBase) {$arguments+=@('--fecha-base',$FechaBase)}
& $python @arguments
if($LASTEXITCODE -ne 0) {throw 'La carga no finalizo. Conserva datos-demo/PRIVADO dentro del backend para poder continuar sin duplicar cuentas.'}

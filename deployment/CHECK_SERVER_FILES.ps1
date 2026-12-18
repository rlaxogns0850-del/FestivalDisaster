$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$checks = @{}
$checks['paper-1.21.1.jar'] = '39bd8c00b9e18de91dcabd3cc3dcfa5328685a53b7187a2f63280c22e2d287b9'
$checks['plugins/FestivalChaseBackdrop-1.0.0.jar'] = '89add78e0ff84c83c2a890fd78107f99bcf30d0e01e83a54b7639287808cdc1c'
$checks['plugins/FestivalChaseMode-1.5.0.jar'] = '526a26686ec4ede110a252e00c36cdd6dd1eff4b5ff008d7d75636b0c150fbce'
$checks['plugins/FestivalDisaster-0.9.8.jar'] = '320277d7ecdd82ba0f0d994b572c9e1e12dbed88863de504eccab6043da48311'
$checks['plugins/FestivalLobby-1.0.1.jar'] = '70a4084d9070d8d27bb589de1e208fa96bc1c5cd631b29ca08b3dbccfe8d0852'
$checks['plugins/FestivalServerDefaults-1.0.1.jar'] = '46dd44b1ab1bd3c08283ec95107e8068abe552827e2799dce01102d9679ef123'
$checks['plugins/FestivalWorldPolish-1.0.4.jar'] = 'e86d5f169b25b2d40caec2cc5f5a147a93152149d47fc3e91e9f04cb1f487d4d'
$checks['plugins/FestivalFlow-0.2.1-SNAPSHOT.jar'] = 'a1f89b495bd311dc2a005844addae3acc5b0595195e50561c8b304e8088da974'
$checks['CLIENT_RESOURCE_PACK/FestivalDisaster-UI-ResourcePack-1.21.1-v0.7.9.zip'] = 'e37cab8de884aef2112bc342601279eebeff9e95572e6422d6b9b24391ab575b'

$failed = $false
foreach ($relative in $checks.Keys) {
  $path = Join-Path $root $relative
  if (-not (Test-Path -LiteralPath $path -PathType Leaf)) {
    Write-Host ('MISSING: ' + $relative) -ForegroundColor Red
    $failed = $true
    continue
  }
  $actual = (Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash.ToLowerInvariant()
  if ($actual -ne $checks[$relative]) {
    Write-Host ('FAIL: ' + $relative) -ForegroundColor Red
    Write-Host ('  expected: ' + $checks[$relative])
    Write-Host ('  actual:   ' + $actual)
    $failed = $true
  }
  else {
    Write-Host ('OK: ' + $relative) -ForegroundColor Green
  }
}
if ($failed) { exit 1 }
Write-Host 'All critical server, plugin and resource-pack files passed SHA-256 checks.' -ForegroundColor Green
exit 0

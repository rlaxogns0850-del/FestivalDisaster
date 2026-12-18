param(
    [string]$Repository = "rlaxogns0850-del/FestivalDisaster",
    [string]$Tag = "server-v1.2.8"
)
$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$ZipName = 'FestivalDisaster-Server-v1.2.8-Paper-1.21.1-PUBLIC.zip'
$Zip = Join-Path $Root $ZipName
if (-not (Test-Path -LiteralPath $Zip)) {
    $Zip = Join-Path (Split-Path -Parent $Root) $ZipName
}
$Hash = "$Zip.sha256"
if (-not (Test-Path -LiteralPath $Zip)) { throw "ZIP not found beside this script or one folder above: $ZipName" }
if (-not (Test-Path -LiteralPath $Hash)) { throw "SHA256 file not found: $Hash" }

$ExpectedHash = ((Get-Content -LiteralPath $Hash -Raw).Trim() -split '\s+')[0].ToLowerInvariant()
$ActualHash = (Get-FileHash -LiteralPath $Zip -Algorithm SHA256).Hash.ToLowerInvariant()
if ($ExpectedHash -ne $ActualHash) {
    throw "ZIP SHA-256 mismatch. Expected $ExpectedHash, got $ActualHash"
}
Write-Host "ZIP SHA-256 verified: $ActualHash" -ForegroundColor Green

if (-not (Get-Command gh -ErrorAction SilentlyContinue)) {
    throw "GitHub CLI (gh) is required. Install it from https://cli.github.com/ and run 'gh auth login' first."
}
& gh auth status
if ($LASTEXITCODE -ne 0) { throw "GitHub authentication is not ready. Run 'gh auth login' and retry." }

$Notes = @"
FestivalDisaster Paper 1.21.1 server bundle v1.2.8.

This public-safe bundle preserves the five world folders and server plugins. It intentionally excludes player-specific inventories/progress and operator/whitelist/user-cache entries. Paper runtime caches are regenerated at first startup; the official Paper 1.21.1 build #133 JAR is downloaded and SHA-256 checked by 1_DOWNLOAD_PAPER.bat.

Read README_FIRST_KO.txt before starting. Verify the current Minecraft EULA yourself and only start if you agree.
"@
$NotesPath = Join-Path $Root 'GITHUB_RELEASE_NOTES.txt'
Set-Content -LiteralPath $NotesPath -Value $Notes -Encoding UTF8

& gh release view $Tag --repo $Repository *> $null
if ($LASTEXITCODE -eq 0) {
    & gh release upload $Tag $Zip $Hash --repo $Repository --clobber
} else {
    & gh release create $Tag $Zip $Hash --repo $Repository --title 'FestivalDisaster Server v1.2.8 - Paper 1.21.1' --notes-file $NotesPath
}
if ($LASTEXITCODE -ne 0) { throw 'GitHub Release upload failed. Check gh output and repository write permission.' }
Write-Host "Upload complete: https://github.com/$Repository/releases/tag/$Tag" -ForegroundColor Green

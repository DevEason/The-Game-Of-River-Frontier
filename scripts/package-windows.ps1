# Requires PowerShell 7, an x64 JDK 25, Maven 3, and WiX 3.14+ on PATH for the installer.
[CmdletBinding()]
param(
    [Parameter(Mandatory)]
    [ValidatePattern('^\d{1,3}\.\d{1,3}\.\d{1,5}$')]
    [string]$Version,
    [switch]$PortableOnly,
    [string]$MavenRepository
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true

if (!$IsWindows -or [System.Runtime.InteropServices.RuntimeInformation]::OSArchitecture -ne 'X64') {
    throw 'Build the Windows x64 package on a Windows x64 host.'
}
if ((& jpackage --version) -notmatch '^25(?:\.|$)') {
    throw 'JDK 25 jpackage must be on PATH.'
}

$root = Split-Path -Parent $PSScriptRoot
Push-Location -LiteralPath $root
try {
    $mavenArgs = @('-B', '-ntp', '-Pdistribution')
    if ($MavenRepository) { $mavenArgs += "-Dmaven.repo.local=$MavenRepository" }
    & mvn @mavenArgs clean package

    $target = Join-Path $root 'target'
    $inputDir = Join-Path $target 'package-input'
    $imageParent = Join-Path $target 'package-image'
    $releaseDir = Join-Path $target 'release'
    New-Item -ItemType Directory -Path @($inputDir, $imageParent, $releaseDir) | Out-Null
    Copy-Item -LiteralPath (Join-Path $target 'RiverFrontier.jar') -Destination $inputDir
    Copy-Item -LiteralPath (Join-Path $target 'lib') -Destination $inputDir -Recurse

    & jpackage --type app-image --name RiverFrontier --app-version $Version `
        --input $inputDir --dest $imageParent --main-jar RiverFrontier.jar --main-class com.chess.Main `
        --description 'River Frontier - Chinese Chess' --icon (Join-Path $PSScriptRoot 'RiverFrontier.ico')
    $image = Join-Path $imageParent 'RiverFrontier'
    if (!(Test-Path -LiteralPath (Join-Path $image 'RiverFrontier.exe')) -or
        !(Test-Path -LiteralPath (Join-Path $image 'runtime/release'))) {
        throw 'The Windows launcher or bundled Java runtime is missing.'
    }

    $zipName = 'RiverFrontier-Windows-x64-Portable.zip'
    [System.IO.Compression.ZipFile]::CreateFromDirectory(
        $image, (Join-Path $releaseDir $zipName), [System.IO.Compression.CompressionLevel]::Optimal, $true)
    $assets = @($zipName)

    if (!$PortableOnly) {
        $installerName = 'RiverFrontier-Windows-x64-Setup.exe'
        & jpackage --type exe --name RiverFrontier --app-version $Version --app-image $image --dest $releaseDir `
            --win-per-user-install --win-menu --win-menu-group RiverFrontier --win-shortcut `
            --win-upgrade-uuid '2042d3a5-34dc-4c43-ac81-40af7606c921'
        Rename-Item -LiteralPath (Join-Path $releaseDir "RiverFrontier-$Version.exe") -NewName $installerName
        $assets += $installerName
    }

    $assets | ForEach-Object {
        $hash = (Get-FileHash -LiteralPath (Join-Path $releaseDir $_) -Algorithm SHA256).Hash.ToLowerInvariant()
        "$hash  $_"
    } | Set-Content -LiteralPath (Join-Path $releaseDir 'SHA256SUMS.txt') -Encoding ascii
    Get-ChildItem -LiteralPath $releaseDir | Select-Object Name, Length
} finally {
    Pop-Location
}

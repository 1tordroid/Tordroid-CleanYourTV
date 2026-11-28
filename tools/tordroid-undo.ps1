# Tordroid-CleanYourTV: undo tools\tordroid-setup.ps1 (Windows).
# Tordroid - https://tordroid.com | GitHub: https://github.com/1tordroid | CleanYourTV by Gathin, MIT licence.
#
# With a state file (written next to the setup script as tordroid-state-<tv address>-<date>.txt): puts back exactly
# what that run changed - re-enables the packages it disabled, disables again what it enabled, and restores the
# app-ops, the standby bucket, the Home app and the accessibility list to their values before.
# With -All (no state file needed): re-enables every package in the debloat list, sets Google TV's launcher and
# voice app back to their normal background rules, and takes the Home button helper off the accessibility list.
# It never uninstalls anything.
#
# Usage: powershell -ExecutionPolicy Bypass -File tools\tordroid-undo.ps1 [-StateFile <file>] [-TvIp <tv ip>] [-DryRun]
#        powershell -ExecutionPolicy Bypass -File tools\tordroid-undo.ps1 -All -TvIp <tv ip> [-DryRun]
#   Without -StateFile and -All it uses the newest tordroid-state-*.txt next to this script.
param(
    [string]$StateFile = '',
    [string]$TvIp = '',
    [int]$Port = 5555,
    [switch]$All,
    [switch]$DryRun,
    [string]$List = ''
)
$ErrorActionPreference = 'Stop'
$GoogleTv = 'com.google.android.apps.tv.launcherx'
$Voice = 'com.google.android.katniss'
if (-not $List) { $List = Join-Path (Split-Path -Parent $PSScriptRoot) 'examples\xiaomi-tv-a-pro-2026\debloat-tordroid.txt' }

function Stop-Undo([string]$Message) { Write-Host ''; Write-Host "STOPPED: $Message" -ForegroundColor Red; exit 1 }
function Write-Ok([string]$Text) { Write-Host "   OK      $Text" -ForegroundColor Green }
function Write-Skip([string]$Text) { Write-Host "   SKIPPED $Text" -ForegroundColor Yellow }

if (-not (Get-Command adb -ErrorAction SilentlyContinue)) { Stop-Undo 'adb was not found. Install Google''s SDK Platform-Tools and add it to PATH.' }

$entries = @()
if (-not $All) {
    if (-not $StateFile) {
        $newest = Get-ChildItem -Path $PSScriptRoot -Filter 'tordroid-state-*.txt' -ErrorAction SilentlyContinue |
            Sort-Object LastWriteTime -Descending | Select-Object -First 1
        if (-not $newest) { Stop-Undo 'no state file found next to this script. Pass -StateFile <file>, or -All to undo everything in the list.' }
        $StateFile = $newest.FullName
    }
    if (-not (Test-Path $StateFile)) { Stop-Undo "$StateFile does not exist." }
    Write-Host "Undo list: $StateFile"
    foreach ($line in Get-Content $StateFile) {
        if ($line -match '^\s*#' -or $line -notmatch '=') { continue }
        $i = $line.IndexOf('=')
        $entries += , @($line.Substring(0, $i), $line.Substring($i + 1))
    }
    if (-not $TvIp) { $TvIp = ($entries | Where-Object { $_[0] -eq 'serial' } | Select-Object -First 1)[1] }
}
if (-not $TvIp) { $TvIp = (Read-Host 'The TV''s IP address').Trim() }
$Serial = if ($TvIp -match ':\d+$') { $TvIp } else { "${TvIp}:$Port" }

function Invoke-Tv([string]$Command) { return ((& adb -s $Serial shell $Command 2>&1 | Out-String).Trim()) }
function Set-Tv([string]$Command, [string]$Says) {
    if ($DryRun) { Write-Host "   would run: adb shell $Command"; return }
    $out = Invoke-Tv $Command
    if ($out -match 'Exception|Error|Unknown|not found') { Write-Host "   CHECK   $Says - the TV answered: $out" -ForegroundColor Yellow }
    else { Write-Ok $Says }
}

& adb connect $Serial | Out-Host
Write-Host '   The TV may show "Allow debugging?". Choose Allow.'
$state = ''
for ($n = 0; $n -lt 30; $n++) {
    $state = (& adb -s $Serial get-state 2>&1 | Out-String).Trim()
    if ($state -eq 'device') { break }
    Start-Sleep -Seconds 2
}
if ($state -ne 'device') { Stop-Undo "the TV did not accept the connection ($state)." }

$bucketNames = @{ '10' = 'active'; '20' = 'working_set'; '30' = 'frequent'; '40' = 'rare'; '45' = 'restricted' }

if ($All) {
    Write-Host ''; Write-Host '== Re-enabling every package in the list' -ForegroundColor Cyan
    $packages = Get-Content $List | ForEach-Object { ($_ -replace '#.*$', '').Trim() } | Where-Object { $_ }
    foreach ($p in $packages) {
        if ((Invoke-Tv "pm path $p") -notmatch 'package:') { Write-Skip "$p is not on this TV"; continue }
        Set-Tv "pm enable $p" "$p enabled"
    }
    Write-Host ''; Write-Host '== Normal background rules for Google TV''s launcher and voice app' -ForegroundColor Cyan
    foreach ($p in $GoogleTv, $Voice) {
        if ((Invoke-Tv "pm path $p") -notmatch 'package:') { Write-Skip "$p is not on this TV"; continue }
        Set-Tv "cmd appops set $p RUN_ANY_IN_BACKGROUND default" "$p RUN_ANY_IN_BACKGROUND default"
        if ($p -eq $GoogleTv) {
            Set-Tv "cmd appops set $p RUN_IN_BACKGROUND default" "$p RUN_IN_BACKGROUND default"
            Set-Tv "am set-standby-bucket $p active" "$p standby bucket active"
        }
    }
    Set-Tv 'cmd appops write-settings' 'app-ops saved'
    Write-Host ''; Write-Host '== Home button helper off' -ForegroundColor Cyan
    $now = Invoke-Tv 'settings get secure enabled_accessibility_services'
    $left = @($now -split ':' | Where-Object { $_ -and $_ -ne 'null' -and $_ -notmatch 'HomeRedirectService' }) -join ':'
    if ($left -ne $now) {
        if ($left) { Set-Tv "settings put secure enabled_accessibility_services $left" 'helper taken off the list' }
        else { Set-Tv "settings put secure enabled_accessibility_services ''" 'helper taken off the list' }
    } else { Write-Skip 'the helper was not on' }
} else {
    Write-Host ''; Write-Host '== Putting back what the setup changed' -ForegroundColor Cyan
    $appopsChanged = $false
    [array]::Reverse($entries)
    foreach ($e in $entries) {
        $key = $e[0]; $value = $e[1]
        if ($key -eq 'disabled') { Set-Tv "pm enable $value" "$value enabled again" }
        elseif ($key -eq 'enabled') { Set-Tv "pm disable-user --user 0 $value" "$value disabled again, as it was" }
        elseif ($key -match '^appop (\S+) (\S+)$') { Set-Tv "cmd appops set $($Matches[1]) $($Matches[2]) $value" "$($Matches[1]) $($Matches[2]) back to $value"; $appopsChanged = $true }
        elseif ($key -match '^bucket (\S+)$') {
            if ($bucketNames.ContainsKey($value)) { Set-Tv "am set-standby-bucket $($Matches[1]) $($bucketNames[$value])" "$($Matches[1]) standby bucket back to $($bucketNames[$value])" }
            else { Write-Skip "$($Matches[1]) standby bucket was $value, which cannot be set back by hand; Android manages it" }
        }
        elseif ($key -eq 'home_before') {
            if ($value -match '^[A-Za-z0-9_.]+/[A-Za-z0-9_.$]+$' -and $value -notmatch 'ResolverActivity') {
                Set-Tv "cmd package set-home-activity --user 0 $value" "Home back to $value"
            } else { Write-Skip "Home before was '$value'; left as it is" }
        }
        elseif ($key -eq 'accessibility_services') {
            if (-not $value -or $value -eq 'null') { Set-Tv "settings put secure enabled_accessibility_services ''" 'accessibility list back to empty' }
            else { Set-Tv "settings put secure enabled_accessibility_services $value" 'accessibility list back as it was' }
        }
        elseif ($key -eq 'accessibility_enabled' -and $value -match '^[01]$') { Set-Tv "settings put secure accessibility_enabled $value" "accessibility_enabled back to $value" }
    }
    if ($appopsChanged) { Set-Tv 'cmd appops write-settings' 'app-ops saved' }
}
Write-Host ''
if ($DryRun) { Write-Host 'Dry run finished: nothing on the TV was changed.' -ForegroundColor Cyan }
else { Write-Host 'Undo finished. Restart the TV once, then switch debugging off in Developer options.' -ForegroundColor Green }

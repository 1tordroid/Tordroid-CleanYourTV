# Tordroid-CleanYourTV: the whole TV setup for Windows, over ADB, with a saved undo.
# Tordroid - https://tordroid.com | GitHub: https://github.com/1tordroid | CleanYourTV by Gathin, MIT licence.
#
# Does what was tested on a Xiaomi TV X Pro 43 (2025) (MiTV-MZTU0, Google TV 14) on 28 Nov 2026, one step at a time, and checks each:
#   1. Debloat, on a MiTV-MZTU0 or with -List: disables (pm disable-user, never uninstall) every package of
#      examples\xiaomi-tv-a-pro-2026\debloat-tordroid.txt that the TV has and that is still enabled. The setup
#      wizard is skipped when it owns the saved Wi-Fi network (disabling it would take the TV off Wi-Fi).
#      On any other model that list is not used: the script names the lists in examples\ that mention the model, and
#      tools\disable.ps1 applies one with its own checks.
#   2. Google TV's launcher (launcherx), if present: enabled (YouTube button) and kept from running in the background.
#   3. Xiaomi quick settings (com.xiaomi.tvqs.overseas.y24), if present: enabled (Settings button).
#   4. Google's voice app (com.google.android.katniss), if present: stays enabled, kept from running in the background.
#   5. Tordroid CleanYourTV (com.tordroid.cleanyourtv; com.gathin.tvhome before 3.6.0-tordroid.6), if installed: set as Home.
#   6. Its Home button helper, if this version of the app has it: switched on; the launcher's key-filtering helpers
#      (InputKeyService, HomeKeyService) switched off, because they stop a held volume key from repeating (#3360).
# Every package it disables and every setting it changes goes, with the value before, into a state file next to this
# script (tordroid-state-<tv address>-<date>.txt). tools\tordroid-undo.ps1 reads it and puts exactly those back.
#
# Needs: adb (Google's SDK Platform-Tools) on PATH, and Network or Wireless debugging on in the TV's Developer options.
# Usage: powershell -ExecutionPolicy Bypass -File tools\tordroid-setup.ps1 [-TvIp 192.168.1.50] [-Port 5555] [-DryRun]
#        [-List <debloat list>]
#   -DryRun  connects and reads the TV, then prints every command instead of running it. Nothing on the TV changes
#            and no state file is written.
param(
    [string]$TvIp = '',
    [int]$Port = 5555,
    [switch]$DryRun,
    [string]$List = ''
)
$ErrorActionPreference = 'Stop'

# The ready-made APK is com.tordroid.cleanyourtv from 3.6.0-tordroid.6 on; older ones (and CleanYourTV itself) are
# com.gathin.tvhome. The one on the TV is picked after connecting. The classes stay in com.gathin.tvhome either way,
# so components are always spelled in full.
$Launcher = 'com.tordroid.cleanyourtv'
$OldLauncher = 'com.gathin.tvhome'
$Cls = 'com.gathin.tvhome'
$KeyHelpers = @(foreach ($p in $Launcher, $OldLauncher) { foreach ($s in 'InputKeyService', 'HomeKeyService') { "$p/$Cls.$s"; "$p/.$s" } })
$GoogleTv = 'com.google.android.apps.tv.launcherx'
$XiaomiQs = 'com.xiaomi.tvqs.overseas.y24'
$Voice = 'com.google.android.katniss'
$Wizard = 'com.google.android.tungsten.setupwraith'
$Examples = Join-Path (Split-Path -Parent $PSScriptRoot) 'examples'
$TestedModel = 'MiTV-MZTU0'
$TestedList = Join-Path $Examples 'xiaomi-tv-a-pro-2026\debloat-tordroid.txt'

function Stop-Setup([string]$Message) {
    Write-Host ''
    Write-Host "STOPPED: $Message" -ForegroundColor Red
    if ($script:StateFile -and (Test-Path $script:StateFile)) {
        Write-Host "What was changed so far is in $script:StateFile; tools\tordroid-undo.ps1 -StateFile <that file> puts it back."
    } else {
        Write-Host 'Nothing on the TV was changed after this point.'
    }
    exit 1
}
function Write-Step([string]$Text) { Write-Host ''; Write-Host "== $Text" -ForegroundColor Cyan }
function Write-Ok([string]$Text) { Write-Host "   OK      $Text" -ForegroundColor Green }
function Write-Failed([string]$Text) { Write-Host "   FAILED  $Text" -ForegroundColor Red; $script:Failed++ }
function Write-Skip([string]$Text) { Write-Host "   SKIPPED $Text" -ForegroundColor Yellow }

if (-not (Get-Command adb -ErrorAction SilentlyContinue)) {
    Stop-Setup 'adb was not found. Install Google''s SDK Platform-Tools and add its folder to PATH, then run this again.'
}
$needed = if ($List) { $List } else { $TestedList }
if (-not (Test-Path $needed)) { Stop-Setup "the debloat list $needed is missing." }
if (-not $TvIp) { $TvIp = (Read-Host 'The TV''s IP address (Settings > Network & Internet, for example 192.168.1.50)').Trim() }
if ($TvIp -notmatch '^[0-9A-Za-z.\-:\[\]]+$') { Stop-Setup "'$TvIp' does not look like an IP address." }
$Serial = if ($TvIp -match ':\d+$') { $TvIp } else { "${TvIp}:$Port" }

function Invoke-Tv([string]$Command) { return ((& adb -s $Serial shell $Command 2>&1 | Out-String).Trim()) }
function Set-Tv([string]$Command) {
    if ($DryRun) { Write-Host "   would run: adb shell $Command"; return '' }
    return Invoke-Tv $Command
}
function Test-Package([string]$P) { return (Invoke-Tv "pm path $P") -match 'package:' }
function Test-Disabled([string]$P) { return ((Invoke-Tv "pm list packages -d $P") -split "`r?`n") -contains "package:$P" }
function Get-AppOp([string]$P, [string]$Op) {
    if ((Invoke-Tv "cmd appops get $P $Op") -match "${Op}: ([a-z_]+)") { return $Matches[1] }
    return 'default'
}
# One line in the state file, written as it happens, so an interrupted run can still be undone.
function Save-State([string]$Key, [string]$Value) {
    if ($DryRun) { return }
    Add-Content -Path $script:StateFile -Value "$Key=$Value" -Encoding utf8
}

Write-Step "Connecting to $Serial"
& adb connect $Serial | Out-Host
Write-Host '   The TV may show "Allow debugging?". Select "Always allow from this computer" and choose Allow.'
$state = ''
for ($i = 0; $i -lt 30; $i++) {
    $state = (& adb -s $Serial get-state 2>&1 | Out-String).Trim()
    if ($state -eq 'device') { break }
    if ($i % 5 -eq 0) { Write-Host "   waiting for the TV ($state)..." }
    Start-Sleep -Seconds 2
}
if ($state -ne 'device') { Stop-Setup "the TV did not accept the connection ($state). Check the address, that debugging is on, and answer the prompt on the TV." }
Write-Ok 'connected'
$model = Invoke-Tv 'getprop ro.product.model'
Write-Host ("   model: {0}, Android {1}, build {2}" -f $model,
    (Invoke-Tv 'getprop ro.build.version.release'), (Invoke-Tv 'getprop ro.build.display.id'))
if (-not (Test-Package $Launcher) -and (Test-Package $OldLauncher)) { $Launcher = $OldLauncher }
$Helper = "$Launcher/$Cls.HomeRedirectService"

$script:Failed = 0
$script:StateFile = ''
if (-not $DryRun) {
    $safe = ($Serial -replace '[^0-9A-Za-z.\-]', '_')
    $script:StateFile = Join-Path $PSScriptRoot ("tordroid-state-{0}-{1}.txt" -f $safe, (Get-Date -Format 'yyyyMMdd-HHmmss'))
    Set-Content -Path $script:StateFile -Value "# Tordroid-CleanYourTV state before setup, read by the undo script." -Encoding utf8
    Save-State 'serial' $Serial
    Save-State 'time' (Get-Date).ToString('s')
    Write-Ok "undo list: $script:StateFile"
}
# Recorded for reference, not changed by this script.
Save-State 'note_home_role_before' (Invoke-Tv 'cmd role get-role-holders android.app.role.HOME')
Save-State 'note_assistant_role_before' (Invoke-Tv 'cmd role get-role-holders android.app.role.ASSISTANT')

Write-Step '1. Debloat (disable, never uninstall)'
$wifiOwner = Invoke-Tv "dumpsys wifi | grep -o 'cname=[^ ]*' | sort -u"
if (-not $List -and $model -eq $TestedModel) { $List = $TestedList }
if (-not $List) {
    $named = if ($model) { $model } else { 'unknown' }
    Write-Skip "the tested list is for $TestedModel, and this TV is $named"
    $found = @()
    if ($model) {
        $word = '(?<!\w)' + [regex]::Escape($model) + '(?!\w)'
        $found = @(Get-ChildItem -Path (Join-Path $Examples '*\tv.json'), (Join-Path $Examples '*\debloat.txt') |
            Select-String -Pattern $word -List | ForEach-Object { Split-Path -Leaf (Split-Path -Parent $_.Path) } | Sort-Object -Unique)
    }
    if ($found.Count -gt 0) {
        Write-Host '   Lists that mention this model. Read the top of one before you use it:'
        foreach ($d in $found) { Write-Host "     powershell -ExecutionPolicy Bypass -File tools\disable.ps1 -TvHost $Serial examples\$d\debloat.txt" }
    } else {
        Write-Host '   No list names this model. Look for your TV in examples\README.md or on https://cleanyour.tv/tvs'
    }
}
$packages = @(if ($List) { Get-Content $List }) | ForEach-Object { ($_ -replace '#.*$', '').Trim() } | Where-Object { $_ }
foreach ($p in $packages) {
    if ($p -in @($GoogleTv, $XiaomiQs, $Voice, $Launcher, $OldLauncher)) { Write-Skip "$p is kept on purpose"; continue }
    if (-not (Test-Package $p)) { Write-Skip "$p is not on this TV"; continue }
    if (Test-Disabled $p) { Write-Ok "$p was already off"; continue }
    if ($p -eq $Wizard -and $wifiOwner -match 'setupwraith') {
        Write-Skip "$p owns the saved Wi-Fi network; disabling it would take the TV off Wi-Fi (forget and re-join the network first)"
        continue
    }
    Set-Tv "pm disable-user --user 0 $p" | Out-Null
    if ($DryRun) { continue }
    if (Test-Disabled $p) { Save-State 'disabled' $p; Write-Ok "$p disabled" } else { Write-Failed "$p could not be disabled" }
}

Write-Step "2. Google TV's launcher: enabled for the YouTube button, kept from running in the background"
if (-not (Test-Package $GoogleTv)) { Write-Skip "$GoogleTv is not on this TV" } else {
    if (Test-Disabled $GoogleTv) { Save-State 'enabled' $GoogleTv; Set-Tv "pm enable $GoogleTv" | Out-Null }
    foreach ($op in 'RUN_ANY_IN_BACKGROUND', 'RUN_IN_BACKGROUND') {
        Save-State "appop $GoogleTv $op" (Get-AppOp $GoogleTv $op)
        Set-Tv "cmd appops set $GoogleTv $op ignore" | Out-Null
    }
    Save-State "bucket $GoogleTv" (Invoke-Tv "am get-standby-bucket $GoogleTv")
    Set-Tv "am set-standby-bucket $GoogleTv restricted" | Out-Null
    Set-Tv 'cmd appops write-settings' | Out-Null
    if (-not $DryRun) {
        if (Test-Disabled $GoogleTv) { Write-Failed 'still disabled' } else { Write-Ok 'enabled' }
        if ((Get-AppOp $GoogleTv 'RUN_ANY_IN_BACKGROUND') -eq 'ignore' -and (Get-AppOp $GoogleTv 'RUN_IN_BACKGROUND') -eq 'ignore') {
            Write-Ok 'background running blocked' } else { Write-Failed 'background app-ops not set' }
        $b = Invoke-Tv "am get-standby-bucket $GoogleTv"
        if ($b -eq '45') { Write-Ok 'standby bucket restricted' } else { Write-Skip "standby bucket reads $b (Android exempts some system apps; the app-ops are what count)" }
    }
}

Write-Step '3. Xiaomi quick settings, for the Settings button'
if (-not (Test-Package $XiaomiQs)) { Write-Skip "$XiaomiQs is not on this TV" }
elseif (-not (Test-Disabled $XiaomiQs)) { Write-Ok 'already enabled' }
else {
    Save-State 'enabled' $XiaomiQs
    Set-Tv "pm enable $XiaomiQs" | Out-Null
    if (-not $DryRun) { if (Test-Disabled $XiaomiQs) { Write-Failed 'still disabled' } else { Write-Ok 'enabled' } }
}

Write-Step "4. Google's voice app: kept, but not running in the background"
if (-not (Test-Package $Voice)) { Write-Skip "$Voice is not on this TV" } else {
    Save-State "appop $Voice RUN_ANY_IN_BACKGROUND" (Get-AppOp $Voice 'RUN_ANY_IN_BACKGROUND')
    Set-Tv "cmd appops set $Voice RUN_ANY_IN_BACKGROUND ignore" | Out-Null
    Set-Tv 'cmd appops write-settings' | Out-Null
    if (-not $DryRun) { if ((Get-AppOp $Voice 'RUN_ANY_IN_BACKGROUND') -eq 'ignore') { Write-Ok 'set' } else { Write-Failed 'app-op not set' } }
}

Write-Step '5. Tordroid CleanYourTV as Home'
if (-not (Test-Package $Launcher)) {
    Write-Skip 'Tordroid CleanYourTV is not installed yet: download it from https://cleanyourtv.tordroid.com/, then run this again'
} else {
    Save-State 'home_before' ((Invoke-Tv 'cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME') -split "`r?`n" | Select-Object -Last 1)
    $out = Set-Tv "cmd package set-home-activity --user 0 $Launcher/$Cls.MainActivity"
    if (-not $DryRun) { if ($out -match 'Success') { Write-Ok 'set as Home' } else { Write-Failed "the TV answered: $out" } }
    # Auto edition only (it asks for REQUEST_INSTALL_PACKAGES): let it install its own updates, and make it its own
    # installer of record, so Android 12+ installs even the first update without a prompt.
    if ((Invoke-Tv "dumpsys package $Launcher | grep -c 'android.permission.REQUEST_INSTALL_PACKAGES'") -match '^[1-9]') {
        $null = Set-Tv "appops set $Launcher REQUEST_INSTALL_PACKAGES allow"
        $null = Set-Tv "pm set-installer $Launcher $Launcher"
        if (-not $DryRun) { Write-Ok 'Auto edition: installs its own updates' }
    }
}

Write-Step '6. The Home button helper on, key filters off'
$before = Invoke-Tv 'settings get secure enabled_accessibility_services'
$hasHelper = (Test-Package $Launcher) -and ((Invoke-Tv "dumpsys package $Launcher | grep -c HomeRedirectService") -match '^[1-9]')
$keep = @()
if ($before -and $before -ne 'null') { $keep = @($before -split ':' | Where-Object { $_ -and ($KeyHelpers -notcontains $_) -and ($_ -notmatch 'HomeRedirectService') }) }
$others = @($keep | Where-Object { $_ -notmatch '^(com\.gathin\.tvhome|com\.tordroid\.cleanyourtv)/' })
if ($others.Count -gt 0) {
    Write-Host "   These other accessibility services stay on: $($others -join ', ')"
    Write-Host '   If one is a button mapper, switch it off yourself: any key filter stops held volume from repeating (#3360).'
}
if (-not $hasHelper) { Write-Skip 'this version of the app has no Home button helper; get Tordroid CleanYourTV from https://cleanyourtv.tordroid.com/' }
$wanted = @($keep); if ($hasHelper) { $wanted += $Helper }
$list = $wanted -join ':'
if ($list -ne $before) {
    Save-State 'accessibility_services' $before
    Save-State 'accessibility_enabled' (Invoke-Tv 'settings get secure accessibility_enabled')
    if ($list) { Set-Tv "settings put secure enabled_accessibility_services $list" | Out-Null; Set-Tv 'settings put secure accessibility_enabled 1' | Out-Null }
    else { Set-Tv "settings put secure enabled_accessibility_services ''" | Out-Null }
}
if (-not $DryRun) {
    $now = Invoke-Tv 'settings get secure enabled_accessibility_services'
    if ($hasHelper) { if ($now -match 'HomeRedirectService') { Write-Ok 'Home button helper on' } else { Write-Failed 'helper not in the list' } }
    if (@($now -split ':' | Where-Object { $KeyHelpers -contains $_ }).Count -eq 0) { Write-Ok 'no CleanYourTV key filter on' } else { Write-Failed 'a key helper is still on' }
}

Write-Host ''
if ($DryRun) { Write-Host 'Dry run finished: nothing on the TV was changed, no file was written.' -ForegroundColor Cyan; exit 0 }
Write-Host "Undo list: $script:StateFile"
Write-Host "Undo: powershell -ExecutionPolicy Bypass -File tools\tordroid-undo.ps1 -StateFile `"$script:StateFile`""
if ($script:Failed -gt 0) { Write-Host "Finished with $script:Failed failed check(s)." -ForegroundColor Red; exit 1 }
Write-Host 'Done. Check with the real remote: Home, the YouTube button, the Settings button, and hold Volume +.' -ForegroundColor Green
Write-Host 'Then switch debugging off again in the TV''s Developer options.'

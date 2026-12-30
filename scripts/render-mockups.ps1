# Renders the mock-up images and the film from docs/design/mockups/render.html, with Chrome and ffmpeg.
param([string[]]$Stills = @('logo', 'affiche', 'home', 'fiche', 'editeur', 'corps', 'recherche', 'cadeaux', 'reglages'), [switch]$Film, [int]$Fps = 30, [int]$Parts = 5, [int]$Part = -1, [string]$Frames)
$ErrorActionPreference = 'Stop'
$dir = Join-Path $PSScriptRoot '..\docs\design\mockups' | Resolve-Path
$tmp = Join-Path ([IO.Path]::GetTempPath()) "trombine-$PID"
New-Item -ItemType Directory $tmp | Out-Null
$port = 9334 + $Part
$page = ([Uri](Join-Path $dir 'render.html')).AbsoluteUri
$chrome = Start-Process 'C:\Program Files\Google\Chrome\Application\chrome.exe' -PassThru -WindowStyle Hidden -ArgumentList '--headless=new', "--remote-debugging-port=$port", "--user-data-dir=$tmp\profile", '--hide-scrollbars', '--no-first-run', $page
$ws = [Net.WebSockets.ClientWebSocket]::new(); $none = [Threading.CancellationToken]::None; $script:n = 0
function Invoke-Cdp($method, $params = @{}) {
    $id = ++$script:n
    $bytes = [Text.Encoding]::UTF8.GetBytes((@{ id = $id; method = $method; params = $params } | ConvertTo-Json -Depth 6 -Compress))
    $ws.SendAsync([ArraySegment[byte]]::new($bytes), 'Text', $true, $none).Wait()
    $buf = [byte[]]::new(1MB)
    while ($true) {
        $ms = [IO.MemoryStream]::new()
        do { $r = $ws.ReceiveAsync([ArraySegment[byte]]::new($buf), $none).Result; $ms.Write($buf, 0, $r.Count) } until ($r.EndOfMessage)
        $m = [Text.Encoding]::UTF8.GetString($ms.ToArray()) | ConvertFrom-Json
        if ($m.id -eq $id) { if ($m.error) { throw $m.error.message }; return $m.result }
    }
}
function Invoke-Js($js) {
    $r = Invoke-Cdp 'Runtime.evaluate' @{ expression = $js; returnByValue = $true; awaitPromise = $true }
    if ($r.exceptionDetails) { throw ($r.exceptionDetails | ConvertTo-Json -Depth 5) }
    $r.result.value
}
function Save-Shot($file, $w, $h, $format) {
    $p = @{ format = $format; clip = @{ x = 0; y = 0; width = $w; height = $h; scale = 1 } }
    if ($format -eq 'jpeg') { $p.quality = 95 }
    [IO.File]::WriteAllBytes($file, [Convert]::FromBase64String((Invoke-Cdp 'Page.captureScreenshot' $p).data))
}
try {
    $target = $null
    foreach ($i in 1..40) { try { $target = Invoke-RestMethod "http://127.0.0.1:$port/json" | ForEach-Object { $_ } | Where-Object { $_.type -eq 'page' -and $_.url -eq $page }; if ($target) { break } } catch {}; Start-Sleep -Milliseconds 250 }
    $ws.ConnectAsync($target.webSocketDebuggerUrl, $none).Wait()
    Invoke-Cdp 'Emulation.setDeviceMetricsOverride' @{ width = 1300; height = 1920; deviceScaleFactor = 1; mobile = $false } | Out-Null
    Invoke-Cdp 'Emulation.setDefaultBackgroundColorOverride' @{ color = @{ r = 0; g = 0; b = 0; a = 0 } } | Out-Null
    foreach ($i in 1..80) { if (Invoke-Js "document.readyState==='complete'&&typeof show==='function'") { break }; Start-Sleep -Milliseconds 100 }
    Invoke-Js "document.body.style.background='transparent';show('home');Promise.all(['500 16px Figtree','600 16px Figtree','700 16px Figtree','600 20px Fredoka','700 20px Fredoka'].map(f=>document.fonts.load(f))).then(()=>1)" | Out-Null
    if ($Part -ge 0) {
        # Worker: one contiguous share of the film
        $total = [int]((Invoke-Js 'seek(0)') * $Fps)
        for ($i = [int][Math]::Floor($total * $Part / $Parts); $i -lt [int][Math]::Floor($total * ($Part + 1) / $Parts); $i++) {
            Invoke-Js ('seek({0})' -f ($i / $Fps).ToString([Globalization.CultureInfo]::InvariantCulture)) | Out-Null
            Save-Shot (Join-Path $Frames ('f{0:d4}.jpg' -f $i)) 1080 1920 'jpeg'
        }
        return
    }
    $workers = if ($Film) { 0..($Parts - 1) | ForEach-Object { Start-Process pwsh -PassThru -NoNewWindow -ArgumentList '-NoProfile', '-File', "`"$PSCommandPath`"", '-Part', $_, '-Parts', $Parts, '-Fps', $Fps, '-Frames', "`"$tmp`"" } }
    foreach ($s in $Stills) { $wh = Invoke-Js "show('$s')"; Save-Shot (Join-Path $dir "$s.png") $wh[0] $wh[1] 'png' }
    [IO.File]::WriteAllText((Join-Path $dir 'logo.svg'), (Invoke-Js 'logo()') + "`n")
    if ($Film) {
        $total = [int]((Invoke-Js 'seek(0)') * $Fps)
        $workers | Wait-Process
        if ((Get-ChildItem $tmp -Filter 'f*.jpg').Count -ne $total) { throw 'Some film frames are missing' }
        & ffmpeg -y -loglevel error -framerate $Fps -i "$tmp\f%04d.jpg" -c:v libx264 -crf 20 -preset medium -pix_fmt yuv420p -movflags +faststart (Join-Path $dir 'film.mp4')
        & ffmpeg -y -loglevel error -ss 2.9 -i (Join-Path $dir 'film.mp4') -frames:v 1 -q:v 3 (Join-Path $dir 'film-poster.jpg')
    }
}
finally { $ws.Dispose(); Stop-Process -Id $chrome.Id -ErrorAction SilentlyContinue; Start-Sleep 1; Remove-Item $tmp -Recurse -Force -ErrorAction SilentlyContinue }

# 本地后端服务管理脚本
# 用法：
#   .\backend.ps1 start          启动后端（若已运行则直接提示）
#   .\backend.ps1 stop           停止后端
#   .\backend.ps1 restart        重启后端（不重新编译）
#   .\backend.ps1 restart -Build 重新编译并重启
#   .\backend.ps1 status         查看运行状态
#   .\backend.ps1 build          仅编译打包

[CmdletBinding()]
param(
    [Parameter(Position = 0)]
    [ValidateSet('start', 'stop', 'restart', 'status', 'build')]
    [string]$Action = 'status',

    [switch]$Build
)

$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$serverDir = Join-Path $repoRoot 'yudao-server'
$jarFile = Join-Path $serverDir 'target\yudao-server.jar'
$logDir = Join-Path $repoRoot 'logs'
$outLog = Join-Path $logDir 'yudao-server.out.log'
$errLog = Join-Path $logDir 'yudao-server.err.log'
$pidFile = Join-Path $logDir 'yudao-server.pid'
$springProfile = if ($env:OME_SPRING_PROFILE) { $env:OME_SPRING_PROFILE } else { 'local' }
$port = if ($env:OME_SERVER_PORT) { [int]$env:OME_SERVER_PORT } else { 48080 }

$javaHome = if ($env:OME_JAVA_HOME) { $env:OME_JAVA_HOME } else { 'D:\YuanDianOme\tools\jdk-21' }
$mavenHome = if ($env:OME_MAVEN_HOME) { $env:OME_MAVEN_HOME } else { 'D:\YuanDianOme\tools\maven' }
$javaExe = Join-Path $javaHome 'bin\java.exe'
$mvnCmd = Join-Path $mavenHome 'bin\mvn.cmd'

function Get-ListeningProcessId {
    $conn = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue |
        Sort-Object OwningProcess -Unique |
        Select-Object -First 1
    if ($conn) { return [int]$conn.OwningProcess }
    return $null
}

function Test-PortListening {
    $conn = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
    return [bool]$conn
}

function Invoke-Build {
    if (-not (Test-Path $mvnCmd)) {
        throw "未找到 Maven：$mvnCmd，可通过环境变量 OME_MAVEN_HOME 指定"
    }
    $oldJavaHome = $env:JAVA_HOME
    $oldPath = $env:Path
    try {
        $env:JAVA_HOME = $javaHome
        $env:Path = "$javaHome\bin;$mavenHome\bin;$oldPath"
        Write-Host '开始编译打包 yudao-server（跳过测试）...'
        Push-Location $repoRoot
        try {
            & $mvnCmd -pl yudao-server -am package '-Dmaven.test.skip=true' '-q'
            if ($LASTEXITCODE -ne 0) {
                throw "编译失败，mvn 退出码 $LASTEXITCODE"
            }
        } finally {
            Pop-Location
        }
        Write-Host '编译完成。'
    } finally {
        $env:JAVA_HOME = $oldJavaHome
        $env:Path = $oldPath
    }
}

function Start-Backend {
    $existingPid = Get-ListeningProcessId
    if ($existingPid) {
        Write-Host "后端已在运行：端口 $port，PID $existingPid"
        return
    }
    if (-not (Test-Path $javaExe)) {
        throw "未找到 Java：$javaExe，可通过环境变量 OME_JAVA_HOME 指定"
    }
    if (-not (Test-Path $jarFile)) {
        throw "未找到后端包：$jarFile。请先执行：.\backend.ps1 build"
    }
    New-Item -ItemType Directory -Force -Path $logDir | Out-Null

    Write-Host "启动后端（profile=$springProfile，端口=$port）..."
    $javaArgs = @('-jar', $jarFile, "--spring.profiles.active=$springProfile", "--server.port=$port")
    $process = Start-Process -FilePath $javaExe -ArgumentList $javaArgs -WorkingDirectory $serverDir `
        -WindowStyle Hidden -RedirectStandardOutput $outLog -RedirectStandardError $errLog -PassThru
    Set-Content -Path $pidFile -Value $process.Id -Encoding ASCII

    $ready = $false
    $exited = $false
    $deadline = (Get-Date).AddSeconds(90)
    while ((Get-Date) -lt $deadline) {
        Start-Sleep -Milliseconds 800
        if (-not (Get-Process -Id $process.Id -ErrorAction SilentlyContinue)) {
            $exited = $true
            break
        }
        try {
            $resp = Invoke-WebRequest -Uri "http://127.0.0.1:$port/ome-admin/index.html" -UseBasicParsing -TimeoutSec 3
            if ($resp.StatusCode -eq 200) {
                $ready = $true
                break
            }
        } catch {
            # 尚未就绪，继续等待
        }
    }

    if ($ready) {
        $listenPid = Get-ListeningProcessId
        Write-Host "后端已启动，PID=$($listenPid)，地址：http://127.0.0.1:$port"
        Write-Host "日志：$outLog"
        Write-Host "      $errLog"
        return
    }

    Write-Host '后端启动失败或超时。'
    if (Test-Path $errLog) {
        Write-Host '--- 错误日志（末尾 30 行）---'
        Get-Content $errLog -Tail 30
    }
    if (Test-Path $outLog) {
        Write-Host '--- 输出日志（末尾 30 行）---'
        Get-Content $outLog -Tail 30
    }
    throw '后端未能正常启动'
}

function Stop-Backend {
    $pids = @()
    $connPids = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue |
        Select-Object -ExpandProperty OwningProcess -Unique
    if ($connPids) { $pids += $connPids }
    if (Test-Path $pidFile) {
        $filePid = (Get-Content $pidFile -ErrorAction SilentlyContinue | Select-Object -First 1)
        if ($filePid -and ($filePid -match '^\d+$') -and ($pids -notcontains [int]$filePid)) {
            $pids += [int]$filePid
        }
    }
    $stopped = $false
    foreach ($procId in ($pids | Sort-Object -Unique)) {
        $proc = Get-Process -Id $procId -ErrorAction SilentlyContinue
        if ($proc) {
            if ($proc.ProcessName -ne 'java') {
                Write-Host "跳过非 Java 进程 PID=$procId（$($proc.ProcessName)）"
                continue
            }
            Stop-Process -Id $procId -Force
            Write-Host "已停止进程 PID=$procId"
            $stopped = $true
        }
    }
    if (-not $stopped) {
        Write-Host "端口 $port 当前没有运行中的后端进程。"
    } else {
        for ($i = 0; $i -lt 15; $i++) {
            Start-Sleep -Milliseconds 400
            if (-not (Test-PortListening)) { break }
        }
    }
    Remove-Item -Path $pidFile -ErrorAction SilentlyContinue
}

function Show-Status {
    $procId = Get-ListeningProcessId
    if ($procId) {
        $proc = Get-Process -Id $procId -ErrorAction SilentlyContinue
        $startTime = if ($proc) { $proc.StartTime.ToString('yyyy-MM-dd HH:mm:ss') } else { '未知' }
        Write-Host "后端运行中：端口 $port，PID $procId，启动时间 $startTime"
        Write-Host "日志：$outLog"
        Write-Host "      $errLog"
    } else {
        Write-Host "后端未运行（端口 $port 空闲）。"
    }
}

switch ($Action) {
    'start' {
        Start-Backend
    }
    'stop' {
        Stop-Backend
    }
    'restart' {
        Stop-Backend
        if ($Build) { Invoke-Build }
        Start-Backend
    }
    'build' {
        Invoke-Build
    }
    'status' {
        Show-Status
    }
}

# 导入本机联调打桩数据。SQL 本身位于 sql/local/，不会进入代码库。
$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$sqlFile = Join-Path $repoRoot 'sql\local\ome-local-test.sql'

if (-not (Test-Path $sqlFile)) {
    throw "未找到本地打桩文件：$sqlFile。请先在 sql/local/ 放置 ome-local-test.sql。"
}

$mysqlCmd = Get-Command mysql -ErrorAction SilentlyContinue
$mysqlExe = $null
if ($mysqlCmd) {
    $mysqlExe = $mysqlCmd.Source
} elseif (Test-Path 'D:\YuanDianOme\tools\mysql\bin\mysql.exe') {
    $mysqlExe = 'D:\YuanDianOme\tools\mysql\bin\mysql.exe'
} else {
    throw "未找到 mysql 客户端。请先安装 MySQL 客户端，或手动导入 $sqlFile。"
}

$hostName = if ($env:OME_MYSQL_HOST) { $env:OME_MYSQL_HOST } else { '127.0.0.1' }
$port = if ($env:OME_MYSQL_PORT) { $env:OME_MYSQL_PORT } else { '3306' }
$user = if ($env:OME_MYSQL_USER) { $env:OME_MYSQL_USER } else { 'root' }
$database = if ($env:OME_MYSQL_DATABASE) { $env:OME_MYSQL_DATABASE } else { 'ruoyi-vue-pro' }
$password = if ($env:OME_MYSQL_PASSWORD) { $env:OME_MYSQL_PASSWORD } else { '123456' }

Write-Host "正在导入本地打桩数据到 ${hostName}:${port}/${database}"
# 使用 mysql source，避免 Windows PowerShell 管道把 UTF-8 中文转成问号
$sourcePath = ($sqlFile -replace '\\', '/')
& $mysqlExe --host=$hostName --port=$port --user=$user --password=$password --protocol=tcp --default-character-set=utf8mb4 $database --execute="source $sourcePath"
if ($LASTEXITCODE -ne 0) {
    throw "导入失败，mysql 退出码 $LASTEXITCODE"
}
Write-Host '本地打桩数据已导入。主联调账号 19900001001 / admin123'

@echo off
setlocal enabledelayedexpansion

echo ============================================
echo   JTech TaskList - Iniciando ambiente Docker
echo ============================================
echo.

:: Build and start all services
echo [1/3] Construindo e iniciando servicos...
docker-compose up --build -d
if %ERRORLEVEL% neq 0 (
    echo.
    echo [ERRO] Falha ao executar docker-compose up --build.
    echo Verifique se o Docker esta instalado e em execucao.
    pause
    exit /b 1
)

echo.
echo [2/3] Aguardando servicos ficarem saudaveis...

:: Wait for PostgreSQL
set RETRIES=0
set MAX_RETRIES=30
:wait_postgres
for /f "tokens=*" %%i in ('docker inspect -f "{{.State.Health.Status}}" tasklist-postgres 2^>nul') do set "PG_STATUS=%%i"
if /i "!PG_STATUS!"=="healthy" (
    echo   PostgreSQL: OK
    goto postgres_ok
)
set /a RETRIES+=1
if !RETRIES! geq %MAX_RETRIES% (
    echo [ERRO] PostgreSQL nao ficou saudavel a tempo.
    docker-compose logs postgres
    pause
    exit /b 1
)
echo   Aguardando PostgreSQL... (!RETRIES!/%MAX_RETRIES%)
timeout /t 2 /nobreak >nul
goto wait_postgres
:postgres_ok

:: Wait for Backend
set RETRIES=0
set MAX_RETRIES=60
:wait_backend
for /f "tokens=*" %%i in ('docker inspect -f "{{.State.Health.Status}}" tasklist-backend 2^>nul') do set "BE_STATUS=%%i"
if /i "!BE_STATUS!"=="healthy" (
    echo   Backend: OK
    goto backend_ok
)
set /a RETRIES+=1
if !RETRIES! geq %MAX_RETRIES% (
    echo [ERRO] Backend nao ficou saudavel a tempo.
    docker-compose logs backend
    pause
    exit /b 1
)
echo   Aguardando Backend... (!RETRIES!/%MAX_RETRIES%)
timeout /t 3 /nobreak >nul
goto wait_backend
:backend_ok

:: Check Frontend container is running
for /f "tokens=*" %%i in ('docker inspect -f "{{.State.Status}}" tasklist-frontend 2^>nul') do set "FE_STATUS=%%i"
if /i "!FE_STATUS!"=="running" (
    echo   Frontend: OK
) else (
    echo [ERRO] Frontend nao esta em execucao.
    docker-compose logs frontend
    pause
    exit /b 1
)

echo.
echo [3/3] Todos os servicos estao saudaveis!
echo.
echo ============================================
echo   Aplicacao disponivel em: http://localhost
echo ============================================
echo.

:: Open browser
start http://localhost

echo Pressione qualquer tecla para parar os servicos...
pause >nul

docker-compose down
echo Servicos encerrados.

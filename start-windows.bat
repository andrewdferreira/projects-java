@echo off
rem Vai para a pasta onde o script esta, mesmo se for executado de outro lugar
cd /d "%~dp0"

echo Compilando o projeto...
call mvn -q compile
if errorlevel 1 (
    echo.
    echo [ERRO] Falha na compilacao. Veja as mensagens acima.
    pause
    exit /b 1
)

echo Iniciando o sistema. Feche esta janela ou pressione Ctrl+C para encerrar.
call mvn exec:java "-Dexec.mainClass=Main"

echo.
echo O sistema foi encerrado.
pause

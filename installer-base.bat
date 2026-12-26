@echo off
rem Prepare la base de donnees : a lancer une seule fois sur chaque PC.
rem Relancer ce script est sans danger : il n'efface et ne remplace rien.
setlocal
cd /d "%~dp0"
if not exist docker-compose.yml (
    echo ERREUR : placez ce fichier a la racine du projet, a cote de docker-compose.yml.
    goto erreur
)
set CONTENEUR=repair-mysql
rem Emplacements habituels de Docker, s'il n'est pas encore dans le PATH.
set "PATH=%PATH%;%ProgramFiles%\Docker\Docker\resources\bin;%LOCALAPPDATA%\Programs\DockerDesktop\resources\bin"

echo [1/4] Demarrage de MySQL...
docker compose up -d
if errorlevel 1 (
    echo.
    echo ERREUR : ouvrez Docker Desktop, attendez qu'il soit pret, puis relancez ce script.
    goto erreur
)

echo [2/4] Attente de MySQL, cela peut prendre une minute la premiere fois...
set /a ESSAIS=0
:attente
docker exec %CONTENEUR% sh -c "MYSQL_PWD=$MYSQL_PASSWORD mysql -h127.0.0.1 -u$MYSQL_USER $MYSQL_DATABASE -e 'SELECT 1'" >nul 2>&1
if not errorlevel 1 goto pret
set /a ESSAIS+=1
if %ESSAIS% geq 60 (
    echo ERREUR : MySQL ne repond pas.
    goto erreur
)
ping -n 3 127.0.0.1 >nul
goto attente

:pret
echo [3/4] Fichier config\db.properties...
if exist config\db.properties (
    echo       Deja present, il n'est pas modifie.
) else (
    docker exec %CONTENEUR% sh -c "echo db.url=jdbc:mysql://localhost:3307/$MYSQL_DATABASE; echo db.user=$MYSQL_USER; echo db.password=$MYSQL_PASSWORD" > config\db.properties
    echo       Cree.
)

echo [4/4] Import des tables et des donnees de test...
docker exec %CONTENEUR% sh -c "MYSQL_PWD=$MYSQL_PASSWORD mysql -u$MYSQL_USER $MYSQL_DATABASE -e 'SELECT 1 FROM boutiques LIMIT 1'" >nul 2>&1
if not errorlevel 1 (
    echo       La table boutiques existe deja : rien a importer.
    goto fin
)
call :importer sql\01_boutiques.sql
if errorlevel 1 goto erreur
call :importer sql\02_demandes_integration.sql
if errorlevel 1 goto erreur
call :importer sql\03_donnees_test_boutiques.sql
if errorlevel 1 goto erreur

:fin
echo.
echo Termine. Dans Eclipse : Refresh, Project - Clean, puis lancez src\Main.java.
pause
exit /b 0

:erreur
echo.
echo L'installation n'est pas terminee.
pause
exit /b 1

:importer
echo       %1
docker exec -i %CONTENEUR% sh -c "MYSQL_PWD=$MYSQL_PASSWORD mysql --default-character-set=utf8mb4 -u$MYSQL_USER $MYSQL_DATABASE" < %1
exit /b %errorlevel%

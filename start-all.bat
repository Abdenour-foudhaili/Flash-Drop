@echo off
chcp 65001 >nul
echo ==========================================
echo  Démarrage des Microservices + Angular
echo ==========================================
echo.

set "BASE_DIR=%~dp0test-gestion-produit"

:: Vérifier que les JAR existent, sinon compiler
if not exist "%BASE_DIR%\BackEnd\discovery-server\target\discovery-server-0.0.1-SNAPSHOT.jar" (
    echo [INFO] Compilation du Discovery Server...
    call mvn -f "%BASE_DIR%\BackEnd\discovery-server\pom.xml" clean package -DskipTests
)

if not exist "%BASE_DIR%\BackEnd\product-service\target\product-service-0.0.1-SNAPSHOT.jar" (
    echo [INFO] Compilation du Product Service...
    call mvn -f "%BASE_DIR%\BackEnd\product-service\pom.xml" clean package -DskipTests
)

if not exist "%BASE_DIR%\BackEnd\api-gateway\target\api-gateway-0.0.1-SNAPSHOT.jar" (
    echo [INFO] Compilation de l'API Gateway...
    call mvn -f "%BASE_DIR%\BackEnd\api-gateway\pom.xml" clean package -DskipTests
)

echo.
echo ==========================================
echo  Lancement des services
echo ==========================================
echo.

:: 1. Démarrer Discovery Server (port 8761)
echo [1/4] Démarrage du Discovery Server sur le port 8761...
start "Discovery Server - Port 8761" cmd /c "cd /d "%BASE_DIR%\BackEnd\discovery-server\target" && java -jar discovery-server-0.0.1-SNAPSHOT.jar"

timeout /t 10 /nobreak >nul

:: 2. Démarrer Product Service (port 8082)
echo [2/4] Démarrage du Product Service sur le port 8082...
start "Product Service - Port 8082" cmd /c "cd /d "%BASE_DIR%\BackEnd\product-service\target" && java -jar product-service-0.0.1-SNAPSHOT.jar"

timeout /t 10 /nobreak >nul

:: 3. Démarrer API Gateway (port 8081)
echo [3/4] Démarrage de l'API Gateway sur le port 8081...
start "API Gateway - Port 8081" cmd /c "cd /d "%BASE_DIR%\BackEnd\api-gateway\target" && java -jar api-gateway-0.0.1-SNAPSHOT.jar"

timeout /t 5 /nobreak >nul

:: 4. Démarrer Angular (port 4300)
echo [4/4] Démarrage de l'application Angular sur le port 4300...
start "Angular App - Port 4300" cmd /c "cd /d "%BASE_DIR%\frontend\frontt\stellar-angular-free-admin-template-main\stellar-angular-free-admin-template-main\template\demo_1" && npm start"

echo.
echo ==========================================
echo  Tous les services sont en cours de démarrage !
echo ==========================================
echo.
echo URLs d'accès :
echo   - Eureka (Discovery) : http://localhost:8761
echo   - API Gateway        : http://localhost:8081
echo   - Product Service    : http://localhost:8082
echo   - Angular App        : http://127.0.0.1:4300
echo.
echo IMPORTANT : Assurez-vous que MySQL est démarré sur le port 3306
echo   (base de données : product_db, utilisateur : root, sans mot de passe)
echo.
pause

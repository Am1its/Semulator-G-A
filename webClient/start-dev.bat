@echo off
echo ========================================
echo S-Emulator Web Client
echo ========================================
echo.
echo Installing dependencies...
call npm install

echo.
echo Starting development server...
echo Application will be available at: http://localhost:3000
echo.
echo Make sure the server is running at: http://localhost:8080/s_emulator_server_war_exploded
echo.
call npm run dev
pause

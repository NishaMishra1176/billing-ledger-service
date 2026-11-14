@echo off
title Push Billing Ledger Service to GitHub
color 0A
echo =========================================================================
echo   Pushing billing-ledger-service to GitHub
echo   Repository: https://github.com/NishaMishra1176/billing-ledger-service.git
echo =========================================================================
echo.
cd /d "c:\Users\ADITYA MISHRA\Downloads\billing-ledger-service"

echo Current git status:
git status -s
echo.
echo Pushing branch master to origin...
git push -u origin master

if %errorlevel% equ 0 (
    echo.
    echo =========================================================================
    echo   SUCCESS: billing-ledger-service pushed to GitHub successfully!
    echo =========================================================================
) else (
    echo.
    echo [!] Push failed or authorization was cancelled.
)
echo.
pause

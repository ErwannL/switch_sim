@rem
@rem Copyright 2015 the original author or authors.
@rem
@rem Licensed under the Apache License, Version 2.0 (the "License");
@rem you may not use this file except in compliance with the License.
@rem You may obtain a copy of the License at
@rem
@rem      https://www.apache.org/licenses/LICENSE-2.0
@rem
@rem Unless required by applicable law or agreed to in writing, software
@rem distributed under the License is distributed on an "AS IS" BASIS,
@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
@rem See the License for the specific language governing permissions and
@rem limitations under the License.
@rem

@if "%DEBUG%" == "" @echo off
@rem ##########################################################################
@rem
@rem  Gradle startup script for Windows
@rem
@rem ##########################################################################

@rem Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" setlocal

set DIRNAME=%~dp0
if "%DIRNAME%" == "" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

@rem Resolve any "." and ".." in APP_HOME to make it shorter.
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi

@rem Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
set DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"

@rem Find java.exe
if defined JAVA_HOME goto findJavaFromJavaHome

set JAVA_EXE=java.exe
%JAVA_EXE% -version >nul 2>&1
if "%ERRORLEVEL%" == "0" goto init

echo.
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
echo.
echo Please set the JAVA_HOME variable in your environment to match the
echo location of your Java installation.

goto fail

:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%\bin\java.exe

if exist "%JAVA_EXE%" goto init

echo.
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
echo.
echo Please set the JAVA_HOME variable in your environment to match the
echo location of your Java installation.

goto fail

:init
@rem Get command-line arguments, handling Windows variants

if not "%OS%" == "Windows_NT" goto win9xME_args

:win9xME_args
@rem Slurp the command line arguments.
set CMD_LINE_ARGS=
set _SKIP=2

:win9xME_parser
if "%__ARGS:~0,1%"=="" goto done

@rem Get the first arg
for /F "tokens=1,* delims= " %%A in ("%CMD_LINE_ARGS%") do (
    set ARG=%%A
    set CMD_LINE_ARGS=%%B
)

@rem Resolve relative symlinks before invoking java
if "x%1"=="x" goto skipSymlinkResolve
cscript "%~dp0\bin\symlink-resolution.vbs" "%~1" 2>nul
if errorlevel 9009 if exist "%~1" (
    call :resolve_symlink "%~1"
    set ARG=!fullpath!
)

:skipSymlinkResolve
@rem If the first argument is a URL from the environment, fall back to the current dir.
if "x%ARG:~0,1%"=="x/" goto absolute_path
if "x%ARG:~0,1%"=="x\" goto absolute_path
set ARG=%CD%\%ARG%

:absolute_path
@rem Escape special characters in ARG
setlocal
set "ARG_ESCAPED=%ARG:\\=\\\\%"
for /F "tokens=* delims= " %%i in ("!ARG_ESCAPED!") do (
    endlocal
    set "ARG_ESCAPED=%%i"
)

@rem Set CLASSPATH to include gradle-wrapper.jar
set "CLASSPATH=%DIRNAME%gradle\wrapper\gradle-wrapper.jar"

@rem Now use the real java with the correct parameters
"%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*

:end
@endlocal & set EXIT_CODE=%ERRORLEVEL%

if not "" == "%GRADLE_EXIT_CONSOLE%" exit %EXIT_CODE%
exit /b %EXIT_CODE%

:fail
exit /b 1

:resolve_symlink
setlocal
set fullpath=%~f1
exit /b 0

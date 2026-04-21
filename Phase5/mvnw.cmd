@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@IF "%__MVNW_ARG0_NAME__%"=="" (SET __MVNW_ARG0_NAME__=%~nx0)
@SET __ MVNW_CMD__=%COMSPEC% /D /E:ON /V:OFF /S /C "CALL "%~f0" %*"
@IF NOT "%MVNW_USERNAME%"=="" (
@SET __MVNW_CMD__=%COMSPEC% /D /E:ON /V:OFF /S /C "CALL "%~f0" %*"
)
@SETLOCAL
@SET DIRNAME=%~dp0
@IF "%DIRNAME%"=="" SET DIRNAME=.
@SET APP_BASE_NAME=%~n0
@SET APP_HOME=%DIRNAME%

@SET MAVEN_PROJECTBASEDIR=%APP_HOME%
@SET MVNW_REPOURL=https://repo.maven.apache.org/maven2

@SET WRAPPER_JAR="%APP_HOME%\.mvn\wrapper\maven-wrapper.jar"
@SET WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

@SET WRAPPER_URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar"

@IF NOT EXIST %WRAPPER_JAR% (
    @IF NOT "%MVNW_REPOURL%"=="" (
        @SET WRAPPER_URL="%MVNW_REPOURL%/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar"
    )
    @SET DOWNLOAD_URL=%WRAPPER_URL%
    @ECHO Downloading %WRAPPER_URL% to %WRAPPER_JAR% ...
    @powershell -Command "&{"^
    "$webclient = new-object System.Net.WebClient;"^
    "if (-not ([string]::IsNullOrEmpty('%MVNW_USERNAME%') -and [string]::IsNullOrEmpty('%MVNW_PASSWORD%'))) {"^
    "$webclient.Credentials = new-object System.Net.NetworkCredential('%MVNW_USERNAME%', '%MVNW_PASSWORD%');"^
    "}"^
    "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; $webclient.DownloadFile('%WRAPPER_URL%', '%WRAPPER_JAR%')"^
    "}"
    IF %ERRORLEVEL% NEQ 0 GOTO error
)

@IF NOT EXIST %WRAPPER_JAR% (
    @ECHO The Maven Wrapper JAR was not found or cannot be downloaded.
    @ECHO Use mvn -N wrapper:wrapper to generate it.
    GOTO error
)

@SET JAVA_HOME="%JAVA_HOME%"
@IF "%JAVA_HOME%"=="" (
    @ECHO JAVA_HOME is not set. Please set JAVA_HOME to your JDK installation.
    GOTO error
)

@SET JAVA_EXE="%JAVA_HOME%/bin/java.exe"
@IF EXIST "%JAVA_EXE%" GOTO execute

@ECHO Error: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
GOTO error

:execute
@"%JAVA_EXE%" -classpath %WRAPPER_JAR% "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" %WRAPPER_LAUNCHER% %MAVEN_CONFIG% %*
IF %ERRORLEVEL% NEQ 0 GOTO error
GOTO end

:error
SET ERROR_CODE=%ERRORLEVEL%

:end
@ENDLOCAL & SET ERROR_CODE=%ERROR_CODE%

IF NOT "%MAVEN_SKIP_RC%"=="" GOTO skipRcPost
@REM check for post script, once with legacy .bat ending and once with .cmd ending
IF EXIST "%HOME%\mavenrc_post.bat" CALL "%HOME%\mavenrc_post.bat"
IF EXIST "%HOME%\mavenrc_post.cmd" CALL "%HOME%\mavenrc_post.cmd"
:skipRcPost

@IF "%ERROR_CODE%"=="0" EXIT /B 0
EXIT /B %ERROR_CODE%

@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup batch script for Windows
@REM ----------------------------------------------------------------------------
@IF "%__MVNW_ARG0__%"=="" SET __MVNW_ARG0__=%~dpnx0

@SET __MVNW_CMD__=
@SET __MVNW_ERROR__=
@SET __MVNW_PSMODULEP_SAVE=%PSModulePath%
@SET PSModulePath=

@FOR /F "usebackq tokens=1* delims==" %%A IN (`powershell -noprofile "& {$scriptDir='%~dp0teleType'; $preference = $ErrorActionPreference; $ErrorActionPreference = 'SilentlyContinue'; Get-Content -Raw '%~dp0.mvn\wrapper\maven-wrapper.properties' | ForEach-Object { if ($_ -match 'wrapperUrl\s*=\s*(.+)') { Write-Output \"wrapperUrl=$($Matches.1)\" }; if ($_ -match 'distributionUrl\s*=\s*(.+)') { Write-Output \"distributionUrl=$($Matches.1)\" } }; $ErrorActionPreference = $preference }"`) DO @(
    @IF "%%A"=="wrapperUrl" SET MVNW_WRAPPER_URL=%%B
    @IF "%%A"=="distributionUrl" SET MVNW_DIST_URL=%%B
)

@SET PSModulePath=%__MVNW_PSMODULEP_SAVE%

@SET MVNW_JAVA_COMMAND="java"

@IF NOT "%JAVA_HOME%"=="" SET MVNW_JAVA_COMMAND="%JAVA_HOME%\bin\java"

@SET WRAPPER_JAR="%~dp0.mvn\wrapper\maven-wrapper.jar"
@SET WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

@IF EXIST %WRAPPER_JAR% (
    %MVNW_JAVA_COMMAND% %MAVEN_OPTS% ^
        -classpath %WRAPPER_JAR% ^
        "-Dmaven.multiModuleProjectDirectory=%~dp0" ^
        %WRAPPER_LAUNCHER% %*
) ELSE (
    @IF NOT "%MVNW_WRAPPER_URL%"=="" (
        @ECHO Downloading Maven Wrapper...
        powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri '%MVNW_WRAPPER_URL%' -OutFile %WRAPPER_JAR%"
        @IF ERRORLEVEL 1 (
            @ECHO Failed to download wrapper jar
            @GOTO end
        )
        %MVNW_JAVA_COMMAND% %MAVEN_OPTS% ^
            -classpath %WRAPPER_JAR% ^
            "-Dmaven.multiModuleProjectDirectory=%~dp0" ^
            %WRAPPER_LAUNCHER% %*
    ) ELSE (
        @REM Fallback: use system mvn
        @ECHO Maven Wrapper jar not found, using system Maven...
        mvn %*
    )
)

:end
@ENDLOCAL

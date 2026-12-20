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
@rem SPDX-License-Identifier: Apache-2.0
@rem

@rem ============================================================
@rem Windows용 Gradle Wrapper 실행 설정
@rem ============================================================

@rem Ex06에서 JDK 17이 설치된 PC의 PowerShell로 직접 빌드할 때 사용함
@rem 프로젝트 폴더에서 .\gradlew.bat clean test bootJar 실행
@rem
@rem DEBUG 값이 비어 있으면 실행하는 명령 자체가 화면에 표시되지 않도록 설정함
@rem 명령 앞의 @는 해당 줄의 명령만 화면에 표시하지 않도록 함
@if "%DEBUG%"=="" @echo off

@rem setlocal은 여기서 변경한 환경변수가 현재 배치 파일 안에서만 적용되도록 함
@rem EnableExtensions로 경로 처리 등에 필요한 명령 확장 기능을 사용함
setlocal EnableExtensions

@rem goto는 지정한 이름의 위치로 이동할 때 사용함
@rem 보통은 바로 아래 구간을 건너뛰고 afterSafetyNet으로 이동함
@rem
@rem 콜론이 이어지는 줄과 종료 명령은 이전 버전의 실행 스크립트와 호환되도록 둔 부분
@rem 예전 스크립트에서 이 구간으로 들어오면 종료 코드를 반환함
@rem 이 구간의 줄 수와 이름을 그대로 유지해야 함
goto afterSafetyNet
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
goto exitWithErrorLevel
:afterSafetyNet


@rem ============================================================
@rem 프로젝트 경로와 JVM 옵션 설정
@rem ============================================================

@rem 배치 파일이 있는 드라이브와 폴더 경로를 DIRNAME에 저장함
@rem 경로가 비어 있으면 현재 폴더를 뜻하는 점 하나를 사용함
set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.

@rem 확장자를 제외한 파일 이름을 Gradle에 전달할 실행 이름으로 사용함
@rem 예를 들어 gradlew.bat에서 gradlew만 남음
set APP_BASE_NAME=%~n0

@rem 배치 파일이 있는 폴더를 Wrapper JAR를 찾을 기준 경로로 지정함
set APP_HOME=%DIRNAME%

@rem for로 프로젝트 폴더의 전체 경로를 구함
@rem 경로 중간에 현재 폴더나 상위 폴더를 뜻하는 점이 있으면 실제 위치로 정리함
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi

@rem Wrapper를 시작하는 JVM의 최대 힙 크기와 초기 힙 크기를 각각 64MiB로 설정함
@rem 추가 옵션은 JAVA_OPTS와 GRADLE_OPTS 환경변수로 전달할 수 있음
set DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"


@rem ============================================================
@rem Java 실행 파일 조회
@rem ============================================================

@rem JAVA_HOME을 지정했으면 findJavaFromJavaHome으로 이동해 설치 폴더를 확인함
@rem 설정하지 않은 경우 아래에서 java.exe 명령을 직접 실행해 확인함
if defined JAVA_HOME goto findJavaFromJavaHome

@rem java.exe -version의 출력은 화면에 표시하지 않고 종료 코드만 확인함
@rem 종료 코드가 0이면 Java를 실행할 수 있으므로 execute로 이동함
set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if %ERRORLEVEL% equ 0 goto execute

@rem JAVA_HOME을 지정하지 않았고 PATH에서도 Java를 실행할 수 없을 때 표시하는 안내
@rem 이 경우 JDK 설치 위치와 환경변수 설정을 확인해야 함
1>&2 echo.
1>&2 echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
1>&2 echo.
1>&2 echo Please set the JAVA_HOME variable in your environment to match the
1>&2 echo location of your Java installation.

@rem Java를 실행할 수 없으므로 종료 코드를 1로 설정하고 종료 구간으로 이동함
"%COMSPEC%" /c exit 1
goto exitWithErrorLevel

@rem JAVA_HOME이 설정돼 있을 때 실행하는 구간
@rem 경로에 포함된 큰따옴표를 제거하고 bin 폴더의 java.exe 경로를 구함
:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%/bin/java.exe

@rem 지정한 경로에 java.exe 파일이 있으면 execute로 이동함
if exist "%JAVA_EXE%" goto execute

@rem JAVA_HOME이 설정돼 있지만 해당 위치에서 java.exe를 찾을 수 없을 때 표시하는 안내
@rem 예를 들어 JAVA_HOME에 JDK 폴더 대신 bin 폴더까지 넣으면 잘못된 경로를 조회함
1>&2 echo.
1>&2 echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
1>&2 echo.
1>&2 echo Please set the JAVA_HOME variable in your environment to match the
1>&2 echo location of your Java installation.

@rem 설치 경로가 잘못된 경우에도 종료 코드를 1로 설정하고 종료 구간으로 이동함
"%COMSPEC%" /c exit 1
goto exitWithErrorLevel


@rem ============================================================
@rem Gradle에 빌드 작업 전달
@rem ============================================================

@rem Java 실행 경로를 확인한 뒤 공통으로 실행하는 구간
:execute

@rem 같은 줄의 변수 값을 먼저 읽으므로 endlocal로 임시 환경을 정리해도 경로와 옵션을 전달할 수 있음
@rem Java가 프로젝트의 gradle\wrapper\gradle-wrapper.jar를 실행함
@rem
@rem 예를 들어 .\gradlew.bat clean test bootJar를 실행하면
@rem clean, test, bootJar가 입력한 순서대로 Wrapper에 전달됨
@rem 작업이 끝나면 종료 코드를 처리하는 구간을 호출함
endlocal & "%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -jar "%APP_HOME%\gradle\wrapper\gradle-wrapper.jar" %* & call :exitWithErrorLevel & goto exitWithErrorLevel


@rem ============================================================
@rem 실행 결과 반환
@rem ============================================================

@rem 이전 버전에서도 exitWithErrorLevel로 이동하므로 이 이름을 유지해야 함
:exitWithErrorLevel

@rem Windows 명령 처리기를 통해 현재 종료 코드를 반환함
@rem 호출한 프로그램에서 이 값을 확인해 다음 작업을 진행할지 결정할 수 있음
"%COMSPEC%" /c exit %ERRORLEVEL%

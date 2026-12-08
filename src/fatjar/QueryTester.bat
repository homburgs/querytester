@echo off
rem
rem The MIT License (MIT)
rem
rem Copyright © 2023 Sven Homburg, <homburgs@gmail.com>
rem
rem Permission is hereby granted, free of charge, to any person obtaining a copy
rem of this software and associated documentation files (the “Software”), to deal
rem in the Software without restriction, including without limitation the rights
rem to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
rem copies of the Software, and to permit persons to whom the Software is
rem furnished to do so, subject to the following conditions:
rem
rem The above copyright notice and this permission notice shall be included in
rem all copies or substantial portions of the Software.
rem
rem THE SOFTWARE IS PROVIDED “AS IS”, WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
rem IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
rem FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
rem AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
rem LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
rem OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
rem THE SOFTWARE.
rem

rem Starts the QueryTester fat jar; uses JAVA_HOME if set, otherwise javaw from the PATH (Java 21 required).

setlocal
set "APP_HOME=%~dp0"
set "JAVACMD=javaw"
if defined JAVA_HOME set "JAVACMD=%JAVA_HOME%\bin\javaw"

start "QueryTester" "%JAVACMD%" -jar "%APP_HOME%QueryTester-@VERSION@-all.jar" %*
endlocal

# Building Apache Ant from Sources

## Requirements

In order to build Ant a Java Development Kit (JDK) of at least Java 8
is required.

Some Ant tasks require JDK 9 or later to build and JDK 9 or later is
required to create SBOMs.

In addition some Ant tasks need external libraries, see the section
"Optional Tasks" below.

## Bootstrapping Ant

The environment variable `JAVA_HOME` must be set to the directory
where the JDK you want to use is installed.

Ant uses Ant to build itself. But rather than requiring an installed
version of Ant it contains scripts to bootstrap itself using tools
provided by the JDK alone.

All scripts used to build the Ant projects come in two flavors. `.sh`
files use `/bin/sh` and should work on any Unix-like system as well as
Cygwin on Windows. `.bat` files use Command.COM on Windows.

The scripts `bootstrap.sh`/`bootstrap.bat` in the top level directory
of Ant's source tree run the `javac` and `jar` tools of the JDK to
build a minimal version of Ant inside a newly created `bootstrap`
directory that can be used to run a full build.

The scripts `build.sh`/`build.bat` in the top level directory
of Ant's source tree ensure a bootstrap version of Ant exists (by
running the matching flavor of `bootstrap` if necessary) and then run
a full build of Ant. The result is a fully functional version of Ant
in a newly created `dist` directory.

If you start out with a fresh checkout of Ant, running
`./build.sh`/`build.bat` is enough to build a fresh version of Ant in
`dist` which can be run as `./dist/bin/ant` or `.\dist\bin\ant.bat`
respectively.

Usually you don't need to run `bootstrap.sh`/`bootstrap.bat`
explicitly unless you really want to build the `dist` version of Ant
with the very latest changes made locally.

## Optional Tasks

Many Ant tasks haven't got any dependencies beyond the JDK and are
built when bootstrapping Ant.

The tasks that depend on external libraries are only built when the
dependency is available on the CLASSPATH or inside the `lib/optional`
directory of the source tree.

A fresh git checkout already contains the libraries required to run
Ant's own tests.

The easiest way to download all dependencies of all optional tasks is
by running

```sh
./build.sh -f fetch.xml -Ddest=optional
```

or

```bat
.\build.bat -f fetch.xml -Ddest=optional
```

which will place all dependency jars into the `lib/optional`
directory (they are ignored via `.gitignore`).

After this `build.sh`/`build.bat` can be used to build a full version
of Ant including all dependencies.

You can run `./build.sh -diagnostics`/`.\build.bat -diagnostics` to
verify you've built all tasks you wanted to build. If something is
missing you will see a section like

```
-------------------------------------------
 Tasks availability
-------------------------------------------
sshsession : Missing dependency com.jcraft.jsch.Logger
scp : Missing dependency com.jcraft.jsch.Logger
image : Missing dependency javax.media.jai.PlanarImage
jdepend : Missing dependency jdepend.textui.JDepend
xz : Missing dependency org.tukaani.xz.FilterOptions
sshexec : Missing dependency com.jcraft.jsch.Logger
ftp : Missing dependency org.apache.commons.net.ftp.FTPClient
A task being missing/unavailable should only matter if you are trying to use it
```

and if all optional tasks are available it should read

```
-------------------------------------------
 Tasks availability
-------------------------------------------
All defined tasks are available
```

## Running Tests

Ant's tests are written using JUnit or AntUnit and Ant's git
repository contains the necessary jars to run them.

### Running All Tests

```sh
./build.sh test
```

or

```sh
.\build.bat test
```

run all tests - JUnit and AntUnit. It also creates reports of the
tests run in `build/testcases/reports` (JUnit) and
`build/antunit/reports` (AntUnit).

This target executes all tests and the build will fail if any of the
tests have failed.

The "junit-report" and "antunit-report" targets can be used to only
execute on flavor of tests. The build will not fail if any of the
tests failed.

The "run-tests" target will run all tests but not create any
reports. Likewise "junit-tests" and "antunit-tests" will only run the
tests of one flavor without creating the matching reports.

### Running Individual Tests

If you only want to run a single JUnit test class, you can pass a
property `junit.testcase` with the full class name of the test class
and run it like

```sh
./build.sh junit-single-test -Djunit.testcase=org.apache.tools.ant.AntClassLoaderTest
```

or

```sh
.\build.bat junit-single-test -Djunit.testcase=org.apache.tools.ant.AntClassLoaderTest
```

Which runs all tests in `org.apache.tools.ant.AntClassLoaderTest`.

Tests using JUnit Jupiter live in `src/tests/junit-jupiter`. They are
only compiled and run if the JUnit Platform launcher and the Jupiter
engine are present in `lib/optional`, see "Optional Tasks" for how to
download them. To run a single one of them use

```sh
./build.sh jupiter-tests '-Djupiter.includes=**/LineTokenizerTest.class'
```

or

```sh
.\build.bat jupiter-tests "-Djupiter.includes=**/LineTokenizerTest.class"
```

In order to run only a subset of AntUnit tests you can set the
property `antunit.testcase` to an Ant pattern of files you want to
test like in

```sh
./build.sh antunit-tests '-Dantunit.testcase=filters/*-test.xml'
```

or

```sh
./build.bat antunit-tests "-Dantunit.testcase=filters/*-test.xml"
```

This would execute all `*-text.xml` files inside
`src/tests/antunit/filters`.

## Building Distributions

The "distribution" target creates (compressed) tar archives and zips
of source and binary distributions as well as the manual inside the
`distribution` directory.

If you intend to create a release of Ant, please see the file
`ReleaseInstructions`.

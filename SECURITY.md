# Security Policy

Please see https://ant.apache.org/security.html

# Apache Ant Security Model

## Purpose

This document describes which kinds of issues the Apache Ant project
treats as security vulnerabilities and which we consider ordinary bugs.
It complements the guidance on
[how to report security issues](https://ant.apache.org/security.html)
but does neither repeat nor replace it.

The main purpose of Ant is being used as a build tool on a developer
machine - and this shapes the security model. We know Ant is used in
other context like continuous integration systems or embedded as a
library. People who use Ant in a different context should take Ant's
assumptions about security into account.

## Trust assumptions

1. **The user running Ant is trusted.** A build file can execute
   arbitrary code (`exec`, `script`, custom task definitions, …).
   This is the purpose of the tool. The user is responsible for
   controlling which build files they run, and which task libraries
   those build files pull in.

2. **Local files consumed during the build are trusted.** Once a file
   (source code, dependency JAR, build script, property file, …)
   resides on the local system, the user is responsible for ensuring
   it has not been tampered with. Ant does not defend against a
   malicious actor who can modify files the user has directed Ant to
   process.

3. **Ant may run in multi-user environments.** Ant must behave safely
   when multiple users share the same machine. One local user must
   not be able to negatively affect another user's build or data
   through Ant's operations.

=======
4. **Network content is not trusted by default.** Content fetched
   during a build via unencrypted network protocols (HTTP, plain FTP),
   or without verification of checksums or signatures, is untrusted
   input. The build file may explicitly establish trust (HTTPS,
   checksum, signature), after which the content is treated as a
   local, trusted file.
=======
4. **Network content is not trusted by default.** While fetching via
   networks during a build, the input is not trusted. After the fetch
   task completes, it is up to the build file to verify the contents
   retrieved. Upon further use the content is treated as a local,
   trusted file.

5. **Input for tasks with the main function to validate input is not
   trusted by default.** Ant must behave safely during the execution
   of tasks while verifying checksums, hashes, or signatures of input
   files.
=======

## What we treat as a security vulnerability

* **Compromise in multi-user environments.** Bugs that allow another
  local user — without access to the victim's files — to read,
  modify, or delete files created by Ant, or to inject data into
  another user's build. Insecure temporary files (predictable names,
  shared directories, unsuitable permissions) are the prime example.

======
* **Attacks via untrusted network content.** If a network attacker,
  through content fetched without integrity protection, can make Ant
  write files outside the intended destination, overwrite existing
  files, or execute code, this is a vulnerability. Path traversal
  when storing files retrieved via plain FTP or HTTP falls into this
  category.
======
* **Attacks while retrieving network content.** If a network attacker,
  can make Ant write files outside the intended destination, overwrite
  existing files, or execute code, as a direct result from retrieving
  data via a network, this is a vulnerability. Path traversal
  when storing files retrieved via FTP, HTTP or HTTPS falls into this
  category. (Unless, where available, options allowing path traversal
  have explicitly been set.)

* **Attacks bypassing an explicit security guarantee.** Bugs that
  allow crafted input to bypass an explicitly made security
  relevant claim in its options. For instance an file being written
  outside the destination directory when an allowFilesToEscapeDest
  option is present and is set to false, or a file being overwritten
  while an option to prevent overwrites is set.
=======

## What we treat as ordinary bugs

Reports for these are welcome via the regular [issue
tracker](https://bz.apache.org/bugzilla/), but they are not security
vulnerabilities:

* **Malicious build files or task libraries.** A build file can
  already execute arbitrary code by design. An attacker who can
  modify a build file does not need a vulnerability in Ant.

* **Archive extraction writing outside the destination directory**
  ("zip slip"). The archive is a local file the user chose to
  process; its contents are therefore trusted input. This is the
  same behavior users get from standard tools like `tar`.

* **Resource exhaustion from local files.** Excessive memory
  consumption, long runtimes, or high CPU load caused by specially
  crafted local input is a bug, not a security vulnerability.

## How we decide borderline cases

* Does the attack require the ability to modify files on the machine
  running the build? → ordinary bug.
* Can the attack be carried out by another local user without
  access to the victim's files? → security vulnerability.
* Can the attack be carried out over the network, against content
  fetched without integrity protection, with no prior local access?
  → security vulnerability.

# hello-world

**WARNING**: This subproject is mostly unedited AI output.

A "hello world"-style program for getting up and running with Cobrix.


## Overview

A GnuCOBOL program writes a fixed-length customer file. A small Spark program reads it with Cobrix.

`CUST-COUNT` is `COMP` (big-endian binary, same as Cobrix). `CUST-BALANCE` is `COMP-3` (packed decimal). GnuCOBOL does
not give us a reliable EBCDIC write, so this file is ASCII and we cannot showcase Cobrix's default EBCDIC decoding here.


## Instructions

Follow these instructions to write the file and query it.

1. Pre-requisite: Java 25, GnuCOBOL
   * ```shell
     brew install gnucobol
     ```
2. Create the output directory and compile the COBOL program:
   * ```shell
     mkdir -p .local
     ```
   * ```shell
     cobc -x -I. write-customers.cob
     ```
3. Run it to write `.local/customers.dat`:
   * ```shell
     ./write-customers
     ```
4. Look at the bytes:
   * ```shell
     hexdump -C .local/customers.dat
     ```
   * After the ASCII id, `00 03` is `COMP` 3 (big-endian). The last four bytes of the first record are packed decimal —
     `01 25 05 0c` is `+1250.50`.
5. Build the Spark program:
   * ```shell
     ./gradlew installDist
     ```
6. Query the file with Cobrix:
   * ```shell
     build/install/hello-world/bin/hello-world
     ```
   * The program first prints the copybook layout (byte offsets). Then you should see three customers, including Ada
     Lovelace at balance `1250.50`.


## Reference

* [Cobrix README: *Quick start*](https://github.com/AbsaOSS/cobrix#quick-start)

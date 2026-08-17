# parser

**WARNING**: This subproject is mostly unedited AI output.

Decode a COBOL flat file with Cobrix's parser. No Spark.


## Overview

`cobol-parser` is the piece of Cobrix that does not need a cluster. This program walks the copybook AST and, for each
record, prints every field with its byte range, raw hex, and decoded value.


## Instructions

Follow these instructions to write the file and x-ray it.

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
4. Build the parser:
   * ```shell
     ./gradlew installDist
     ```
5. Decode the file:
   * ```shell
     build/install/parser/bin/parser
     ```
   * Each field should show its byte range, raw hex, and decoded value.


## Reference

* [Cobrix `cobol-parser` module](https://github.com/AbsaOSS/cobrix/tree/master/cobol-parser)

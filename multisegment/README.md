# multisegment

**WARNING**: This subproject is mostly unedited AI output.

Company and contact segments in one variable-length file. Cobrix rebuilds the parent/child link.


## Overview

Two segment types share a `REDEFINES` group and have different lengths. `SEGMENT-ID` says which view is valid. Cobrix
generates `Seg_Id0` so a company can be joined to its contacts.


## Instructions

Follow these instructions to write the file and reconstruct the hierarchy.

1. Pre-requisite: Java 25, GnuCOBOL
   * ```shell
     brew install gnucobol
     ```
2. Create the output directory and compile the COBOL program:
   * ```shell
     mkdir -p .local
     ```
   * ```shell
     cobc -x -I. write-companies.cob
     ```
3. Run it to write `.local/companies.dat`:
   * ```shell
     ./write-companies
     ```
4. Build the Spark program:
   * ```shell
     ./gradlew installDist
     ```
5. Query the file with Cobrix:
   * ```shell
     build/install/multisegment/bin/multisegment
     ```
   * Company rows have a null `CONTACT`. Contact rows have a null `COMPANY`.
   * The join on `Seg_Id0` should list Alan Turing and Ada Lovelace under ACME, and Grace Hopper under GLOBEX.


## Reference

* [Cobrix README: *Automatic segment redefines filtering*](https://github.com/AbsaOSS/cobrix#automatic-segment-redefines-filtering)

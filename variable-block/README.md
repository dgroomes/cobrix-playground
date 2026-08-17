# variable-block

**WARNING**: This subproject is mostly unedited AI output.

Variable-length records: GnuCOBOL RDW, IBM RDW, VB (BDW + RDW), and an in-record length field.


## Overview

GnuCOBOL `RECORD VARYING` writes a 4-byte prefix: 2-byte big-endian payload length plus 2 NULs. That is
`record_format=V` with no `rdw_adjustment`. An IBM RDW stores *payload + 4*, so the same records need
`rdw_adjustment=-4`.

BDW blocking is a transport artifact. Application COBOL does not emit it. The program derives IBM RDW, VB, and
length-prefixed copies from the GnuCOBOL V file. The VB file is two blocks: the first two records, then the last one.

`REC_LEN` in the length-prefixed file is the full record size, including its own 2 bytes. That is why those values are
2 larger than `Record_Byte_Length` on the V/VB reads. Short note records omit `AMOUNT`; Cobrix nulls it.


## Instructions

Follow these instructions to write the V file and query all four formats.

1. Pre-requisite: Java 25, GnuCOBOL
   * ```shell
     brew install gnucobol
     ```
2. Create the output directory and compile the COBOL program:
   * ```shell
     mkdir -p .local
     ```
   * ```shell
     cobc -x -I. write-events.cob
     ```
3. Run it to write `.local/events-v.dat`:
   * ```shell
     ./write-events
     ```
4. Build the Spark program:
   * ```shell
     ./gradlew installDist
     ```
5. Derive the other formats and query them:
   * ```shell
     build/install/variable-block/bin/variable-block
     ```
   * `Record_Byte_Length` is `11` for the notes and `15` for the payment. `REC_LEN` is `13` and `17`.


## Reference

* [Cobrix README: *Variable length records support*](https://github.com/AbsaOSS/cobrix#variable-length-records-support)
* [IBM: *Selecting record formats for non-VSAM data sets*](https://www.ibm.com/docs/en/zos/2.4.0?topic=files-selecting-record-formats-non-vsam-data-sets)

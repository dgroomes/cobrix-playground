# jsonify

**WARNING**: This subproject is mostly unedited AI output.

A CLI that turns a COBOL flat file into JSON, given a copybook.


## Overview

One JSON object per record, shaped like the copybook: groups nest, `REDEFINES` views appear side by side (the reader
knows which view is valid), and fields past the end of a short record are null. The data must be ASCII. No Spark.

Three record formats:

* `--format=f` — fixed-length records (the default)
* `--format=v` — RDW-prefixed variable-length records. GnuCOBOL stores the payload length. An IBM RDW stores
  payload + 4, so pass `--rdw-adjustment=-4` for those files.
* `--format=vb` — blocked records (BDW + RDW)

By default every `REDEFINES` view is emitted, which is noisy: only one view is ever valid. If you tell jsonify which
field discriminates (`--segment-field`) and which value picks which view (`--segment-map=GROUP=VALUE`, repeatable),
the losing views are omitted entirely.


## Instructions

Follow these instructions to write example files and jsonify them.

1. Pre-requisite: Java 25, GnuCOBOL
   * ```shell
     brew install gnucobol
     ```
2. Create the output directory and compile the COBOL programs:
   * ```shell
     mkdir -p .local
     ```
   * ```shell
     cobc -x -I. write-customers.cob
     ```
   * ```shell
     cobc -x -I. write-parties.cob
     ```
3. Run them:
   * ```shell
     ./write-customers
     ```
   * ```shell
     ./write-parties
     ```
4. Build the CLI:
   * ```shell
     ./gradlew installDist
     ```
5. Jsonify the fixed-length file:
   * ```shell
     build/install/jsonify/bin/jsonify customer.cpy .local/customers.dat
     ```
   * You should see one JSON object per customer.
6. Jsonify the variable-length `REDEFINES` file:
   * ```shell
     build/install/jsonify/bin/jsonify --format=v party.cpy .local/parties.dat
     ```
   * The company record's `PHONE` is null (the record is too short to have one) and the contact record's `BALANCE` is
     null (phone text is not valid packed decimal). `SEGMENT_ID` says which view to trust.
7. Again, but let jsonify drop the invalid views:
   * ```shell
     build/install/jsonify/bin/jsonify --format=v --segment-field=SEGMENT_ID --segment-map=COMPANY=C --segment-map=CONTACT=P party.cpy .local/parties.dat
     ```
   * The company record only has `COMPANY` and the contact record only has `CONTACT`.
8. Run the tests:
   * ```shell
     ./gradlew test
     ```

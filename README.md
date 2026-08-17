# cobrix-playground

📚 Learning and exploring [Cobrix][cobrix], a COBOL parser and mainframe data source for Apache Spark.

> Pain free Spark/Cobol files integration.
>
> Seamlessly query your COBOL/EBCDIC binary files as Spark Dataframes and streams.
>
> -- <cite>https://github.com/AbsaOSS/cobrix</cite>


## Overview

I'd like to emancipate data files from the mainframe. This project is me making sense of how to decode these files and query them using open source software. Cobrix was built exactly for that.

When a mainframe COBOL program writes data to a file, that data is shaped into a structure based on a COBOL record description (or more generally referred to as a _layout_) and that record data is enveloped in additional framing bytes (e.g. fixed width, variable width) and finally the file (is that the right word?) type (e.g. QSAM, VSAM) also affects the way the bytes look in a storage device.

De-mystifying every detail of that is a big task. With cobrix-playground, I'm getting leverage out of Cobrix for decoding the record structure, I'm paying some attention to the framing (e.g. fixed/variable width), and I'm not thinking at all about QSAM, VSAM, etc.

With some example projects, we can write data with COBOL ([GnuCOBOL][gnu-cobol] in this case) and then read them back with Cobrix. This is how we can emancipate data from the mainframe.


## Standalone subprojects

This repository illustrates different concepts, patterns and examples via standalone subprojects. Each subproject is
completely independent of the others and do not depend on the root project. This _standalone subproject constraint_
forces the subprojects to be complete and maximizes the reader's chances of successfully running, understanding, and
re-using the code.

The subprojects include:


### `hello-world/`

A "hello world"-style program for getting up and running with Cobrix.

See the README in [hello-world/](hello-world/).


### `multisegment/`

Company and contact segments in one variable-length file. Cobrix rebuilds the parent/child link.

See the README in [multisegment/](multisegment/).


### `variable-block/`

Variable-length records: GnuCOBOL RDW, IBM RDW, VB (BDW + RDW), and an in-record length field.

See the README in [variable-block/](variable-block/).


### `parser/`

Decode a COBOL flat file with Cobrix's parser. No Spark.

See the README in [parser/](parser/).


### `jsonify/`

A CLI that turns a COBOL flat file into JSON, given a copybook.

See the README in [jsonify/](jsonify/).


## Wish List

General clean-ups, TODOs and things I wish to implement for this project:

- [x] DONE AI scaffold a healthy set of subprojects
  - Looking pretty good.
- [x] DONE (except the subproject one-liners) Rewrite the root README in my own voice
- [ ] Rewrite each subproject in my own voice (de-AI).
- [x] DONE (seems to work but a little sketchy to run ahead) Upgrade to Spark 4.x and Java 25. I don't think Cobrix is tested against the very latest Spark of Java 25 though. 


## Reference

- [GitHub repo: "AbsaOSS/cobrix"][cobrix]
- [IBM COBOL Glossary][ibm-cobol-glossary]
- [GnuCOBOL][gnu-cobol]

[cobrix]: https://github.com/AbsaOSS/cobrix
[ibm-cobol-glossary]: https://www.ibm.com/docs/en/cobol-zos/6.5.0?topic=SS6SG3_6.5/Prog_Guide/PGDita/glossary.htm
[gnu-cobol]: https://www.gnu.org/software/gnucobol/

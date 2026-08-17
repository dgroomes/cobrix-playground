package dgroomes;

import za.co.absa.cobrix.cobol.parser.Copybook;
import za.co.absa.cobrix.cobol.parser.CopybookParser;
import za.co.absa.cobrix.cobol.parser.encoding.ASCII$;

final class Copybooks {

    // Java does not see Scala default arguments. Encoding is the one we cannot leave as EBCDIC.
    static Copybook parseAscii(String text) {
        return CopybookParser.parse(
                text,
                ASCII$.MODULE$,
                CopybookParser.parse$default$3(),
                CopybookParser.parse$default$4(),
                CopybookParser.parse$default$5(),
                CopybookParser.parse$default$6(),
                CopybookParser.parse$default$7(),
                CopybookParser.parse$default$8(),
                CopybookParser.parse$default$9(),
                CopybookParser.parse$default$10(),
                CopybookParser.parse$default$11(),
                CopybookParser.parse$default$12(),
                CopybookParser.parse$default$13(),
                CopybookParser.parse$default$14(),
                CopybookParser.parse$default$15(),
                CopybookParser.parse$default$16(),
                CopybookParser.parse$default$17(),
                CopybookParser.parse$default$18(),
                CopybookParser.parse$default$19(),
                CopybookParser.parse$default$20(),
                CopybookParser.parse$default$21(),
                CopybookParser.parse$default$22(),
                CopybookParser.parse$default$23(),
                CopybookParser.parse$default$24());
    }
}

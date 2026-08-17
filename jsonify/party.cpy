       01  PARTY-RECORD.
           05  SEGMENT-ID          PIC X.
           05  COMPANY-ID          PIC 9(5).
           05  CONTACT.
               10  PERSON-NAME     PIC X(15).
               10  PHONE           PIC X(12).
           05  COMPANY REDEFINES CONTACT.
               10  COMPANY-NAME    PIC X(15).
               10  BALANCE         PIC S9(7)V99 COMP-3.

MINI ATM  -  Java Programming (314317) micro project
=====================================================

COMPILE (run inside the MiniATM folder)
  Linux / macOS:
    javac -d out atm/exceptions/*.java atm/model/*.java atm/util/*.java atm/service/*.java atm/gui/*.java atm/main/*.java
  Windows (Command Prompt):
    javac -d out atm\exceptions\*.java atm\model\*.java atm\util\*.java atm\service\*.java atm\gui\*.java atm\main\*.java

RUN
  GUI version (login, PIN, saved history):   java -cp out atm.gui.ATMGui
  Console version (no PIN, nothing saved):   java -cp out atm.main.ATMApp

FIRST TIME
  Click "Open an account", enter account number, name, opening balance and a 4-digit PIN.
  Next time, log in with the same account number + PIN.

WHERE IS EVERYTHING SAVED?
  data/account_<number>.properties   (one file per customer, created next to where you run the program)
  It holds the details, the PIN as a salted SHA-256 hash (never the PIN itself) and every transaction.

PACKAGES
  atm.exceptions  custom exceptions
  atm.model       Account (abstract), SavingsAccount, CurrentAccount, Transaction, BankOperations (interface)
  atm.util        PinSecurity (PIN hashing)
  atm.service     AccountRepository (interface), FileAccountRepository, TransactionTask (thread)
  atm.gui         LoginFrame, CreateAccountFrame, ATMFrame + Theme, RoundedButton, GradientPanel, DigitFilter
  atm.main        ATMApp (console version)

NOTE
  The folder name must match the package line in each file (atm/gui/... -> "package atm.gui;").
  If you copied files by hand before, delete the old project folder and the "out" folder first.



Tip:If you're asked in the viva why you hash the PIN, the answer is that the file never contains the PIN itself.

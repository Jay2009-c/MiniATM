MiniATM is MVP ATM machine software which implements working of actual ATM machine from an overview and applies robust account and transaction handling

After extracting/pulling the contents from zip or git-pull, from the MiniATM folder, run commands:

```bash
javac -d out atm/exceptions/*.java atm/model/*.java atm/service/*.java atm/gui/*.java atm/main/*.java
```

Run this command for GUI version:
```bash
java -cp out atm.gui.ATMGui
```

Run this command for CLI version:
```bash
java -cp out atm.main.ATMApp
```

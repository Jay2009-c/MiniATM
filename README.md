After extracting/pulling the contents from zip or git-pull, from the MiniATM folder, run commands:

```bash
javac -d out atm/exceptions/*.java atm/model/*.java atm/service/*.java atm/gui/*.java atm/main/*.java
```

```bash
java -cp out atm.gui.ATMGui
```

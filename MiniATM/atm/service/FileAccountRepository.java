package atm.service;

import atm.exceptions.InvalidAmountException;
import atm.model.Account;
import atm.model.CurrentAccount;
import atm.model.SavingsAccount;
import atm.model.Transaction;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.Vector;

/**
 * Stores every customer in their own file:  data/account_<number>.properties
 * The file holds the details, the PIN hash and the complete transaction history.
 */
public class FileAccountRepository implements AccountRepository {

    private final File folder;

    public FileAccountRepository(File folder) {
        this.folder = folder;
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    private File fileFor(long accountNo) {
        return new File(folder, "account_" + accountNo + ".properties");
    }

    @Override
    public boolean exists(long accountNo) {
        return fileFor(accountNo).isFile();
    }

    @Override
    public Account load(long accountNo) throws IOException {
        File file = fileFor(accountNo);
        if (!file.isFile()) {
            return null;
        }

        Properties p = new Properties();
        Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
        try {
            p.load(reader);
        } finally {
            reader.close();
        }

        try {
            long no = Long.parseLong(p.getProperty("accountNo"));
            String holder = p.getProperty("holder");
            double balance = Double.parseDouble(p.getProperty("balance"));
            String type = p.getProperty("type", "SAVINGS");

            Account account;
            if (type.equals("CURRENT")) {
                account = new CurrentAccount(no, holder, balance);
            } else {
                account = new SavingsAccount(no, holder, balance);
            }
            account.loadPinHash(p.getProperty("pinSalt"), p.getProperty("pinHash"));

            int count = Integer.parseInt(p.getProperty("txCount", "0"));
            Vector<Transaction> history = new Vector<Transaction>();
            for (int i = 0; i < count; i++) {
                history.add(Transaction.fromRecord(p.getProperty("tx." + i)));
            }
            account.restoreHistory(history);
            return account;
        } catch (RuntimeException e) {
            throw new IOException("Customer file is damaged: " + file.getName(), e);
        } catch (InvalidAmountException e) {
            throw new IOException("Customer file is damaged: " + file.getName(), e);
        }
    }

    @Override
    public void save(Account account) throws IOException {
        Properties p = new Properties();
        p.setProperty("accountNo", Long.toString(account.getAccountNo()));
        p.setProperty("holder", account.getAccountHolderName());
        p.setProperty("type", (account instanceof CurrentAccount) ? "CURRENT" : "SAVINGS");
        p.setProperty("balance", Double.toString(account.getBalance()));
        p.setProperty("pinSalt", account.getPinSalt());
        p.setProperty("pinHash", account.getPinHash());

        Vector<Transaction> history = account.getHistory();
        p.setProperty("txCount", Integer.toString(history.size()));
        for (int i = 0; i < history.size(); i++) {
            p.setProperty("tx." + i, history.get(i).toRecord());
        }

        // Write to a temporary file first, then replace the real one,
        // so a crash in the middle never leaves a half-written customer file.
        File target = fileFor(account.getAccountNo());
        File temp = new File(folder, target.getName() + ".tmp");
        Writer writer = new OutputStreamWriter(new FileOutputStream(temp), StandardCharsets.UTF_8);
        try {
            p.store(writer, "Mini ATM customer record");
        } finally {
            writer.close();
        }
        Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }
}

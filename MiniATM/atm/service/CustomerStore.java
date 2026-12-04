package atm.service;

import atm.exceptions.InvalidAmountException;
import atm.model.Account;
import atm.model.CurrentAccount;
import atm.model.SavingsAccount;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

/**
 * Local customer database for the Mini ATM.
 * Each successful transaction updates the customer's saved balance and history.
 * The database stores salted PIN hashes, never plain-text PINs.
 */
public class CustomerStore {

    private static final int MAGIC = 0x4D41544D; // "MATM"
    private static final int VERSION = 1;
    private static final int MAX_CUSTOMERS = 100_000;
    private static final int MAX_HISTORY_ITEMS = 1_000_000;

    private final Path databasePath;
    private final Map<Long, CustomerRecord> customers = new TreeMap<Long, CustomerRecord>();

    public CustomerStore() throws IOException {
        String configuredDir = System.getProperty("miniatm.data.dir");
        Path dataDir = configuredDir == null || configuredDir.trim().isEmpty()
                ? Paths.get(System.getProperty("user.home"), ".miniatm")
                : Paths.get(configuredDir);
        this.databasePath = dataDir.resolve("customers.db");
        load();
    }

    public synchronized boolean accountExists(long accountNo) {
        return customers.containsKey(accountNo);
    }

    /** Returns the account only when both account number and PIN are correct. */
    public synchronized Account authenticate(long accountNo, char[] pin) throws IOException {
        CustomerRecord record = customers.get(accountNo);
        if (record == null || pin == null) {
            return null;
        }
        try {
            if (!PinSecurity.verify(pin, record.salt, record.pinHash)) {
                return null;
            }
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IOException("Could not verify the account PIN.", ex);
        }
        return restore(record);
    }

    /** Creates a new customer and persists the initial account record. */
    public synchronized void createCustomer(Account account, char[] pin)
            throws IOException, InvalidAmountException {
        if (account == null) {
            throw new IllegalArgumentException("Account details are missing.");
        }
        if (account.getAccountNo() <= 0) {
            throw new IllegalArgumentException("Account number must be greater than zero.");
        }
        if (customers.containsKey(account.getAccountNo())) {
            throw new IllegalArgumentException("That account number is already registered.");
        }
        if (!PinSecurity.isValidPin(pin)) {
            throw new IllegalArgumentException("PIN must contain 4 to 6 digits.");
        }

        String salt = PinSecurity.newSalt();
        String hash;
        try {
            hash = PinSecurity.hash(pin, salt);
        } catch (GeneralSecurityException ex) {
            throw new IOException("Could not securely create the PIN.", ex);
        }

        CustomerRecord record = snapshot(account, salt, hash);
        customers.put(account.getAccountNo(), record);
        try {
            persist();
        } catch (IOException ex) {
            customers.remove(account.getAccountNo());
            throw ex;
        }
    }

    /** Saves the latest balance and complete transaction history after a transaction. */
    public synchronized void saveAccount(Account account) throws IOException {
        CustomerRecord old = customers.get(account.getAccountNo());
        if (old == null) {
            throw new IOException("This account is not registered in the local customer database.");
        }
        customers.put(account.getAccountNo(), snapshot(account, old.salt, old.pinHash));
        try {
            persist();
        } catch (IOException ex) {
            customers.put(account.getAccountNo(), old);
            throw ex;
        }
    }

    public Path getDatabasePath() {
        return databasePath;
    }

    private CustomerRecord snapshot(Account account, String salt, String hash) {
        CustomerRecord record = new CustomerRecord();
        record.accountNo = account.getAccountNo();
        record.name = account.getAccountHolderName();
        record.type = account.getAccountType();
        record.balance = account.getBalance();
        record.salt = salt;
        record.pinHash = hash;
        record.history = account.getHistory();
        return record;
    }

    private Account restore(CustomerRecord record) throws IOException {
        try {
            if ("Savings Account".equals(record.type)) {
                return new SavingsAccount(record.accountNo, record.name, record.balance,
                        new Vector<String>(record.history));
            }
            if ("Current Account".equals(record.type)) {
                return new CurrentAccount(record.accountNo, record.name, record.balance,
                        new Vector<String>(record.history));
            }
            throw new IOException("The saved account type is not supported.");
        } catch (InvalidAmountException | IllegalArgumentException ex) {
            throw new IOException("The saved account record is invalid.", ex);
        }
    }

    private void load() throws IOException {
        if (!Files.exists(databasePath)) {
            return;
        }
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(databasePath)))) {
            if (in.readInt() != MAGIC) {
                throw new IOException("The customer database has an invalid format.");
            }
            int version = in.readInt();
            if (version != VERSION) {
                throw new IOException("Unsupported customer database version: " + version);
            }
            int count = in.readInt();
            if (count < 0 || count > MAX_CUSTOMERS) {
                throw new IOException("The customer database contains an invalid record count.");
            }
            for (int i = 0; i < count; i++) {
                CustomerRecord record = new CustomerRecord();
                record.accountNo = in.readLong();
                record.name = in.readUTF();
                record.type = in.readUTF();
                record.balance = in.readDouble();
                record.salt = in.readUTF();
                record.pinHash = in.readUTF();
                int historyCount = in.readInt();
                if (historyCount < 0 || historyCount > MAX_HISTORY_ITEMS) {
                    throw new IOException("An account has an invalid history length.");
                }
                record.history = new Vector<String>();
                for (int j = 0; j < historyCount; j++) {
                    record.history.add(in.readUTF());
                }
                if (record.accountNo <= 0 || record.name.trim().isEmpty()
                        || !Double.isFinite(record.balance)
                        || customers.put(record.accountNo, record) != null) {
                    throw new IOException("The customer database contains an invalid account.");
                }
            }
            if (in.read() != -1) {
                throw new IOException("The customer database contains unexpected trailing data.");
            }
        } catch (java.io.EOFException ex) {
            customers.clear();
            throw new IOException("The customer database is incomplete or corrupted.", ex);
        }
    }

    private void persist() throws IOException {
        Path parent = databasePath.getParent();
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, "customers-", ".tmp");
        boolean moved = false;
        try {
            try (DataOutputStream out = new DataOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temp)))) {
                out.writeInt(MAGIC);
                out.writeInt(VERSION);
                out.writeInt(customers.size());
                for (CustomerRecord record : customers.values()) {
                    out.writeLong(record.accountNo);
                    out.writeUTF(record.name);
                    out.writeUTF(record.type);
                    out.writeDouble(record.balance);
                    out.writeUTF(record.salt);
                    out.writeUTF(record.pinHash);
                    out.writeInt(record.history.size());
                    for (String item : record.history) {
                        out.writeUTF(item);
                    }
                }
                out.flush();
            }
            try {
                Files.move(temp, databasePath, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, databasePath, StandardCopyOption.REPLACE_EXISTING);
            }
            moved = true;
        } finally {
            if (!moved) {
                Files.deleteIfExists(temp);
            }
        }
    }

    private static final class CustomerRecord {
        long accountNo;
        String name;
        String type;
        double balance;
        String salt;
        String pinHash;
        Vector<String> history = new Vector<String>();
    }
}

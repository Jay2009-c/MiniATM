package atm.service;

import atm.model.Account;
import java.io.IOException;

/**
 * Where customers are stored. The GUI only talks to this interface, so the
 * file-based storage can later be swapped for a JDBC (database) version
 * without changing any screen.
 */
public interface AccountRepository {

    boolean exists(long accountNo);

    /** Returns the saved customer, or null if there is no such account. */
    Account load(long accountNo) throws IOException;

    /** Saves the account: details, PIN hash and the full transaction history. */
    void save(Account account) throws IOException;
}

package vv0ta3fa9.plugin.kJobs.database;

import java.util.UUID;

public interface DatabaseManager {

    void connect() throws Exception;

    void disconnect();

    void addEarnings(UUID uuid, String job, double amount);

    double getEarnings(UUID uuid, String job);

    double getTotalEarnings(UUID uuid);
}

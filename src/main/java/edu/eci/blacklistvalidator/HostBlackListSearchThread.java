package edu.eci.blacklistvalidator;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import edu.eci.spamkeywordsdatasource.HostBlacklistsDataSourceFacade;

public class HostBlackListSearchThread extends Thread {

    private final int startRange;
    private final int endRange;
    private final String ipaddress;
    private final HostBlacklistsDataSourceFacade skds;

    // Shared across all search threads: total occurrences found so far.
    private final AtomicInteger occurrencesCount;
    private final int alarmCount;

    private final List<Integer> blackListOccurrences;
    private int checkedListsCount = 0;

    public HostBlackListSearchThread(int startRange, int endRange, String ipaddress,
                                     AtomicInteger occurrencesCount, int alarmCount) {
        this.startRange = startRange;
        this.endRange = endRange;
        this.ipaddress = ipaddress;
        this.skds = HostBlacklistsDataSourceFacade.getInstance();
        this.occurrencesCount = occurrencesCount;
        this.alarmCount = alarmCount;
        this.blackListOccurrences = new LinkedList<>();
    }

    @Override
    public void run() {
        // Stop searching as soon as, collectively, the alarm count has been reached.
        for (int i = startRange; i < endRange && occurrencesCount.get() < alarmCount; i++) {
            checkedListsCount++;
            if (skds.isInBlackListServer(i, ipaddress)) {
                blackListOccurrences.add(i);
                occurrencesCount.incrementAndGet();
            }
        }
    }

    public List<Integer> getBlackListOccurrences() {
        return blackListOccurrences;
    }

    public int getCheckedListsCount() {
        return checkedListsCount;
    }
}

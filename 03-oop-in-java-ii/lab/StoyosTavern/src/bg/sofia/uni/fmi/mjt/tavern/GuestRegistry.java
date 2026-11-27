package bg.sofia.uni.fmi.mjt.tavern;

import bg.sofia.uni.fmi.mjt.tavern.exception.BannedGuestException;
import bg.sofia.uni.fmi.mjt.tavern.exception.GuestAlreadyInsideException;
import bg.sofia.uni.fmi.mjt.tavern.exception.NoSuchGuestException;
import bg.sofia.uni.fmi.mjt.tavern.guest.Guest;
import bg.sofia.uni.fmi.mjt.tavern.guest.GuestSession;

final class GuestRegistry {

    private GuestSession[] guests = new GuestSession[0];
    private String[] banned = new String[0];

    void admit(Guest guest) {
        if (guest == null) {
            throw new IllegalArgumentException("Guest cannot be null");
        }

        String name = guest.getName();

        if (isBanned(name)) {
            throw new BannedGuestException(name);
        }

        if (indexOf(name) != -1) {
            throw new GuestAlreadyInsideException(name);
        }

        GuestSession[] updated = new GuestSession[guests.length + 1];
        System.arraycopy(guests, 0, updated, 0, guests.length);
        updated[guests.length] = new GuestSession(guest);

        guests = updated;
    }

    GuestSession getSession(String name) {
        int index = indexOf(name);

        if (index == -1) {
            throw new NoSuchGuestException(name);
        }

        return guests[index];
    }

    String[] guestsInside() {
        String[] names = new String[guests.length];

        for (int i = 0; i < guests.length; i++) {
            names[i] = guests[i].getGuest().getName();
        }

        return names;
    }

    String[] bannedGuests() {
        String[] result = new String[banned.length];

        System.arraycopy(banned, 0, result, 0, banned.length);

        return result;
    }

    void remove(String name) {
        int index = indexOf(name);

        if (index == -1) {
            throw new NoSuchGuestException(name);
        }

        GuestSession[] updated = new GuestSession[guests.length - 1];

        System.arraycopy(guests, 0, updated, 0, index);
        System.arraycopy(guests, index + 1, updated, index, guests.length - index - 1);

        guests = updated;
    }

    void ban(String name) {
        if (isBanned(name)) {
            return;
        }

        String[] updated = new String[banned.length + 1];
        System.arraycopy(banned, 0, updated, 0, banned.length);
        updated[banned.length] = name;

        banned = updated;
    }

    private boolean isBanned(String name) {
        for (String bannedName : banned) {
            if (bannedName.equals(name)) {
                return true;
            }
        }

        return false;
    }

    private int indexOf(String name) {
        for (int i = 0; i < guests.length; i++) {
            if (guests[i].getGuest().getName().equals(name)) {
                return i;
            }
        }

        return -1;
    }
}
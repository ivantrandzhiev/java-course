package bg.sofia.uni.fmi.mjt.tavern;

import bg.sofia.uni.fmi.mjt.tavern.event.Cheat;
import bg.sofia.uni.fmi.mjt.tavern.event.Insult;
import bg.sofia.uni.fmi.mjt.tavern.exception.BrawlException;
import bg.sofia.uni.fmi.mjt.tavern.exception.CheatingException;
import bg.sofia.uni.fmi.mjt.tavern.exception.InsultException;
import bg.sofia.uni.fmi.mjt.tavern.exception.ProvocationException;
import bg.sofia.uni.fmi.mjt.tavern.guest.GuestSession;
import bg.sofia.uni.fmi.mjt.tavern.guest.Mood;

final class ConflictResolver {

    private final GuestRegistry registry;

    ConflictResolver(GuestRegistry registry) {
        this.registry = registry;
    }

    void handle(Insult event) {
        GuestSession from = registry.getSession(event.from());
        GuestSession to = registry.getSession(event.to());

        Mood reaction = to.getGuest().reactToInsult(to.getMood());

        resolve(from, to, reaction,
                new InsultException(event.from(), event.to()));
    }

    void handle(Cheat event) {
        GuestSession cheater = registry.getSession(event.cheater());
        GuestSession victim = registry.getSession(event.victim());

        Mood reaction = victim.getGuest().reactToCheat(victim.getMood());

        resolve(cheater, victim, reaction,
                new CheatingException(event.cheater(), event.victim()));
    }

    private void resolve(GuestSession initiator,
                         GuestSession affected,
                         Mood reaction,
                         ProvocationException cause) {

        Mood newMood = reaction;

        if (affected.isDrunk()
                && newMood.ordinal() > affected.getMood().ordinal()) {
            newMood = newMood.escalate();
        }

        String initiatorName = initiator.getGuest().getName();
        String affectedName = affected.getGuest().getName();

        for (String name : registry.guestsInside()) {
            if (name.equals(initiatorName) || name.equals(affectedName)) {
                continue;
            }

            GuestSession observer = registry.getSession(name);

            newMood = observer.getGuest().intervene(newMood);
        }

        affected.setMood(newMood);

        if (newMood == Mood.BRAWLING) {
            registry.remove(initiatorName);
            registry.remove(affectedName);

            registry.ban(initiatorName);
            registry.ban(affectedName);

            throw new BrawlException(cause);
        }
    }
}
